/*
 * Copyright (c) 2023 Qasim Abbasi
 */

package com.au.formpanda.dialog

import android.annotation.SuppressLint
import android.app.AlertDialog
import android.content.Context
import android.view.LayoutInflater
import android.view.View
import android.widget.Button
import android.widget.ImageView
import android.widget.TextView
import com.au.formpanda.R
import com.au.formpanda.extensions.safeUnwrap

@SuppressLint("InflateParams")
class CustomAlertDialog(context: Context) {
    private var dialog: AlertDialog
    private var dialogView: View

    init {
        val builder = AlertDialog.Builder(context, R.style.alert_dialog)
        val inflater = LayoutInflater.from(context)
        dialogView = inflater.inflate(R.layout.custom_alert_dialog, null)
        builder.setView(dialogView)
        dialog = builder.create()

    }

    fun setTitle(titleResId: String) {
        val titleView = dialogView.findViewById<TextView>(R.id.text_title)
        titleView.text = titleResId.safeUnwrap()
    }


    fun setMessage(messageResId: String) {
        val messageView = dialogView.findViewById<TextView>(R.id.text_description)
        messageView.text = messageResId.safeUnwrap()
    }

    fun setIcon(icon: Int) {
        val iconView = dialogView.findViewById<ImageView>(R.id.imgLogo)
        iconView.setImageResource(icon)
    }


    fun setPositiveButton(text: String, onClickListener: () -> Unit) {
        val yesButton = dialogView.findViewById<Button>(R.id.btn_ok)
        yesButton.text = text
        yesButton.setOnClickListener {
            onClickListener.invoke()
            dialog.dismiss()
        }
    }

    fun setNegativeButton(text: String, onClickListener: () -> Unit) {
        val noButton = dialogView.findViewById<Button>(R.id.btn_cancel)
        noButton.text = text
        noButton.setOnClickListener {
            onClickListener.invoke()
            dialog.dismiss()
        }
    }

    fun show() {
        dialog.show()
    }

    fun hide() {
        if (dialog.isShowing) {
            dialog.hide()
        }
    }
}
