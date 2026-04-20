/*
 * Copyright (c) 2025 Qasim Abbasi
 */

package com.au.formpanda.extensions

import android.content.ContentValues
import android.content.Context
import android.graphics.Bitmap
import android.graphics.Bitmap.CompressFormat
import android.graphics.BitmapFactory
import android.graphics.Matrix
import android.net.Uri
import android.os.Build
import android.os.Build.VERSION.SDK_INT
import android.os.Environment
import android.provider.MediaStore
import android.util.Base64
import androidx.exifinterface.media.ExifInterface
import com.au.formpanda.utils.Utils.JPEG_IMAGE
import java.io.ByteArrayOutputStream
import java.io.File
import java.io.FileOutputStream
import java.io.IOException
import kotlin.math.max
import androidx.core.graphics.scale


fun calculateInSampleSize(options: BitmapFactory.Options, reqWidth: Int, reqHeight: Int): Int {
    val (height: Int, width: Int) = options.outHeight to options.outWidth
    var inSampleSize = 1

    if (height > reqHeight || width > reqWidth) {
        val halfHeight: Int = height / 2
        val halfWidth: Int = width / 2

        while (halfHeight / inSampleSize >= reqHeight && halfWidth / inSampleSize >= reqWidth) {
            inSampleSize *= 2
        }
    }
    return inSampleSize
}

fun Bitmap.bitmapToFile(context: Context): File? {
    val file = File(context.cacheDir, "${System.currentTimeMillis()}$JPEG_IMAGE")
    return try {
        FileOutputStream(file).use { fileOutputStream ->
            this@bitmapToFile.compress(CompressFormat.JPEG, 100, fileOutputStream)
            fileOutputStream.flush()
            fileOutputStream.close()
        }
        file
    } catch (ex: IOException) {
        null
    }

}

fun String?.filepathToBitmap(): Bitmap? {
    if (this.isNullOrEmpty()) return null

    val file = File(this)
    if (!file.exists()) return null

    return try {
        val bitmap = BitmapFactory.decodeFile(file.absolutePath) ?: return null

        val exif = ExifInterface(file.absolutePath)
        val orientation = exif.getAttributeInt(
            ExifInterface.TAG_ORIENTATION, ExifInterface.ORIENTATION_NORMAL
        )

        val matrix = Matrix()
        when (orientation) {
            ExifInterface.ORIENTATION_ROTATE_90 -> matrix.postRotate(90f)
            ExifInterface.ORIENTATION_ROTATE_180 -> matrix.postRotate(180f)
            ExifInterface.ORIENTATION_ROTATE_270 -> matrix.postRotate(270f)
            ExifInterface.ORIENTATION_FLIP_HORIZONTAL -> matrix.postScale(-1f, 1f)
            ExifInterface.ORIENTATION_FLIP_VERTICAL -> matrix.postScale(1f, -1f)
        }

        Bitmap.createBitmap(
            bitmap, 0, 0, bitmap.width, bitmap.height, matrix, true
        )
    } catch (e: Exception) {
        e.printStackTrace()
        null
    }
}

fun Bitmap.bitmapToUri(context: Context): Uri? {
    return try {
        val fileName = "${System.currentTimeMillis()}$JPEG_IMAGE"
        val cacheDir = File(context.cacheDir, "images").apply { mkdirs() }
        val file = File(cacheDir, fileName)

        FileOutputStream(file).use { outputStream ->
            this.compress(CompressFormat.JPEG, 85, outputStream)
        }
        Uri.fromFile(file)
    } catch (e: Exception) {
        e.printStackTrace()
        null
    }
}

/*fun Bitmap.bitmapToBase64(maxResolution: Int? = 1250): String? {
    var resizedBitmap: Bitmap? = null
    return try {
        val resolution = if (maxResolution == null || maxResolution == 0) 1250 else maxResolution

        resizedBitmap = resizeBitmapMaintainingAspectRatio(
            bitmap = this, maxResolution = resolution, orientation = 0
        )

        val outputStream = ByteArrayOutputStream()
        resizedBitmap.compress(CompressFormat.JPEG, 80, outputStream)

        // RECYCLE resizedBitmap immediately after compression IF it's not the same as 'this'
        if (resizedBitmap != this) {
            resizedBitmap.recycle()
            resizedBitmap = null
        }

        val byteArray = outputStream.toByteArray()
        outputStream.close()
        Base64.encodeToString(byteArray, Base64.NO_WRAP)
    } catch (e: Throwable) {
        e.printStackTrace()
        logCrashlytics(
            throwable = e,
            tag = "bitmapToBase64",
            message = "Conversion failed on ${Build.MODEL}: ${e.message}"
        )

        // Safety cleanup on failure
        if (resizedBitmap != null && resizedBitmap != this && !resizedBitmap.isRecycled) {
            resizedBitmap.recycle()
        }
        null
    }
}*/
fun Bitmap.bitmapToBase64(maxResolution: Int? = 1250): String? {

    var resizedBitmap: Bitmap? = null

    return try {

        val resolution = if (maxResolution == null || maxResolution == 0) 1250 else maxResolution

        val width = this.width
        val height = this.height

        if (width <= 0 || height <= 0) return null

        val ratio = width.toFloat() / height.toFloat()

        val newWidth: Int
        val newHeight: Int

        if (width > height) {
            newWidth = resolution
            newHeight = max(1, (resolution / ratio).toInt())
        } else {
            newHeight = resolution
            newWidth = max(1, (resolution * ratio).toInt())
        }

        resizedBitmap = this.scale(newWidth, newHeight)

        ByteArrayOutputStream().use { stream ->

            resizedBitmap.compress(
                Bitmap.CompressFormat.JPEG,
                80,
                stream
            )

            val byteArray = stream.toByteArray()

            Base64.encodeToString(byteArray, Base64.NO_WRAP)
        }

    } catch (e: Throwable) {

        logCrashlytics(
            throwable = e,
            tag = "bitmapToBase64",
            message = "Conversion failed on ${Build.MODEL}: ${e.message}"
        )

        null

    } finally {

        if (resizedBitmap != null &&
            resizedBitmap != this &&
            !resizedBitmap.isRecycled
        ) {
            resizedBitmap.recycle()
        }
    }
}

fun Uri.uriToBase64Image(context: Context, maxResolution: Int? = 1200): String? {
    return try {
        val resolution = if (maxResolution == null || maxResolution == 0) 1250 else maxResolution

        val options = BitmapFactory.Options().apply {
            inJustDecodeBounds = true
        }
        context.contentResolver.openInputStream(this)?.use { stream ->
            BitmapFactory.decodeStream(stream, null, options)
        }

        options.inSampleSize = calculateInSampleSize(options, resolution, resolution)
        options.inJustDecodeBounds = false

        val originalBitmap = context.contentResolver.openInputStream(this)?.use { stream ->
            BitmapFactory.decodeStream(stream, null, options)
        } ?: return null

        var orientation = ExifInterface.ORIENTATION_NORMAL
        context.contentResolver.openInputStream(this)?.use { stream ->
            val exif = ExifInterface(stream)
            orientation = exif.getAttributeInt(
                ExifInterface.TAG_ORIENTATION, ExifInterface.ORIENTATION_NORMAL
            )
        }
        val resizedBitmap = resizeBitmapMaintainingAspectRatio(
            bitmap = originalBitmap, maxResolution = resolution, orientation = orientation
        )
        val outputStream = ByteArrayOutputStream()
        resizedBitmap.compress(CompressFormat.JPEG, 85, outputStream)
        val byteArray = outputStream.toByteArray()
        Base64.encodeToString(byteArray, Base64.NO_WRAP)

    } catch (e: Throwable) {
        e.printStackTrace()
        null
    }
}

fun resizeBitmapMaintainingAspectRatio(
    bitmap: Bitmap, maxResolution: Int, orientation: Int
): Bitmap {

    val width = bitmap.width
    val height = bitmap.height

    val ratio = width.toFloat() / height.toFloat()

    val newWidth: Int
    val newHeight: Int

    if (width > height) {
        newWidth = maxResolution
        newHeight = (maxResolution / ratio).toInt()
    } else {
        newHeight = maxResolution
        newWidth = (maxResolution * ratio).toInt()
    }

    val matrix = Matrix()
    when (orientation) {
        ExifInterface.ORIENTATION_ROTATE_90 -> matrix.postRotate(90f)
        ExifInterface.ORIENTATION_ROTATE_180 -> matrix.postRotate(180f)
        ExifInterface.ORIENTATION_ROTATE_270 -> matrix.postRotate(270f)
        ExifInterface.ORIENTATION_FLIP_HORIZONTAL -> matrix.postScale(-1f, 1f)
        ExifInterface.ORIENTATION_FLIP_VERTICAL -> matrix.postScale(1f, -1f)
        ExifInterface.ORIENTATION_TRANSPOSE -> {
            matrix.postRotate(90f)
            matrix.postScale(-1f, 1f)
        }

        ExifInterface.ORIENTATION_TRANSVERSE -> {
            matrix.postRotate(270f)
            matrix.postScale(-1f, 1f)
        }
    }

    matrix.postScale(newWidth.toFloat() / width, newHeight.toFloat() / height)

    return Bitmap.createBitmap(bitmap, 0, 0, width, height, matrix, true)
}

fun String.convertUri(): Uri {
    return Uri.fromFile(File(this))
}

fun Bitmap.fixRotation(rotationDegrees: Int, isFrontCam: Boolean): Bitmap {
    val matrix = Matrix()
    matrix.postRotate(rotationDegrees.toFloat())
    if (isFrontCam) {
        matrix.postScale(-1f, 1f)
    } else {
        matrix.postScale(1f, 1f)
    }
    return Bitmap.createBitmap(this, 0, 0, width, height, matrix, true)
}

fun File.toCorrectedBitmap(): Bitmap? {
    val bitmap = BitmapFactory.decodeFile(absolutePath) ?: return null
    val exif = ExifInterface(absolutePath)

    val rotation = when (exif.getAttributeInt(
        ExifInterface.TAG_ORIENTATION, ExifInterface.ORIENTATION_NORMAL
    )) {
        ExifInterface.ORIENTATION_ROTATE_90 -> 90
        ExifInterface.ORIENTATION_ROTATE_180 -> 180
        ExifInterface.ORIENTATION_ROTATE_270 -> 270
        else -> 0
    }

    if (rotation == 0) return bitmap

    val matrix = Matrix().apply { postRotate(rotation.toFloat()) }
    return Bitmap.createBitmap(bitmap, 0, 0, bitmap.width, bitmap.height, matrix, true)
}

fun Context.saveBitmapToGallery(
    bitmap: Bitmap, fileName: String
) {
    val appContext = applicationContext
    val currentTime = System.currentTimeMillis()
    val contentValues = ContentValues().apply {
        put(MediaStore.Images.Media.DISPLAY_NAME, fileName)
        put(MediaStore.Images.Media.MIME_TYPE, "image/jpeg")

        if (SDK_INT >= Build.VERSION_CODES.Q) {
            put(
                MediaStore.Images.Media.RELATIVE_PATH,
                Environment.DIRECTORY_PICTURES + File.separator + "FormPanda"
            )
            put(MediaStore.Images.Media.IS_PENDING, 1)
        }

        put(MediaStore.Images.Media.DATE_TAKEN, currentTime)
        put(MediaStore.Images.Media.DATE_ADDED, currentTime / 1000)
        put(MediaStore.Images.Media.DATE_MODIFIED, currentTime / 1000)
        put(MediaStore.Images.Media.ORIENTATION, 0)
    }

    val resolver = appContext.contentResolver
    val uri = if (SDK_INT >= Build.VERSION_CODES.Q) {
        try {
            resolver.insert(
                MediaStore.Images.Media.getContentUri(MediaStore.VOLUME_EXTERNAL_PRIMARY),
                contentValues
            )
        } catch (e: Exception) {
            resolver.insert(MediaStore.Images.Media.EXTERNAL_CONTENT_URI, contentValues)
        }
    } else {
        resolver.insert(MediaStore.Images.Media.EXTERNAL_CONTENT_URI, contentValues)
    }
    try {
        uri?.let { resolver.openOutputStream(it) }?.use { outputStream ->
            if (!bitmap.compress(CompressFormat.JPEG, 80, outputStream)) {
                throw IOException("Failed to compress bitmap to gallery")
            }
            outputStream.flush()
        }

        if (SDK_INT >= Build.VERSION_CODES.Q) {
            val updateValues = ContentValues().apply {
                put(MediaStore.Images.Media.IS_PENDING, 0)
            }
            uri?.let { resolver.update(it, updateValues, null, null) }
        }

    } catch (ex: Throwable) {
        logCrashlytics(
            throwable = ex,
            tag = "saveBitmapToGallery",
            message = "saveBitmapToGallery failed on ${Build.MODEL}: ${ex.message}"
        )
        // Cleanup the empty record if failed
        try {
            uri?.let { resolver.delete(it, null, null) }
        } catch (e: Exception) {
            e.printStackTrace()
        }
    }
}
