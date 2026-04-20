package com.au.formpanda.feature.license.ui

import android.content.DialogInterface
import android.view.View
import com.au.formpanda.R
import com.au.formpanda.base.BaseBottomSheetFragment
import com.au.formpanda.databinding.FragmentCameraOrGalleryBottomSheetBinding
import com.au.formpanda.interfaces.CameraOrGalleryInterface
import com.au.formpanda.interfaces.OnClickListener

class CameraOrGalleryBottomSheet :
    BaseBottomSheetFragment<FragmentCameraOrGalleryBottomSheetBinding>(R.layout.fragment_camera_or_gallery_bottom_sheet),
    OnClickListener, CameraOrGalleryInterface {
    private var cameraOrGalleryInterface: CameraOrGalleryInterface? = null

    override fun init() = Unit

    override fun onBind() {
        binding?.apply {
            clickListener = this@CameraOrGalleryBottomSheet
        }
    }

    override fun setupObservers() = Unit

    fun setClickListener(listener: CameraOrGalleryInterface?) {
        cameraOrGalleryInterface = listener
    }

    override fun onClick(view: View) {
        when (view.id) {
            R.id.btn_take_photo -> selectedOption(isCamera = true)
            R.id.btn_gallery -> selectedOption(isCamera = false)
            R.id.btn_cancel -> dismiss()
        }
    }

    override fun selectedOption(isCamera: Boolean) {
        cameraOrGalleryInterface?.selectedOption(
            isCamera = isCamera
        )
        dismiss()
    }

    override fun onDismiss(dialog: DialogInterface) {
        super.onDismiss(dialog)
        resetInstance()
    }
    companion object {
        @Volatile
        private var instance: CameraOrGalleryBottomSheet? = null

        fun getInstance(): CameraOrGalleryBottomSheet {
            return instance ?: synchronized(this) {
                instance ?: CameraOrGalleryBottomSheet().also { instance = it }
            }
        }

        fun resetInstance() {
            instance = null
        }
    }
}