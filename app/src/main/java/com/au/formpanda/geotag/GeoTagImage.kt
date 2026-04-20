package com.au.formpanda.geotag

import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.graphics.Canvas
import android.graphics.Paint
import android.location.Location
import android.net.Uri
import android.os.Build
import androidx.core.content.ContextCompat
import androidx.core.content.res.ResourcesCompat
import androidx.core.graphics.scale
import com.au.formpanda.R
import com.au.formpanda.extensions.calculateInSampleSize
import com.au.formpanda.extensions.formatLatLng
import com.au.formpanda.extensions.formatWithTimeZone
import com.au.formpanda.extensions.getCurrentDateTimeWithTimeZone
import com.au.formpanda.extensions.logCrashlytics
import com.au.formpanda.extensions.safeUnwrap
import com.au.formpanda.extensions.saveBitmapToGallery
import com.au.formpanda.geotag.model.ImageDetails
import java.util.Date

class GeoTagImage(val context: Context) {

    private var imageDetails: ImageDetails = ImageDetails()

    fun createImage(
        jobId: String?, fileUri: Uri?, fileName: String?, location: Location?
    ) {
        try {
            requireNotNull(fileUri) { "Uri cannot be null" }

            imageDetails = ImageDetails().apply {
                this@apply.jobId = jobId.safeUnwrap()

                locationInfo.location = location

                metadata.fileUri = fileUri
                metadata.fileName = fileName

                style.apply {
                    textSize = 20f
                    typeface = ResourcesCompat.getFont(context, R.font.open_sans_bold)
                    radius = 0f
                    backgroundColor = ContextCompat.getColor(context, R.color.image_background)
                    textColor = ContextCompat.getColor(context, R.color.white_light_dark)
                    backgroundHeight = 0f
                }
            }
            initialization()
        } catch (ex: Exception) {
            logCrashlytics(
                throwable = ex,
                tag = "createImage",
                message = "createImage function exception: ${ex.localizedMessage}"
            )
        }
    }

    private fun initialization() {
        imageDetails.metadata.bitmapWidth *= 2
        imageDetails.metadata.bitmapHeight *= 2
        imageDetails.style.textSize *= 2
    }

    private fun createBitmap(): Bitmap {
        val b = Bitmap.createBitmap(
            imageDetails.metadata.bitmapWidth,
            imageDetails.metadata.bitmapHeight,
            Bitmap.Config.ARGB_8888
        )
        val canvas = Canvas(b)
        canvas.drawRGB(255, 255, 255)
        copyTheImage(canvas)
        return b
    }

    private fun copyTheImage(canvas: Canvas) {
        val uri = imageDetails.metadata.fileUri ?: return

        try {
            val options = BitmapFactory.Options().apply {
                inJustDecodeBounds = true
            }
            context.contentResolver.openInputStream(uri)?.use { inputStream ->
                BitmapFactory.decodeStream(inputStream, null, options)
            }

            options.inSampleSize = calculateInSampleSize(
                options, imageDetails.metadata.bitmapWidth, imageDetails.metadata.bitmapHeight
            )
            options.inJustDecodeBounds = false
            context.contentResolver.openInputStream(uri)?.use { inputStream ->
                val bitmap = BitmapFactory.decodeStream(inputStream, null, options) ?: return

                imageDetails.metadata.bitmap = bitmap
            } ?: return

        } catch (ex: Exception) {
            logCrashlytics(
                throwable = ex,
                tag = "copyTheImage",
                message = "Image not found or failed to decode: ${ex.message}"
            )
            return
        }

        val bitmap = imageDetails.metadata.bitmap ?: return
        val design = Paint()
        val scaledBmp = bitmap.scale(
            imageDetails.metadata.bitmapWidth, imageDetails.metadata.bitmapHeight, false
        )
        canvas.drawBitmap(scaledBmp, 0f, 0f, design)

        val textPaint = Paint().apply {
            color = imageDetails.style.textColor
            textAlign = Paint.Align.LEFT
            typeface = imageDetails.style.typeface
            textSize = imageDetails.style.textSize
        }

        val padding = dpToPx(10f)
        val lineSpacing = imageDetails.style.textSize * 0.05f
        val maxTextWidth = canvas.width - (padding * 2)

        prepareElementList()

        // Wrap text
        val wrappedLines = mutableListOf<String>()
        for (item in imageDetails.elementsList) {
            wrappedLines.addAll(wrapText(item, textPaint, maxTextWidth))
        }

        val fm = textPaint.fontMetrics
        val singleLineHeight = fm.descent - fm.ascent
        val totalTextContentHeight =
            (wrappedLines.size * singleLineHeight) + ((wrappedLines.size - 1).coerceAtLeast(0) * lineSpacing)

        val backgroundHeight = totalTextContentHeight + (padding * 2)

        imageDetails.style.backgroundHeight = backgroundHeight

        // Draw Background
        val rectPaint = Paint()
        rectPaint.color = imageDetails.style.backgroundColor
        rectPaint.style = Paint.Style.FILL

        imageDetails.style.backgroundLeft = 0f
        canvas.drawRoundRect(
            imageDetails.style.backgroundLeft,
            canvas.height - backgroundHeight,
            (canvas.width).toFloat(),
            (canvas.height).toFloat(),
            dpToPx(imageDetails.style.radius),
            dpToPx(imageDetails.style.radius),
            rectPaint
        )

        // Draw Text
        var currentY = canvas.height - backgroundHeight + padding - fm.ascent

        for (line in wrappedLines) {
            canvas.drawText(line, padding, currentY, textPaint)
            currentY += singleLineHeight + lineSpacing
        }
    }

    private fun prepareElementList() {
        imageDetails.elementsList.clear()
        imageDetails.locationInfo.latLng = context.formatLatLng(
            latitude = imageDetails.locationInfo.location?.latitude.safeUnwrap(),
            longitude = imageDetails.locationInfo.location?.longitude.safeUnwrap()
        ) ?: ""
        imageDetails.elementsList.add(element = imageDetails.locationInfo.latLng)
        val jobNum = "${context.getString(R.string.job_id)} ${imageDetails.jobId}"
        imageDetails.elementsList.add(element = jobNum)
        val locTime = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            Date().formatWithTimeZone()
        } else {
            getCurrentDateTimeWithTimeZone()
        }
        imageDetails.elementsList.add(element = locTime)

        imageDetails.elementsList.add(
            element = imageDetails.metadata.fileName.safeUnwrap()
        )
    }

    private fun wrapText(text: String, paint: Paint, maxWidth: Float): List<String> {
        val lines = mutableListOf<String>()
        var currentLine = ""

        text.split(" ").forEach { word ->
            val testLine = if (currentLine.isEmpty()) word else "$currentLine $word"
            if (paint.measureText(testLine) <= maxWidth) {
                currentLine = testLine
            } else {
                lines.add(element = currentLine)
                currentLine = word
            }
        }

        if (currentLine.isNotEmpty()) {
            lines.add(element = currentLine)
        }

        return lines
    }

    private fun dpToPx(dp: Float): Float {
        return dp * context.resources.displayMetrics.density
    }

    fun getGeoTagBitmap(): Bitmap? {
        return try {
            val finalBitmap = createBitmap()
            context.saveBitmapToGallery(
                bitmap = finalBitmap, fileName = imageDetails.metadata.fileName.safeUnwrap()
            )
            return finalBitmap
        } catch (ex: Exception) {
            logCrashlytics(
                throwable = ex,
                tag = "getGeoTagBitmap",
                message = "getGeoTagBitmap failed in GeoTag:${ex.message}"
            )
            createBitmap()

        }
    }

    fun setBackgroundColor(backgroundColor: Int) {
        imageDetails.style.backgroundColor = backgroundColor
    }

    fun setTextColor(textColor: Int) {
        imageDetails.style.textColor = textColor
    }

}