/*
 * Copyright (c) Qasim Abbasi 2023.
 */

package com.au.formpanda.base

import android.app.Activity
import android.app.AlertDialog
import android.app.Dialog
import android.content.Context
import android.content.Intent
import android.content.res.Configuration
import android.graphics.Color
import android.os.Build
import android.os.Bundle
import android.provider.Settings
import android.view.LayoutInflater
import android.view.View
import android.view.Window
import android.widget.ImageView
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.contract.ActivityResultContracts
import androidx.appcompat.app.AppCompatActivity
import androidx.core.content.ContextCompat
import androidx.core.graphics.drawable.toDrawable
import androidx.core.view.WindowCompat
import androidx.core.view.WindowInsetsControllerCompat
import androidx.databinding.DataBindingUtil
import androidx.databinding.ViewDataBinding
import com.au.formpanda.R
import com.au.formpanda.dialog.AboutLocationAlertDialog
import com.au.formpanda.dialog.LocationAlertDialog
import com.au.formpanda.extensions.safeUnwrap
import com.au.formpanda.extensions.showCustomDialog
import com.bumptech.glide.Glide
import org.greenrobot.eventbus.EventBus

abstract class BaseActivity<DB : ViewDataBinding>(private val layoutId: Int) : AppCompatActivity() {

    private var progressAlertDialog: Dialog? = null
    private var currentAlertDialog: AlertDialog? = null
    open var binding: DB? = null

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        configureEdgeToEdge()
        init()
        initBinding()
        setupObservers()
    }

    /**
     * Configures edge-to-edge display properly for all users.
     * This ensures system bars are configured correctly and avoids deprecated API usage.
     * Note: enableEdgeToEdge() already sets transparent colors, so we don't need to set them manually.
     */
    private fun configureEdgeToEdge() {
        val window = window
        val decorView: View = window.decorView

        // Ensure window decor fits system windows is false for edge-to-edge
        // This allows content to draw behind system bars
        WindowCompat.setDecorFitsSystemWindows(window, false)

        // Get WindowInsetsController for configuring system bars
        val insetsController = WindowCompat.getInsetsController(window, decorView)

        // Configure system bars behavior (Android 11+)
        insetsController.let { controller ->
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R) {
                // Use the recommended behavior for edge-to-edge
                // This allows transient system bars to be shown by swiping
                controller.systemBarsBehavior =
                    WindowInsetsControllerCompat.BEHAVIOR_SHOW_TRANSIENT_BARS_BY_SWIPE
            }

        }

    }

    /**
     * method for all initial steps like dagger setup, firebase creation, etc.
     */
    abstract fun init()
    /**
     * creates an instance of the ViewModel
     * that follows that class returned in setViewModelClass()
     */
    /**
     * initializes binding following DB class
     */
    private fun initBinding() {
        binding = DataBindingUtil.setContentView(this, layoutId)
        onBind()
    }

    /**
     * do your logic here, binding is ready at this point
     */
    abstract fun onBind()


    abstract fun setupObservers()

    fun registerEventBus(context: Context) {
        if (EventBus.getDefault().isRegistered(context).not()) {
            EventBus.getDefault().register(context)
        }
    }

    fun unregisterEventBus(context: Context) {
        if (EventBus.getDefault().isRegistered(context)) {
            EventBus.getDefault().unregister(context)
        }
    }


    open fun showProgressDialog(context: Context) {
        val builder: AlertDialog.Builder = AlertDialog.Builder(context)
        builder.setCancelable(false)
        val inflater = LayoutInflater.from(context)
        val view = inflater.inflate(R.layout.layout_progress_bar, null)
        builder.setView(view)
        val image = view.findViewById<ImageView>(R.id.imgLoader)
        Glide.with(context).load(R.drawable.animated_loader).into(image)
        progressAlertDialog = builder.create()
        progressAlertDialog?.requestWindowFeature(Window.FEATURE_NO_TITLE)
        progressAlertDialog?.window?.setBackgroundDrawable(Color.TRANSPARENT.toDrawable())
        if (progressAlertDialog?.isShowing == false) {
            progressAlertDialog?.show()
        }
    }

    open fun hideProgressDialog(context: Context) {
        if (progressAlertDialog != null && progressAlertDialog?.isShowing == true) {
            progressAlertDialog?.dismiss()
        }
    }

    fun showFakeLocationWarning() {
        showCustomDialog(
            title = getString(R.string.invalid_location),
            message = getString(R.string.disable_mock_location),
            iconResId = R.drawable.ic_warning,
            positiveText = getString(R.string.go_to_settings),
            positiveAction = {
                redirectToDeveloperSettings()
            },
            negativeAction = {})
    }

    private fun redirectToDeveloperSettings() {
        val intent = Intent(Settings.ACTION_APPLICATION_DEVELOPMENT_SETTINGS)
        devSettingsLauncher.launch(intent)
    }

    private val devSettingsLauncher =
        registerForActivityResult(ActivityResultContracts.StartActivityForResult()) {
            /*  if (!isAutoTimeEnabled(context = requireContext())) {
                  showAutoTimeAlert()
              }*/
        }

    open fun alertDialog(
        activity: Activity,
        title: String,
        message: String,
        icon: Int,
        positiveButtonClick: () -> Unit
    ) {

        if (activity.isFinishing || activity.isDestroyed) return
        if (currentAlertDialog?.isShowing == true) return

        currentAlertDialog =
            AlertDialog.Builder(activity).setTitle(title).setMessage(message).setIcon(icon)
                .setCancelable(false)
                .setPositiveButton(activity.getString(R.string.ok)) { dialog, _ ->
                    dialog.dismiss()
                    currentAlertDialog = null
                    positiveButtonClick.invoke()
                }.create()
        currentAlertDialog?.window?.decorView?.layoutDirection = View.LAYOUT_DIRECTION_LTR
        currentAlertDialog?.show()
        currentAlertDialog?.getButton(AlertDialog.BUTTON_POSITIVE)
            ?.setTextColor(ContextCompat.getColor(activity, R.color.color_FF4D6BFF))
    }


    fun locationDisabledDialog(context: Context) {
        val locationDialog = LocationAlertDialog(context = context)
        locationDialog.setManualButtonClick {
            locationDialog.hide()

        }
        locationDialog.setLocationButtonClick {
            locationDialog.hide()
            startActivity(Intent(Settings.ACTION_LOCATION_SOURCE_SETTINGS))
        }
        locationDialog.show()
    }

    fun showAboutLocationDialog(
        context: Context, onClick: () -> Unit
    ) {
        val aboutLocationAlertDialog = AboutLocationAlertDialog(context)
        aboutLocationAlertDialog.seUnderstoodButtonClick {
            aboutLocationAlertDialog.hide()
            onClick.invoke()
        }
        aboutLocationAlertDialog.show()
    }

    override fun onConfigurationChanged(newConfig: Configuration) {
        super.onConfigurationChanged(newConfig)
        recreate()
    }

    fun getCurrentAppVersion(): String {
        return try {
            packageManager.getPackageInfo(packageName, 0).versionName.safeUnwrap()
        } catch (_: Exception) {
            "0.0.0"
        }
    }

    override fun onStop() {
        super.onStop()
        progressAlertDialog?.dismiss()
    }
}
