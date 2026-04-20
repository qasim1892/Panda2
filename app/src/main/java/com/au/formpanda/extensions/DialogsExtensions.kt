/*
 * Copyright (c) 2023 Qasim Abbasi
 */

package com.au.formpanda.extensions

import android.app.AlertDialog
import android.app.Dialog
import android.content.Context
import android.content.Intent
import android.os.Bundle
import android.provider.Settings.ACTION_APPLICATION_DETAILS_SETTINGS
import android.util.DisplayMetrics
import android.view.LayoutInflater
import android.view.View
import android.view.WindowManager
import androidx.core.content.ContextCompat
import androidx.core.net.toUri
import androidx.fragment.app.DialogFragment
import androidx.fragment.app.FragmentManager
import com.au.formpanda.databinding.DialogInputBinding
import com.au.formpanda.dialog.CustomAlertDialog
import com.google.android.material.R
import com.google.android.material.bottomsheet.BottomSheetBehavior
import com.google.android.material.bottomsheet.BottomSheetDialogFragment
import com.google.android.material.dialog.MaterialAlertDialogBuilder

fun Dialog.screenPixels(screenHeightFloat: Float, screenWidthFloat: Float, context: Context) {
    val wm = context.getSystemService(Context.WINDOW_SERVICE) as WindowManager
    val displayMetrics = DisplayMetrics()
    wm.defaultDisplay.getMetrics(displayMetrics)
    val screenHeight = displayMetrics.heightPixels
    val screenWidth = displayMetrics.widthPixels
    val desiredHeight = (screenHeight * screenHeightFloat).toInt()
    val desiredWidth = (screenWidth * screenWidthFloat).toInt()
    this.findViewById<View>(R.id.design_bottom_sheet)?.let {
        BottomSheetBehavior.from(it).peekHeight = desiredHeight
    }
    this.findViewById<View>(R.id.design_bottom_sheet)?.let {
        BottomSheetBehavior.from(it).maxWidth = desiredWidth
    }
}

inline fun FragmentManager.showDialogFragment(
    dialogFragment: DialogFragment,
    tag: String,
    bundle: Bundle? = null,
    crossinline configureDialog: () -> Unit
) {
    val existingFragment = findFragmentByTag(tag)

    if (existingFragment == null) {
        dialogFragment.arguments = bundle
        configureDialog.invoke()
        dialogFragment.show(this, tag)
    }
}

inline fun FragmentManager.showBottomSheetFragment(
    bottomSheetFragment: BottomSheetDialogFragment,
    tag: String,
    bundle: Bundle? = null,
    crossinline configureBottomSheet: () -> Unit
) {
    val existingFragment = findFragmentByTag(tag) as? BottomSheetDialogFragment
    existingFragment?.dismissAllowingStateLoss()

    configureBottomSheet.invoke()
    bottomSheetFragment.arguments = bundle
    if (!isStateSaved) {
        bottomSheetFragment.show(this, tag)
    }
}

fun Context.showConfirmationAlertDialog(
    title: String,
    message: String,
    icon: Int,
    positiveButtonText: String,
    negativeButtonText: String,
    onPositiveClick: () -> Unit,
    onNegativeClick: () -> Unit
) {
    val customDialog = CustomAlertDialog(this)
    customDialog.setTitle(title)
    customDialog.setIcon(icon)
    customDialog.setMessage(message)
    customDialog.setPositiveButton(positiveButtonText) {
        onPositiveClick.invoke()
    }
    customDialog.setNegativeButton(negativeButtonText) {
        onNegativeClick.invoke()
        customDialog.hide()
    }
    customDialog.show()
}

fun Context.showSettingsDialog(packageName: String) {
    MaterialAlertDialogBuilder(
        this, R.style.MaterialAlertDialog_Material3
    ).setTitle(getString(com.au.formpanda.R.string.notification_permission_title))
        .setMessage(getString(com.au.formpanda.R.string.notification_permission_message))
        .setPositiveButton(getString(com.au.formpanda.R.string.ok)) { _, _ ->
            val intent = Intent(ACTION_APPLICATION_DETAILS_SETTINGS)
            intent.data = "package:$packageName".toUri()
            startActivity(intent)
        }.setNegativeButton(getString(com.au.formpanda.R.string.cancel), null).show()
}

inline fun <reified T : DialogFragment> newDialogInstance(
    argsBuilder: Bundle.() -> Unit
): T {
    val fragment = T::class.java.getDeclaredConstructor().newInstance()
    fragment.arguments = Bundle().apply(argsBuilder)
    return fragment
}

fun Context.showMaterialInputDialog(
    title: String,
    fieldName: String,
    text: String,
    minLength: Int,
    maxLength: Int,
    isAlphaNumeric: Boolean = true,
    onSave: (String) -> Unit
) {

    val binding = DialogInputBinding.inflate(LayoutInflater.from(this))

    val dialog = MaterialAlertDialogBuilder(this).setTitle(title).setView(binding.root)
        .setPositiveButton(this.getString(com.au.formpanda.R.string.save), null)
        .setNegativeButton(this.getString(com.au.formpanda.R.string.cancel)) { d, _ -> d.dismiss() }
        .create()
    binding.etInput.setSafeText(text = text)
    binding.length = maxLength
    dialog.setOnShowListener {

        val positiveBtn = dialog.getButton(AlertDialog.BUTTON_POSITIVE)
        val negativeBtn = dialog.getButton(AlertDialog.BUTTON_NEGATIVE)
        dialog.window?.decorView?.layoutDirection = View.LAYOUT_DIRECTION_LTR

        positiveBtn.setTextColor(
            ContextCompat.getColor(
                this, com.au.formpanda.R.color.color_FF4D6BFF
            )
        )
        negativeBtn.setTextColor(
            ContextCompat.getColor(
                this, com.au.formpanda.R.color.color_FF4D6BFF
            )
        )

        positiveBtn.setOnClickListener {

            val input = binding.etInput.text?.safeToString()

            val value = input?.trim()
            when {
                value.isNullOrEmpty() -> {
                    binding.etInput.error = "$fieldName is required"
                }

                value.length !in minLength..maxLength -> {
                    binding.etInput.error =
                        "$fieldName must be between $minLength to $maxLength characters"
                }

                isAlphaNumeric && !value.matches(alphaNumericRegex) -> {
                    binding.etInput.error = "$fieldName must be an alpha-numeric value"
                }

                else -> {
                    binding.etInput.error = null
                    onSave(input)
                    dialog.dismiss()
                }
            }
        }
    }

    dialog.show()
}