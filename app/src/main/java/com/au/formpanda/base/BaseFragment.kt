/*
 * Copyright (c) Qasim Abbasi 2023.
 */

package com.au.formpanda.base

import android.app.AlertDialog
import android.content.Context
import android.content.Intent
import android.net.Uri
import android.os.Bundle
import android.provider.Settings
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.activity.result.contract.ActivityResultContracts
import androidx.databinding.DataBindingUtil
import androidx.databinding.ViewDataBinding
import androidx.fragment.app.Fragment
import com.au.formpanda.R
import com.au.formpanda.dialog.BarcodePhotoAlertDialog
import com.au.formpanda.extensions.logCrashlytics
import com.au.formpanda.extensions.safeUnwrap
import com.au.formpanda.extensions.showCustomDialog
import com.au.formpanda.utils.Utils

abstract class BaseFragment<DB : ViewDataBinding?>(private val layoutId: Int) : Fragment() {
    open var binding: DB? = null
    private var autoTimeAlertDialog: AlertDialog? = null

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?
    ): View? {
        init()
        initBinding(inflater, container)
        return binding?.root
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setupObservers()
    }

    /**
     * method for all initial steps like dagger setup, firebase creation, etc.
     *  if you made your ViewDataBinding optional, you need to manually call setContentView here.
     */
    abstract fun init()

    /**
     * initializes binding following DB class
     */
    private fun initBinding(inflater: LayoutInflater, container: ViewGroup?) {
        binding = DataBindingUtil.inflate<DB>(inflater, layoutId, container, false)
        onBind()
    }

    /**
     * do your logic here, binding is ready at this point
     */
    abstract fun onBind()

    /**
     * Call your Observers to Observe data
     */
    abstract fun setupObservers()

    fun requestPermissions() {
        requestAllPermission.launch(Utils.getRequiredPermissions())
    }

    val requestAllPermission =
        registerForActivityResult(ActivityResultContracts.RequestMultiplePermissions()) { permissions ->
            val permanentlyDeniedPermissions = permissions.filter { (permission, isGranted) ->
                !isGranted && !shouldShowRequestPermissionRationale(permission)
            }.keys

            val deniedPermissions = permissions.filter { (permission, isGranted) ->
                !isGranted && shouldShowRequestPermissionRationale(permission)
            }.keys

            when {
                permanentlyDeniedPermissions.isNotEmpty() -> {
                    showSettingsPermissionsDialog()
                }

                deniedPermissions.isNotEmpty() -> {
                    showRationaleDialog(deniedPermissions.toList())
                }
            }
        }

    fun showSettingsPermissionsDialog() {
        requireContext().showCustomDialog(
            title = getString(R.string.permission_denied),
            message = getString(R.string.Some_permissions_are_permanently_denied),
            iconResId = R.drawable.ic_warning,
            positiveText = getString(R.string.go_to_settings),
            negativeText = getString(R.string.cancel),
            positiveAction = {
                val intent = Intent(Settings.ACTION_APPLICATION_DETAILS_SETTINGS).apply {
                    data = Uri.fromParts("package", requireContext().packageName, null)

                }
                startActivity(intent)
            },
            negativeAction = {})
    }

    fun showFakeLocationWarning() {
        val baseActivity = activity as? BaseActivity<*>
        baseActivity?.showFakeLocationWarning()
    }
    private fun showRationaleDialog(deniedPermissions: List<String>) {
        requireContext().showCustomDialog(
            title = getString(R.string.permission_required),
            message = getString(R.string.this_app_requires_camera_storage_and_location_permissions),
            iconResId = R.drawable.ic_warning,
            positiveText = getString(R.string.allow),
            negativeText = getString(R.string.cancel),
            positiveAction = {
                requestAllPermission.launch(deniedPermissions.toTypedArray())
            },
            negativeAction = {})
    }

    fun showProgressBar() {
        val baseActivity = activity as? BaseActivity<*>
        baseActivity?.showProgressDialog(context = requireContext())
    }

    fun hideProgressBar() {
        val baseActivity = activity as? BaseActivity<*>
        baseActivity?.hideProgressDialog(context = requireContext())
    }

    private val settingsLauncher =
        registerForActivityResult(ActivityResultContracts.StartActivityForResult()) {
            if (!isAutoTimeEnabled(context = requireContext())) {
                showAutoTimeAlert()
            }
        }

    fun isAutoTimeEnabled(context: Context): Boolean {
        return try {
            val isAutoTime =
                Settings.Global.getInt(context.contentResolver, Settings.Global.AUTO_TIME, 0) == 1
            val isAutoTimeZone = try {
                Settings.Global.getInt(
                    context.contentResolver, Settings.Global.AUTO_TIME_ZONE, 0
                ) == 1
            } catch (ex: Exception) {
                logCrashlytics(
                    throwable = ex,
                    tag = "isAutoTimeEnabled",
                    message = "autoTime enable is not available "
                )
                false
            }
            isAutoTime && isAutoTimeZone
        } catch (_: Settings.SettingNotFoundException) {
            false
        }
    }

    fun showAutoTimeAlert() {
        if (!autoTimeAlertDialog?.isShowing.safeUnwrap()) {
            autoTimeAlertDialog = requireContext().showCustomDialog(
                title = getString(R.string.enable_automatic_date_time),
                message = getString(R.string.please_enable_automatic_date_time_in_settings),
                iconResId = R.drawable.ic_warning,
                positiveText = getString(R.string.go_to_settings),
                positiveAction = {
                    redirectToDateTimeSettings()
                },
                negativeAction = {})
        }
    }

    private fun redirectToDateTimeSettings() {
        val intent = Intent(Settings.ACTION_DATE_SETTINGS)
        settingsLauncher.launch(intent)
    }

    open fun alertDialog(
        title: String,
        message: String,
        icon: Int? = R.drawable.ic_alert,
        positiveButtonClick: () -> Unit
    ) {
        (activity as BaseActivity<*>).alertDialog(
            activity = requireActivity(),
            title = title,
            message = message,
            icon = icon.safeUnwrap(),
            positiveButtonClick = positiveButtonClick
        )
    }

    fun showLocationDisabledDialog(context: Context) {
        (activity as BaseActivity<*>).locationDisabledDialog(context = context)
    }

    fun showBarcodeDialog(
        context: Context, onOkClickListener: () -> Unit
    ) {
        val barcodeAlertDialog = BarcodePhotoAlertDialog(context)
        barcodeAlertDialog.setOkButtonClick {
            barcodeAlertDialog.hide()
            onOkClickListener.invoke()
        }
        barcodeAlertDialog.setCancelButtonClick {
            barcodeAlertDialog.hide()
        }
        barcodeAlertDialog.show()
    }

    override fun onDestroyView() {
        super.onDestroyView()
        binding = null
    }

    companion object {
        const val TAG = "BaseFragment"
    }
}
