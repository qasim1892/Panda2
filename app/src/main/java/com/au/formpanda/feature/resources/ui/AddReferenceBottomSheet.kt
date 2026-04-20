/*
 * Copyright (c) 2024 Qasim Abbasi
 */

package com.au.formpanda.feature.resources.ui

import android.content.DialogInterface
import android.content.Intent
import android.net.Uri
import android.os.Build
import android.os.Bundle
import android.view.View
import androidx.activity.result.ActivityResultLauncher
import androidx.activity.result.contract.ActivityResultContracts
import androidx.annotation.RequiresApi
import androidx.core.content.ContextCompat
import androidx.core.net.toUri
import androidx.fragment.app.viewModels
import com.au.formpanda.R
import com.au.formpanda.base.BaseBottomSheetFragment
import com.au.formpanda.common.GalleryHandler
import com.au.formpanda.databinding.BottomsheetAddReferenceBinding
import com.au.formpanda.extensions.hasCameraPermission
import com.au.formpanda.extensions.isClickAllowed
import com.au.formpanda.extensions.limitLines
import com.au.formpanda.extensions.notNull
import com.au.formpanda.extensions.safeUnwrap
import com.au.formpanda.extensions.screenPixels
import com.au.formpanda.extensions.showDialogFragment
import com.au.formpanda.extensions.showToast
import com.au.formpanda.extensions.uriToBase64Image
import com.au.formpanda.feature.camera.ui.CameraFragment
import com.au.formpanda.feature.camera.ui.CameraFragmentArgs
import com.au.formpanda.feature.resources.presentation.ResourceViewModel
import com.au.formpanda.interfaces.AddReferenceClickListener
import com.au.formpanda.interfaces.OnClickListener
import com.au.formpanda.utils.Keys
import com.au.formpanda.utils.Utils
import dagger.hilt.android.AndroidEntryPoint


@AndroidEntryPoint
class AddReferenceBottomSheet :
    BaseBottomSheetFragment<BottomsheetAddReferenceBinding>(R.layout.bottomsheet_add_reference),
    OnClickListener, GalleryHandler.GalleryResultListener {
    private var itemClickListener: AddReferenceClickListener? = null
    private val referenceViewModel: ResourceViewModel by viewModels()
    private lateinit var galleryLauncher: ActivityResultLauncher<Intent>
    private lateinit var galleryHandler: GalleryHandler
    private var isCamera = false
    private var selectedImage: String = ""
    private lateinit var capturedPhotoUri: Uri

    override fun init() {
        isCamera = arguments?.getBoolean(Keys.IS_CAMERA).safeUnwrap()
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        childFragmentManager.setFragmentResultListener(Keys.CAPTURED_PHOTO_URI, this) { _, bundle ->
            val result = bundle.getString(Keys.CAPTURED_PHOTO_URI).safeUnwrap()
            if (result.isEmpty()) {
                hideProgressBar()
                requireContext().showToast(getString(R.string.an_error_occurred_please_try_again))
                return@setFragmentResultListener
            }
            capturedPhotoUri = result.toUri()
            setImageResult(capturedPhotoUri)
        }
    }

    override fun onBind() {
        binding?.apply {
            edtTitle.limitLines(1)
            clickListener = this@AddReferenceBottomSheet
            layoutButtons.clickListener = this@AddReferenceBottomSheet
            lifecycleOwner = this@AddReferenceBottomSheet
            viewModel = referenceViewModel

        }
        setIcon(isCamera)
        setupGalleryHandler()
    }


    private fun setIcon(isCamera: Boolean) {
        val drawableResId = if (isCamera) R.drawable.camera_primary else R.drawable.ic_gallery
        binding?.icon = ContextCompat.getDrawable(requireContext(), drawableResId)
    }

    override fun setupObservers() = Unit

    override fun onStart() {
        super.onStart()
        context?.let { dialog?.screenPixels(0.9F, 1.0F, it) }
    }

    fun setClickListener(listener: AddReferenceClickListener?) {
        if (listener != null) {
            itemClickListener = listener
        }
    }

    private fun openCameraFragment() {
        if (requireContext().hasCameraPermission()) {
            val cameraFragment = CameraFragment()
            val args = CameraFragmentArgs(
                frontCam = false,
                isLicense = false
            ).toBundle()
            childFragmentManager.showDialogFragment(
                dialogFragment = cameraFragment,
                tag = "CameraFragment",
                bundle = args,
                configureDialog = {

                })
        } else {
            requestPermissions()
        }
    }

    @RequiresApi(Build.VERSION_CODES.Q)
    override fun onClick(view: View) {
        if (!isClickAllowed()) return
        when (view.id) {
            R.id.constraint_ref -> {

                when (isCamera) {
                    true -> {
                        openCameraFragment()
                    }

                    false -> {
                        galleryHandler.launchPhotoPicker(
                            galleryLauncher,
                            intentType = Keys.PICK_IMAGE,
                            mimeType = Keys.MIME_TYPE_IMAGE,
                            multiFileEnable = false
                        )
                    }
                }
            }

            R.id.close -> {
                dismiss()
            }

            R.id.btn_cancel -> {
                dismiss()
            }

            R.id.btn_save -> {
                val title = referenceViewModel.titleValue.get()
                val desc = referenceViewModel.descValue.get()
                if (referenceViewModel.validatedRef(
                        titleError = getString(R.string.title_can_t_be_empty),
                        descError = getString(R.string.description_can_t_be_empty)
                    )
                ) {
                    if (selectedImage.isNotEmpty()) {
                        Utils.hideKeyboard(context = requireContext(), view = view)
                        itemClickListener?.onAddReferenceClicked(
                            title = title.safeUnwrap(),
                            description = desc.safeUnwrap(),
                            photo = selectedImage
                        )
                        dismiss()
                    } else {
                        requireContext().showToast(getString(R.string.please_add_image))
                    }
                }

            }

        }
    }

    private fun setupGalleryHandler() {
        galleryHandler = GalleryHandler(this)
        galleryLauncher =
            registerForActivityResult(ActivityResultContracts.StartActivityForResult()) { result ->
                galleryHandler.handleGalleryResult(result)
            }
    }

    override fun onGalleryResult(uri: List<Uri>?) {
        uri?.forEach { resultUri ->
            setImageResult(resultUri)
        }
    }

    private fun setImageResult(resultUri: Uri) {
        resultUri.notNull { uri ->
            selectedImage =
                uri.uriToBase64Image(context = requireContext(), maxResolution = 1000).safeUnwrap()
            binding?.selectedImage = selectedImage
            binding?.constraintRef?.background = null
        }
    }

    override fun onDismiss(dialog: DialogInterface) {
        super.onDismiss(dialog)
        resetInstance()
    }

    companion object {
        @Volatile
        private var instance: AddReferenceBottomSheet? = null

        fun getInstance(): AddReferenceBottomSheet {
            return instance ?: synchronized(this) {
                instance ?: AddReferenceBottomSheet().also { instance = it }
            }
        }

        fun resetInstance() {
            instance = null
        }
    }
}