package com.au.formpanda.base

import android.app.AlertDialog
import android.app.Dialog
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
import androidx.fragment.app.DialogFragment
import com.au.formpanda.R
import com.au.formpanda.extensions.showCustomDialog
import com.au.formpanda.utils.Utils
import kotlin.collections.component1
import kotlin.collections.component2


abstract class BaseDialogFragment<DB : ViewDataBinding?>(private val layoutId: Int) :
    DialogFragment() {

    open var binding: DB? = null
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

    override fun onCreateDialog(savedInstanceState: Bundle?): Dialog {
        return super.onCreateDialog(savedInstanceState).apply {
            window?.setDimAmount(0.8f)
        }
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
        binding = DataBindingUtil.inflate(inflater, layoutId, container, false)
        onBind()
    }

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

    private fun showRationaleDialog(deniedPermissions: List<String>) {
        AlertDialog.Builder(requireContext()).setTitle(R.string.permission_required)
            .setMessage(R.string.this_app_requires_camera_storage_and_location_permissions)
            .setPositiveButton(getString(R.string.allow)) { _, _ ->
                requestAllPermission.launch(deniedPermissions.toTypedArray())
            }.setNegativeButton(R.string.cancel, null).show()
    }


    /**
     * do your logic here, binding is ready at this point
     */
    abstract fun onBind()

    /**
     * Call your Observers to Observe data
     */
    abstract fun setupObservers()

}
