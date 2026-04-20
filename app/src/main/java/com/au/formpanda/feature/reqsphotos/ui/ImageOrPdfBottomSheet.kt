package com.au.formpanda.feature.reqsphotos.ui

import android.content.DialogInterface
import android.view.View
import com.au.formpanda.R
import com.au.formpanda.base.BaseBottomSheetFragment
import com.au.formpanda.databinding.FragmentImageOrPdfBottomSheetBinding
import com.au.formpanda.interfaces.ImageOrPdfInterface
import com.au.formpanda.interfaces.OnClickListener


class ImageOrPdfBottomSheet :
    BaseBottomSheetFragment<FragmentImageOrPdfBottomSheetBinding>(R.layout.fragment_image_or_pdf_bottom_sheet),
    OnClickListener, ImageOrPdfInterface {
    private var imageOrPdfInterface: ImageOrPdfInterface? = null

    override fun init() = Unit

    override fun onBind() {
        binding?.apply {
            clickListener = this@ImageOrPdfBottomSheet
        }
    }

    override fun setupObservers() = Unit

    fun setClickListener(listener: ImageOrPdfInterface?) {
        imageOrPdfInterface = listener
    }

    override fun onClick(view: View) {
        when (view.id) {
            R.id.btn_upload_photo -> selectedOption(isImage = true)
            R.id.btn_upload_pdf -> selectedOption(isImage = false)
            R.id.btn_cancel -> dismiss()
        }
    }

    override fun selectedOption(isImage: Boolean) {
        imageOrPdfInterface?.selectedOption(
            isImage = isImage
        )
        dismiss()
    }

    override fun onDismiss(dialog: DialogInterface) {
        super.onDismiss(dialog)
        resetInstance()
    }

    companion object {
        @Volatile
        private var instance: ImageOrPdfBottomSheet? = null

        fun getInstance(): ImageOrPdfBottomSheet {
            return instance ?: synchronized(this) {
                instance ?: ImageOrPdfBottomSheet().also { instance = it }
            }
        }

        fun resetInstance() {
            instance = null
        }
    }
}