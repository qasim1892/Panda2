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
import com.au.formpanda.extensions.setSafeText

@SuppressLint("InflateParams")
class AboutLocationAlertDialog(context: Context) {
    private var dialog: AlertDialog
    private var dialogView: View
    private var tvDesc: TextView? = null

    init {
        val builder = AlertDialog.Builder(context, R.style.alert_dialog)
        val inflater = LayoutInflater.from(context)
        dialogView = inflater.inflate(R.layout.about_location_alert, null)
        builder.setView(dialogView)
        dialog = builder.create()
        dialog.setCancelable(false)
        tvDesc = dialogView.findViewById(R.id.text_description)
        tvDesc?.setSafeText("${context.getString(R.string.app_name)} ${context.getString(R.string.about_location_desc)}")
    }

    fun seUnderstoodButtonClick(onClickListener: () -> Unit) {
        val understoodButton = dialogView.findViewById<TextView>(R.id.text_understood)
        val cancelButton = dialogView.findViewById<TextView>(R.id.text_cancel)
        understoodButton.setOnClickListener {
            onClickListener.invoke()
            dialog.dismiss()
        }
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
