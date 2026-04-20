/*
 * Copyright (c) 2024 Qasim Abbasi
 */

package com.au.formpanda.custemviews


import android.content.Context
import android.util.AttributeSet
import androidx.appcompat.widget.AppCompatButton


class CustomButton : AppCompatButton {
    constructor(context: Context?) : super(context!!)
    constructor(context: Context, attrs: AttributeSet?) : super(context, attrs) {
     /*   val a = context.theme.obtainStyledAttributes(attrs, R.styleable.CustomEditText, 0, 0)
        val fontName = a.getInteger(R.styleable.CustomEditText_fontName, 0)
        this.typeface = getFont(context, fontName)
        transformationMethod = null*/
    }

    constructor(context: Context?, attrs: AttributeSet?, defStyleAttr: Int) : super(
        context!!, attrs, defStyleAttr
    )
}