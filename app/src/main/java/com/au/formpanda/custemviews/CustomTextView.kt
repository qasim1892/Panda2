/*
 * Copyright (c) 2024 Qasim Abbasi
 */

package com.au.formpanda.custemviews

import android.annotation.SuppressLint
import android.content.Context
import android.util.AttributeSet
import androidx.appcompat.widget.AppCompatTextView

class CustomTextView : AppCompatTextView {
    @SuppressLint("ResourceType")
    constructor(context: Context?) : super(context!!) {
       // this.typeface = getFont(context, 4)
    }

    constructor(context: Context, attrs: AttributeSet?) : super(context, attrs) {
      /*  val a = context.theme.obtainStyledAttributes(attrs, R.styleable.CustomEditText, 0, 0)
        val fontName = a.getInteger(R.styleable.CustomEditText_fontName, 1)
        this.typeface = getFont(context, fontName)
*/    }

    constructor(context: Context?, attrs: AttributeSet?, defStyleAttr: Int) : super(
        context!!, attrs, defStyleAttr
    )
}