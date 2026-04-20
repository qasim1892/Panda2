package com.au.formpanda.geotag.model

import android.graphics.Typeface

data class TextOverlayStyle(
    var textSize: Float = 0f,
    var textTopMargin: Float = 1f,
    var typeface: Typeface? = null,
    var textColor: Int = 0,
    var backgroundColor: Int = 0,
    var backgroundHeight: Float = 0f,
    var backgroundLeft: Float = 0f,
    var radius: Float = 0f
)
