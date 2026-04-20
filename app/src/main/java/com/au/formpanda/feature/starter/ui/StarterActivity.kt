package com.au.formpanda.feature.starter.ui

import androidx.activity.viewModels
import androidx.lifecycle.lifecycleScope
import androidx.lifecycle.viewModelScope
import androidx.work.Constraints
import androidx.work.ExistingWorkPolicy
import androidx.work.NetworkType
import androidx.work.workDataOf
import com.au.formpanda.BuildConfig
import com.au.formpanda.R
import com.au.formpanda.base.BaseActivity
import com.au.formpanda.common.FetchState
import com.au.formpanda.common.events.UnauthorizedEvent
import com.au.formpanda.databinding.ActivityStarterBinding
import com.au.formpanda.extensions.cast
import com.au.formpanda.extensions.clearAndNavigateToActivity
import com.au.formpanda.extensions.delayOnLifecycle
import com.au.formpanda.extensions.observe
import com.au.formpanda.extensions.openActivity
import com.au.formpanda.extensions.safeCast
import com.au.formpanda.extensions.safeUnwrap
import com.au.formpanda.feature.login.presentation.model.UserLogin
import com.au.formpanda.feature.main.MainActivity
import com.au.formpanda.feature.starter.presentation.StarterViewModel
import com.au.formpanda.feature.starter.presentation.model.AppConfigResponse
import com.au.formpanda.feature.starter.presentation.model.GetIdentifierResponse
import com.au.formpanda.feature.starter.presentation.model.LoginUserDetailsResponse
import com.au.formpanda.network.response.SuccessResponse
import com.au.formpanda.service.UploadRequiredPhotosWorker
import com.au.formpanda.utils.Keys
import com.au.formpanda.utils.Keys.IDENTIFIER_LIST
import com.au.formpanda.utils.Keys.SYNC_REQUIRED_PHOTOS_WORK_MANAGER
import com.au.formpanda.utils.Utils.isConnectionOn
import com.au.formpanda.utils.WorkManagerUtil
import com.google.gson.Gson
import dagger.hilt.android.AndroidEntryPoint
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch
import org.greenrobot.eventbus.Subscribe
import org.greenrobot.eventbus.ThreadMode

@AndroidEntryPoint
class StarterActivity : BaseActivity<ActivityStarterBinding>(R.layout.activity_starter) {

    private val viewModel: StarterViewModel by viewModels()

    override fun init() {
        registerEventBus(this)
        getAppConfig()
        handleSplashLogic()
    }

    private fun handleSplashLogic() {
        lifecycleScope.launch(context = viewModel.coroutineContextProvider.main) {
            val email = viewModel.email.first().safeUnwrap()
            if (email.isNotEmpty()) {
                getLoginUser(email = email)
            } else {
                routeToMain()
            }
        }
    }

    override fun onBind() {
        binding?.gifLogo = R.drawable.animated_loader
    }

    private fun getAppConfig() {
        if (isConnectionOn(context = this)) {
            viewModel.getAppConfig(
                sKey = BuildConfig.SECRET_KEY,
                viewModelScope = viewModel.viewModelScope,
                apiCallJobs = viewModel.apiCallJobs
            )
        }
    }

    private fun getLoginUser(email: String) {
        if (isConnectionOn(context = this)) {
            viewModel.getLoginUserDetails(email = email, isRefresh = true)
            viewModel.getIdentifierList()
        } else {
            viewModel.getLoginUserDetails(email = email, isRefresh = false)
        }
    }

    override fun setupObservers() {
        observe(viewModel.loginUserResponseState, ::loginUserDetailResponse)
        observe(viewModel.appConfigResponseState, ::appConfigResponse)
        observe(viewModel.getIdentifierResponseState, ::identifierListResponse)

    }

    private fun identifierListResponse(fetchState: FetchState) {
        when (fetchState) {
            is FetchState.Loading -> Unit
            is FetchState.Success<*> -> {
                val identifierList = fetchState.data.safeCast<ArrayList<GetIdentifierResponse>>()
                try {
                    val constraints =
                        Constraints.Builder().setRequiredNetworkType(NetworkType.CONNECTED).build()
                    val json = Gson().toJson(identifierList)
                    val inputData = workDataOf(
                        IDENTIFIER_LIST to json
                    )

                    WorkManagerUtil.enqueueOneTimeWork(
                        context = this,
                        workerClass = UploadRequiredPhotosWorker::class.java,
                        uniqueWorkName = SYNC_REQUIRED_PHOTOS_WORK_MANAGER,
                        inputData = inputData,
                        constraints = constraints,
                        existingWorkPolicy = ExistingWorkPolicy.REPLACE,
                        isExpedited = false
                    )
                } catch (ex: Exception) {
                    ex.printStackTrace()
                }
            }

            is FetchState.Failure -> Unit
        }
    }

    private fun appConfigResponse(fetchState: FetchState) {
        when (fetchState) {
            is FetchState.Loading -> Unit
            is FetchState.Success<*> -> {
                fetchState.data?.cast<SuccessResponse<List<AppConfigResponse>>> { response ->
                    if (response.isSucceeded) {
                        val appConfigResponse = response.data.safeCast<List<AppConfigResponse>>()
                        appConfigResponse?.forEach { config ->
                            when (config.key) {
                                Keys.GOOGLE_API_KEY -> {
                                    viewModel.setGoogleApiKey(key = config.value.safeUnwrap())
                                }

                                Keys.BARKODER_KEY -> {
                                    viewModel.setBarkoderKey(key = config.value.safeUnwrap())
                                }

                                Keys.BARCODE_REGEX -> {
                                    viewModel.setBarcodeRegex(regex = config.value.safeUnwrap())
                                }

                                else -> Unit
                            }
                        }
                    }

                }
            }

            is FetchState.Failure -> Unit
        }
    }

    private fun loginUserDetailResponse(fetchState: FetchState) {
        when (fetchState) {
            is FetchState.Loading -> Unit
            is FetchState.Success<*> -> {
                fetchState.data?.cast<SuccessResponse<LoginUserDetailsResponse>> { response ->
                    val loginResponse = response.data.safeCast<LoginUserDetailsResponse>()
                    if (response.isSucceeded && loginResponse != null) {
                        if (loginResponse.userTypeID == Keys.ELECTRICIAN_ID) {
                            viewModel.setLoginUser(
                                UserLogin(
                                    userId = loginResponse.id.safeUnwrap(),
                                    username = loginResponse.fullName,
                                    userType = loginResponse.userType.safeUnwrap(),
                                    userRole = loginResponse.roleName.safeUnwrap(),
                                    companyABN = loginResponse.companyABN.safeUnwrap(),
                                    accreditations = loginResponse.electricianAccreditationNumber.safeUnwrap()
                                )
                            )
                            val statusId = loginResponse.statusId.safeUnwrap()
                            viewModel.setStatusId(statusId = statusId)
                            viewModel.setSelfieImage(selfieImage = loginResponse.profileImageURL.safeUnwrap())
                            routeToMain()

                        } else {
                            showAlertClearTask(
                                title = getString(R.string.access_denied),
                                message = getString(R.string.not_allow_to_login)
                            )
                        }
                    } else {
                        showAlertClearTask(
                            title = getString(R.string.error),
                            message = getString(R.string.login_failed)
                        )
                    }
                }
            }

            is FetchState.Failure -> {
                hideProgressDialog(context = this)
                showAlertClearTask(
                    title = getString(R.string.error), message = fetchState.error.message
                )
            }
        }

    }

    private fun clearTask() {
        viewModel.clearPreferences()
        viewModel.clearLocalTables(viewModelScope = viewModel.viewModelScope)
        clearAndNavigateToActivity(destinationActivity = MainActivity::class.java)
    }

    private fun routeToMain() {
        delayOnLifecycle(
            delayInMs = 2000L, coroutineContext = viewModel.coroutineContextProvider.main, block = {
                openActivity(MainActivity::class.java)
                finish()
            })

    }

    override fun onPause() {
        super.onPause()
        hideProgressDialog(context = this)
    }

    override fun onStop() {
        super.onStop()
        unregisterEventBus(this)
    }

    private fun showAlertClearTask(title: String?, message: String?) {
        alertDialog(
            activity = this,
            title = title.safeUnwrap(),
            message = message.safeUnwrap(),
            icon = R.drawable.ic_alert,
            positiveButtonClick = {
                clearTask()
            })
    }

    /***
     * its being used
     */
    @Subscribe(threadMode = ThreadMode.MAIN)
    fun onUnauthorizedEvent(event: UnauthorizedEvent) {
        hideProgressDialog(context = this)
        if (event.forceToLogin) {
            showAlertClearTask(
                title = getString(R.string.error),
                message = getString(R.string.token_expired_message)
            )

        }

    }

    override fun onDestroy() {
        super.onDestroy()
        if (binding != null) {
            binding = null
        }
    }
}