/*
 * Copyright (c) Qasim Abbasi 2025.
 */

package com.au.formpanda.custemviews

import android.text.Spannable
import android.text.SpannableString
import android.text.method.LinkMovementMethod
import android.text.style.ClickableSpan
import android.text.style.ForegroundColorSpan
import android.view.View
import android.widget.TextView
import androidx.core.content.ContextCompat

fun TextView.makeTextViewResizable(
    maxLines: Int,
    expandText: String = "See More",
    collapseText: String = "See Less",
    expandTextColorRes: Int,
    collapseTextColorRes: Int
) {
    if (this.layout == null) {
        // Wait for the layout to be ready
        this.post { makeTextViewResizable(maxLines, expandText, collapseText, expandTextColorRes, collapseTextColorRes) }
        return
    }

    val originalText = this.text.toString()

    if (this.lineCount <= maxLines) {
        return // No need to add expand/collapse if text fits within maxLines
    }

    val visibleTextLength = layout.getLineEnd(maxLines - 1) // Get the end index of visible text
    val truncatedText = originalText.substring(0, visibleTextLength).trim() + "..."

    // "See More" SpannableString
    val spannableExpand = SpannableString("$truncatedText $expandText")
    spannableExpand.setSpan(object : ClickableSpan() {
        override fun onClick(widget: View) {
            // "See Less" SpannableString
            val spannableCollapse = SpannableString("$originalText $collapseText")
            spannableCollapse.setSpan(object : ClickableSpan() {
                override fun onClick(widget: View) {
                    // Collapse the text back to "See More"
                    this@makeTextViewResizable.text = spannableExpand
                    this@makeTextViewResizable.movementMethod = LinkMovementMethod.getInstance()
                }
            }, originalText.length + 1, spannableCollapse.length, Spannable.SPAN_EXCLUSIVE_EXCLUSIVE)

            // Set color for "See Less"
            val collapseColor = ForegroundColorSpan(ContextCompat.getColor(context, collapseTextColorRes))
            spannableCollapse.setSpan(collapseColor, originalText.length + 1, spannableCollapse.length, Spannable.SPAN_EXCLUSIVE_EXCLUSIVE)

            this@makeTextViewResizable.text = spannableCollapse
            this@makeTextViewResizable.movementMethod = LinkMovementMethod.getInstance()
        }
    }, truncatedText.length + 1, spannableExpand.length, Spannable.SPAN_EXCLUSIVE_EXCLUSIVE)

    // Set color for "See More"
    val expandColor = ForegroundColorSpan(ContextCompat.getColor(context, expandTextColorRes))
    spannableExpand.setSpan(expandColor, truncatedText.length + 1, spannableExpand.length, Spannable.SPAN_EXCLUSIVE_EXCLUSIVE)

    this.text = spannableExpand
    this.movementMethod = LinkMovementMethod.getInstance()
}
