package com.au.formpanda.extensions

import android.app.AlertDialog
import android.content.Context
import android.content.Intent
import android.view.View
import androidx.core.content.ContextCompat
import androidx.core.net.toUri
import com.au.formpanda.R

fun Context.showCustomDialog(
    title: String,
    message: String,
    iconResId: Int? = null,
    positiveText: String,
    negativeText: String? = null,
    positiveAction: (() -> Unit)? = null,
    negativeAction: (() -> Unit)? = null,
    isCancelable: Boolean = false,
    onDismiss: (() -> Unit)? = null
): AlertDialog {
    val builder = AlertDialog.Builder(this).apply {
        setTitle(title)
        setMessage(message)
        setCancelable(isCancelable)
        iconResId?.let { setIcon(it) }

        setPositiveButton(positiveText) { _, _ -> positiveAction?.invoke() }
        negativeText?.let {
            setNegativeButton(it) { _, _ -> negativeAction?.invoke() }
        }
    }

    val dialog = builder.create()
    dialog?.window?.decorView?.layoutDirection = View.LAYOUT_DIRECTION_LTR
    dialog.show()
    dialog.getButton(AlertDialog.BUTTON_POSITIVE)
        ?.setTextColor(ContextCompat.getColor(this, R.color.color_FF4D6BFF))
    dialog.getButton(AlertDialog.BUTTON_NEGATIVE)
        ?.setTextColor(ContextCompat.getColor(this, R.color.color_FF4D6BFF))
    dialog.setOnDismissListener { onDismiss?.invoke() }

    return dialog
}

fun Context.redirectToPlayStore() {
    val appPackageName = packageName
    try {
        startActivity(Intent(Intent.ACTION_VIEW, "market://details?id=$appPackageName".toUri()))
    } catch (e: Exception) {
        startActivity(
            Intent(
                Intent.ACTION_VIEW,
                "https://play.google.com/store/apps/details?id=$appPackageName".toUri()
            )
        )
    }
}