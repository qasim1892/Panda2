package com.au.formpanda.extensions

import android.graphics.Color
import android.text.SpannableString
import android.text.SpannableStringBuilder
import android.text.Spanned
import android.text.style.ForegroundColorSpan
import android.view.View
import android.widget.EditText
import android.widget.TextView
import com.google.android.material.textfield.TextInputLayout

fun View.setGoneOrVisible(condition: Boolean) {
    if (condition) this.gone() else this.visible()
}

fun View.setVisible(isVisible: Boolean) {
    if (isVisible) this.visible() else this.gone()
}

fun TextView.setLabelWithAsterisk(label: String, isAsteriskRed: Boolean = true) {
    val spannable = SpannableStringBuilder(label)
    if (isAsteriskRed) {
        val asterisk = SpannableString(" *")
        asterisk.setSpan(
            ForegroundColorSpan(Color.RED), 0, asterisk.length, Spanned.SPAN_EXCLUSIVE_EXCLUSIVE
        )
        spannable.append(asterisk)
    }
    this.text = spannable
}


fun setViewsEnabled(isEnabled: Boolean, vararg views: View) {
    views.forEach { view ->
        view.isEnabled = isEnabled
        view.isClickable = isEnabled
    }
}

fun EditText.setSafeTextWithErrorClear(value: String?) {
    setSafeText(value ?: "")
    (parent.parent as? TextInputLayout)?.error = null
}

fun EditText.setSafeTextWithErrorClear(value: String?, textInputLayout: TextInputLayout?) {
    setSafeText(value ?: "")
    textInputLayout?.error = null
}