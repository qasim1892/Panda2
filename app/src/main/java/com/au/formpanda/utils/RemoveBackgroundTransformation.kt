/*
 * Copyright (c) 2024 Qasim Abbasi
 */

package com.au.formpanda.utils

import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Paint
import com.bumptech.glide.load.engine.bitmap_recycle.BitmapPool
import com.bumptech.glide.load.resource.bitmap.BitmapTransformation
import java.security.MessageDigest
import kotlin.math.abs
import androidx.core.graphics.get

class RemoveBackgroundTransformation : BitmapTransformation() {

    override fun transform(pool: BitmapPool, toTransform: Bitmap, outWidth: Int, outHeight: Int): Bitmap {
        val resultBitmap = pool[outWidth, outHeight, Bitmap.Config.ARGB_8888]

        val canvas = Canvas(resultBitmap)
        val paint = Paint().apply {
            isAntiAlias = false
        }
        canvas.drawColor(Color.TRANSPARENT)
        val thresholdColor = Color.WHITE
        val tolerance = 30

        for (x in 0 until toTransform.width) {
            for (y in 0 until toTransform.height) {
                val pixelColor = toTransform[x, y]
                val red = Color.red(pixelColor)
                val green = Color.green(pixelColor)
                val blue = Color.blue(pixelColor)

                if (abs(red - Color.red(thresholdColor)) > tolerance ||
                    abs(green - Color.green(thresholdColor)) > tolerance ||
                    abs(blue - Color.blue(thresholdColor)) > tolerance
                ) {
                    canvas.drawPoint(x.toFloat(), y.toFloat(), paint)
                }
            }
        }

        return resultBitmap
    }

    override fun updateDiskCacheKey(messageDigest: MessageDigest) {
        messageDigest.update("RemoveBackgroundTransformation".toByteArray())
    }
}
