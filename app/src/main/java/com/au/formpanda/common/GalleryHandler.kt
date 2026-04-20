/*
 * Copyright (c) 2023 Qasim Abbasi
 */

package com.au.formpanda.common

import android.app.Activity
import android.content.ClipData
import android.content.Intent
import android.net.Uri
import androidx.activity.result.ActivityResult
import androidx.activity.result.ActivityResultLauncher
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts

class GalleryHandler(
    private val listener: GalleryResultListener

) {

    fun launchPhotoPicker(
        galleryLauncher: ActivityResultLauncher<Intent>,
        intentType: String,
        mimeType: Array<String>,
        multiFileEnable: Boolean = true
    ) {
        val intent = Intent(Intent.ACTION_OPEN_DOCUMENT)
        intent.addCategory(Intent.CATEGORY_OPENABLE)
        intent.type = intentType
        intent.putExtra(Intent.EXTRA_MIME_TYPES, mimeType)
        intent.putExtra(Intent.EXTRA_ALLOW_MULTIPLE, multiFileEnable)
        galleryLauncher.launch(intent)
    }

    fun launchPickVisualMedia(
        galleryLauncher: ActivityResultLauncher<PickVisualMediaRequest>,
    ) {
        galleryLauncher.launch(PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly))
    }

    fun handleGalleryResult(result: ActivityResult) {
        if (result.resultCode == Activity.RESULT_OK) {
            val data: Intent? = result.data
            if (data != null) {
                val mArrayUri = ArrayList<Uri>()
                mArrayUri.clear()
                val clipData = data.clipData
                if (clipData != null) {
                    val itemCount = clipData.itemCount

                    for (i in 0 until itemCount) {
                        val item: ClipData.Item = clipData.getItemAt(i)
                        val uri: Uri = item.uri
                        mArrayUri.add(uri)
                    }
                } else {
                    val uri: Uri? = data.data
                    if (uri != null) {
                        mArrayUri.add(uri)
                    }
                }
                listener.onGalleryResult(mArrayUri)
            }
        }
    }


    fun interface GalleryResultListener {
        fun onGalleryResult(uri: List<Uri>?)
    }
}
