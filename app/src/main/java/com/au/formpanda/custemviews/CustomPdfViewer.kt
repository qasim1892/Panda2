/*
 * Copyright (c) 2024 Qasim Abbasi
 */

package com.au.formpanda.custemviews

import android.annotation.SuppressLint
import android.content.Context
import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Paint
import android.graphics.pdf.PdfRenderer
import android.os.ParcelFileDescriptor
import android.util.AttributeSet
import android.view.MotionEvent
import android.view.View
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.runBlocking
import kotlinx.coroutines.withContext
import java.io.File
import java.io.IOException
import java.net.URL

class CustomPdfViewer @JvmOverloads constructor(
    context: Context,
    attrs: AttributeSet? = null,
    defStyleAttr: Int = 0
) : View(context, attrs, defStyleAttr) {

    private var pdfRenderer: PdfRenderer? = null
    private var currentPage: PdfRenderer.Page? = null
    private var pageIndex = 0
    private val paint = Paint()

    init {
        paint.color = Color.BLACK
    }

    private fun openPdf(file: File) {
        try {
            closeRenderer()
            val fileDescriptor = ParcelFileDescriptor.open(file, ParcelFileDescriptor.MODE_READ_WRITE)
            pdfRenderer = PdfRenderer(fileDescriptor)
            currentPage = pdfRenderer?.openPage(pageIndex)
            invalidate()
        } catch (e: IOException) {
            e.printStackTrace()
        }
    }
    fun openPdfFromUrl(context: Context, url: String) {
        try {
            runBlocking {
                launch {
                    val file = downloadPdfToFile(context, url)
                    openPdf(file)
                }

            }
        } catch (e: IOException) {
            e.printStackTrace()
        }
    }

    private suspend fun downloadPdfToFile(context: Context, url: String): File {
        return withContext(Dispatchers.IO) {
            try {
                val connection = URL(url).openConnection()
                connection.connect()
                val inputStream = connection.getInputStream()
                val outputFile = File(context.cacheDir, "temp_pdf_file.pdf")
                outputFile.outputStream().use { fileOut ->
                    inputStream.copyTo(fileOut)
                }
                outputFile
            } catch (e: IOException) {
                e.printStackTrace()
                null
            }!!
        }
    }


    private fun closeRenderer() {
        currentPage?.close()
        pdfRenderer?.close()
    }

    @SuppressLint("DrawAllocation")
    override fun onDraw(canvas: Canvas) {
        super.onDraw(canvas)
        if (currentPage == null) {
            return
        }

        val bitmap = Bitmap.createBitmap(width, height, Bitmap.Config.ARGB_8888)
        currentPage?.render(bitmap, null, null, PdfRenderer.Page.RENDER_MODE_FOR_DISPLAY)
        canvas.drawBitmap(bitmap, 0f, 0f, paint)
        bitmap.recycle()
    }

    @SuppressLint("ClickableViewAccessibility")
    override fun onTouchEvent(event: MotionEvent): Boolean {
        // Handle touch events for navigating pages if needed
        when (event.action) {
            MotionEvent.ACTION_DOWN -> {
                // Handle touch down event
            }
            MotionEvent.ACTION_MOVE -> {
                // Handle touch move event
            }
            MotionEvent.ACTION_UP -> {
                // Handle touch up event
            }
        }
        return true
    }

    override fun onDetachedFromWindow() {
        closeRenderer()
        super.onDetachedFromWindow()
    }
}
