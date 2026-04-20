package com.au.formpanda.geotag.model

import android.graphics.Bitmap
import android.net.Uri

data class ImageMetaData(
    var fileUri: Uri? = null,
    var fileName: String? = null,
    var bitmap: Bitmap? = null,
    var  bitmapWidth: Int =800,
    var bitmapHeight: Int =900
)