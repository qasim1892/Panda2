/*
 * Copyright (c) 2023 Qasim Abbasi
 */

package com.au.formpanda.dialog

import android.annotation.SuppressLint
import android.app.AlertDialog
import android.app.Dialog
import android.content.Context
import android.graphics.Color
import android.os.Bundle
import android.view.LayoutInflater
import androidx.core.graphics.drawable.toDrawable
import com.au.formpanda.databinding.LayoutImageViewerBinding

@SuppressLint("InflateParams")
class ImageViewerDialog(context: Context, image: String) {
    private var dialog: AlertDialog
    private val dialogView: LayoutImageViewerBinding

    init {
        val inflater = LayoutInflater.from(context)
        val binding = LayoutImageViewerBinding.inflate(inflater)
        dialogView = binding
        val builder = AlertDialog.Builder(context)
        dialog = builder.create()
        dialog.window?.setBackgroundDrawable(Color.TRANSPARENT.toDrawable())
        dialog.window?.setDimAmount(0.8f)
        dialog.setView(dialogView.root)
        binding.image = image
    }

    fun setCloseButton(onClickListener: () -> Unit) {
        dialogView.imgClose.setOnClickListener {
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
