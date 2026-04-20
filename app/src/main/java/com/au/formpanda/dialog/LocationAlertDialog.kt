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
import com.au.formpanda.extensions.setTextAsHtml
import com.google.android.material.button.MaterialButton

@SuppressLint("InflateParams")
class LocationAlertDialog(context: Context) {
    private var dialog: AlertDialog
    private var dialogView: View

    init {
        val builder = AlertDialog.Builder(context, R.style.alert_dialog)
        val inflater = LayoutInflater.from(context)
        dialogView = inflater.inflate(R.layout.location_alert_dialog, null)
        builder.setView(dialogView)
        dialog = builder.create()
    }

    fun setLocationButtonClick(onClickListener: () -> Unit) {
        val locationButton = dialogView.findViewById<MaterialButton>(R.id.btn_location)
        locationButton.setOnClickListener {
            onClickListener.invoke()
            dialog.dismiss()
        }
    }

    fun setManualButtonClick(onClickListener: () -> Unit) {
        val manualButton = dialogView.findViewById<TextView>(R.id.text_select)
        manualButton.setTextAsHtml(dialogView.context.getString(R.string.select_it_manually))
        manualButton.setOnClickListener {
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
