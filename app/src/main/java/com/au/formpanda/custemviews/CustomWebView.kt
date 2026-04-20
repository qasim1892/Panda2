/*
 * Copyright (c) 2024 Qasim Abbasi
 */

package com.au.formpanda.custemviews

import android.content.Context
import android.util.AttributeSet
import android.webkit.WebView

class CustomWebView : WebView {

    constructor(context: Context) : super(context)
    constructor(context: Context, attrs: AttributeSet) : super(context, attrs)
    constructor(context: Context, attrs: AttributeSet, defStyle: Int) : super(
        context, attrs, defStyle
    )
}