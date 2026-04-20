/*
 * Copyright (c) 2023 Qasim Abbasi
 */

package com.au.formpanda.dialog

import android.annotation.SuppressLint
import android.app.AlertDialog
import android.content.Context
import android.view.LayoutInflater
import android.view.View
import android.widget.TextView
import com.au.formpanda.R

@SuppressLint("InflateParams")
class BarcodePhotoAlertDialog(context: Context) {
    private var dialog: AlertDialog
    private var dialogView: View
    private var tvDesc: TextView? = null

    init {
        val builder = AlertDialog.Builder(context, R.style.alert_dialog)
        val inflater = LayoutInflater.from(context)
        dialogView = inflater.inflate(R.layout.barcode_photo_alert_dialog, null)
        builder.setView(dialogView)
        dialog = builder.create()
        dialog.setCancelable(false)
        tvDesc = dialogView.findViewById(R.id.text_description)
    }

    fun setOkButtonClick(onClickListener: () -> Unit) {
        val okButton = dialogView.findViewById<TextView>(R.id.tv_ok)
        okButton.setOnClickListener {
            onClickListener.invoke()
            dialog.dismiss()
        }
    }

    fun setCancelButtonClick(onClickListener: () -> Unit) {
        val cancelButton = dialogView.findViewById<TextView>(R.id.text_cancel)
        cancelButton.setOnClickListener {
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
