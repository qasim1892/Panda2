package com.au.formpanda.extensions

import android.content.res.ColorStateList
import android.view.View
import android.widget.EditText
import androidx.annotation.ColorRes
import androidx.core.content.ContextCompat
import androidx.core.widget.doAfterTextChanged
import com.google.android.material.checkbox.MaterialCheckBox
import com.google.android.material.textfield.TextInputLayout

fun View.setBackgroundTint(@ColorRes colorRes: Int) {
    val color = ContextCompat.getColor(context, colorRes)
    backgroundTintList = ColorStateList.valueOf(color)
}

private var lastClickTime = 0L

fun isClickAllowed(interval: Long = 1000L): Boolean {
    val currentTime = System.currentTimeMillis()
    return if (currentTime - lastClickTime > interval) {
        lastClickTime = currentTime
        true
    } else {
        false
    }
}

fun MaterialCheckBox.clearTint() {
    this.buttonTintList = null
}
