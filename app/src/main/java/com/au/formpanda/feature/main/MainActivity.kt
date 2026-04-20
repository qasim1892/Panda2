/*
 * Copyright (c) 2024 Qasim Abbasi
 */

package com.au.formpanda.feature.main

import android.app.AlertDialog
import android.os.Build
import androidx.activity.result.ActivityResultLauncher
import androidx.activity.result.contract.ActivityResultContracts
import androidx.activity.viewModels
import androidx.lifecycle.lifecycleScope
import androidx.lifecycle.viewModelScope
import androidx.navigation.NavController
import androidx.work.Constraints
import androidx.work.ExistingWorkPolicy
import androidx.work.NetworkType
import androidx.work.WorkManager
import com.au.formpanda.R
import com.au.formpanda.base.BaseActivity
import com.au.formpanda.common.FetchState
import com.au.formpanda.common.events.UnauthorizedEvent
import com.au.formpanda.databinding.ActivityMainBinding
import com.au.formpanda.extensions.clearAndNavigateToActivity
import com.au.formpanda.extensions.findNavControllerById
import com.au.formpanda.extensions.getAndroidId
import com.au.formpanda.extensions.getDeviceName
import com.au.formpanda.extensions.observe
import com.au.formpanda.extensions.redirectToPlayStore
import com.au.formpanda.extensions.safeUnwrap
import com.au.formpanda.extensions.setStartDestination
import com.au.formpanda.extensions.showCustomDialog
import com.au.formpanda.extensions.showSettingsDialog
import com.au.formpanda.feature.login.data.model.ConnectingDeviceInfo
import com.au.formpanda.feature.main.data.model.FcmTokenRequest
import com.au.formpanda.feature.main.data.model.FcmTokenRequest.DeviceInfo
import com.au.formpanda.feature.main.presentation.MainViewModel
import com.au.formpanda.feature.starter.ui.StarterActivity
import com.au.formpanda.interfaces.ServiceCallback
import com.au.formpanda.service.SyncWorker
import com.au.formpanda.utils.Keys.SYNC_PHOTOS_WORK_MANAGER
import com.au.formpanda.utils.Utils
import com.au.formpanda.utils.Utils.isConnectionOn
import com.au.formpanda.utils.WorkManagerUtil
import com.au.formpanda.utils.enums.UpdateType
import com.google.android.play.core.appupdate.AppUpdateManager
import com.google.android.play.core.appupdate.AppUpdateManagerFactory
import com.google.android.play.core.install.model.UpdateAvailability
import com.google.firebase.messaging.FirebaseMessaging
import dagger.hilt.android.AndroidEntryPoint
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch
import org.greenrobot.eventbus.Subscribe
import org.greenrobot.eventbus.ThreadMode

@AndroidEntryPoint
class MainActivity : BaseActivity<ActivityMainBinding>(R.layout.activity_main), ServiceCallback {

    private val mainViewModel: MainViewModel by viewModels()
    private var hasNotificationPermissionGranted = false
    private lateinit var notificationPermissionLauncher: ActivityResultLauncher<String>
    private var navController: NavController? = null
    private var isProfileVerified: Boolean? = null
    private var appUpdateDialog: AlertDialog? = null
    private lateinit var appUpdateManager: AppUpdateManager
    private var fcmToken: String? = null

    @Volatile
    private var isServiceStartInProgress = false

    override fun init() {
        isProfileVerified = mainViewModel.isProfileVerified()
        appUpdateManager = AppUpdateManagerFactory.create(this)
        registerEventBus(context = this)
        setNotificationPermissions()
    }

    /**
     * Starts the sync worker using WorkManager.
     * Uses ExistingWorkPolicy.KEEP to ensure only one sync job runs at a time.
     */
    private fun startSyncService() {
        if (isFinishing || isDestroyed) return

        // Prevent multiple concurrent start attempts
        synchronized(this) {
            if (isServiceStartInProgress) {
                return // Service start already in progress, skip
            }
            isServiceStartInProgress = true
        }

        // Check connection before starting service
        if (!isConnectionOn(this)) {
            synchronized(this) {
                isServiceStartInProgress = false
            }
            return
        }

        try {
            val constraints =
                Constraints.Builder().setRequiredNetworkType(NetworkType.CONNECTED).build()

            WorkManagerUtil.enqueueOneTimeWork(
                context = applicationContext,
                workerClass = SyncWorker::class.java,
                uniqueWorkName = SYNC_PHOTOS_WORK_MANAGER,
                inputData = null,
                constraints = constraints,
                existingWorkPolicy = ExistingWorkPolicy.KEEP,
                isExpedited = true
            )
            // Reset flag
            lifecycleScope.launch {
                delay(1000)
                synchronized(this@MainActivity) {
                    isServiceStartInProgress = false
                }
            }
        } catch (e: Exception) {
            e.printStackTrace()
        }

    }

    /**
     * Stops the sync worker gracefully.
     */
    private fun stopSyncService() {
        try {
            WorkManager.getInstance(this).cancelUniqueWork(SYNC_PHOTOS_WORK_MANAGER)
        } catch (e: Exception) {
            e.printStackTrace()
        }
    }

    private fun handleNavigation() {
        lifecycleScope.launch(context = mainViewModel.coroutineContextProvider.main) {
            val email = mainViewModel.email.first().safeUnwrap()
            val isAllowedRedirection = mainViewModel.isUserStatusRedirectionAllowed()
            val profileStatusId = mainViewModel.getProfileStatusId()
            startDestination(
                email = email,
                isAllowedRedirection = isAllowedRedirection,
                profileStatusId = profileStatusId
            )
            showLocationAlert()
            if (email.isNotEmpty()) {
                getFcmToken()
            }
        }
    }

    private fun getFcmToken() {
        FirebaseMessaging.getInstance().token.addOnCompleteListener { task ->
            if (task.isSuccessful) {
                val newToken = task.result
                if (mainViewModel.isNewToken(newToken = newToken)) {
                    this.fcmToken = newToken
                    mainViewModel.fcmTokenRequest(
                        fcmTokenRequest = FcmTokenRequest(
                            deviceInfo = DeviceInfo(
                                deviceToken = newToken, device = ConnectingDeviceInfo(
                                    deviceID = getAndroidId(), deviceName = getDeviceName()
                                )
                            )
                        )
                    )
                }
            }
        }
    }

    private fun setNotificationPermissions() {
        notificationPermissionLauncher = registerForActivityResult(
            ActivityResultContracts.RequestPermission()
        ) { isGranted: Boolean ->
            hasNotificationPermissionGranted = isGranted
            if (isGranted.not()) {
                showSettingsDialog(packageName = packageName)
            }
        }
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            notificationPermissionLauncher.launch(android.Manifest.permission.POST_NOTIFICATIONS)
        } else {
            hasNotificationPermissionGranted = true
        }
    }

    private fun showLocationAlert() {
        navController?.addOnDestinationChangedListener { _, destination, _ ->
            if (destination.id == R.id.homeFragment) {
                if (Utils.checkCameraStorageAndLocationPermission(this) && !mainViewModel.isAboutLocationShown) {
                    showAboutLocationDialog(this) {}
                    mainViewModel.isAboutLocationShown = true
                }
            }
        }
    }

    override fun onBind() {
        handleNavigation()
    }

    private fun startDestination(
        email: String, isAllowedRedirection: Boolean, profileStatusId: Int
    ) {
        navController = findNavControllerById(R.id.main_nav_host_fragment)
        navController?.setStartDestination(
            isAllowedRedirection = isAllowedRedirection,
            profileStatusId = profileStatusId,
            userEmail = email,
            isProfileVerified = isProfileVerified.safeUnwrap(),
            homeFragmentId = R.id.homeFragment,
            profileFragmentId = R.id.profileFragment,
            loginFragmentId = R.id.starterFragment
        )
    }

    override fun setupObservers() {
        observe(mainViewModel.fcmTokenResponseState, ::fcmTokenResponse)
        checkForUpdates()
    }

    private fun fcmTokenResponse(fetchState: FetchState) {
        when (fetchState) {
            is FetchState.Success<*> -> {
                mainViewModel.setFcmToken(token = fcmToken.safeUnwrap())
            }

            is FetchState.Failure -> Unit
            is FetchState.Loading -> Unit
        }
    }

    fun clearData() {
        mainViewModel.clearPreferences()
        clearLocalDB()
        clearAndNavigateToActivity(StarterActivity::class.java)
    }

    private fun clearLocalDB() {
        mainViewModel.clearLocalTables(viewModelScope = mainViewModel.viewModelScope)
    }

    /***
     * Event bus for unauthorized api calls
     */

    @Subscribe(threadMode = ThreadMode.MAIN)
    fun onUnauthorizedEvent(event: UnauthorizedEvent) {
        hideProgressDialog(context = this)
        if (event.forceToLogin) {
            alertDialog(
                activity = this,
                title = getString(R.string.error),
                message = getString(R.string.token_expired_message),
                icon = R.drawable.ic_alert
            ) {
                clearData()
            }
        }
    }

    private fun checkForUpdates() {
        if (isConnectionOn(context = this)) {
            val appUpdateManager = AppUpdateManagerFactory.create(this)
            appUpdateManager.appUpdateInfo.addOnSuccessListener { appUpdateInfo ->
                if (appUpdateInfo.updateAvailability() == UpdateAvailability.UPDATE_AVAILABLE) {
                    handleUpdateLogic()
                }
            }
        }
    }

    private fun handleUpdateLogic() {
        val firstShownDate = mainViewModel.getAppUpdateDate()
        val storedVersion = mainViewModel.getAppVersion()
        val currentVersion = getCurrentAppVersion()
        val currentTime = System.currentTimeMillis()
        if (storedVersion != currentVersion) {
            // New app version detected, reset the update date
            mainViewModel.setAppUpdateDate(date = 0L)
            mainViewModel.setAppVersion(version = currentVersion)
        }
        if (firstShownDate == 0L) {
            mainViewModel.setAppUpdateDate(currentTime)
            showUpdateDialog(UpdateType.SOFT)
        } else {
            val daysSinceFirstShown = (currentTime - firstShownDate) / (1000 * 60 * 60 * 24)
            if (daysSinceFirstShown >= Utils.UPDATE_APP_REMINDER_DAYS) {
                showUpdateDialog(UpdateType.MANDATORY)
            } else {
                showUpdateDialog(UpdateType.SOFT)
            }
        }
    }

    private fun showUpdateDialog(updateType: UpdateType) {
        if (!isFinishing) {
            if (appUpdateDialog?.isShowing == true) return
            val (title, message, isCancelable) = when (updateType) {
                UpdateType.SOFT -> Triple(
                    first = getString(R.string.update_available),
                    second = getString(R.string.a_new_version_of_the_app),
                    third = true
                )

                UpdateType.MANDATORY -> Triple(
                    first = getString(R.string.update_required),
                    second = getString(R.string.you_must_update_the_app_to_continue_using_it),
                    third = false
                )
            }

            appUpdateDialog = showCustomDialog(
                title = title,
                message = message,
                iconResId = R.drawable.ic_warning,
                positiveText = getString(R.string.update),
                negativeText = if (updateType == UpdateType.SOFT) getString(R.string.later) else null,
                positiveAction = { redirectToPlayStore() }).apply {
                setCancelable(isCancelable)
                setOnDismissListener {
                    appUpdateDialog = null
                }
            }
        }
    }

    override fun onDestroy() {
        super.onDestroy()
        if (binding != null) {
            binding = null
        }
    }

    override fun shouldStartService(shouldStart: Boolean) {
        if (shouldStart) {
            if (isConnectionOn(context = this)) {
                startSyncService()
            }
        } else {
            stopSyncService()
        }
    }
}