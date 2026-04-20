/*
 * Copyright (c) 2023 Qasim Abbasi
 */

package com.au.formpanda.feature.profileselfie.ui

import android.net.Uri
import android.os.Build
import android.os.Bundle
import android.view.View
import androidx.annotation.RequiresApi
import androidx.core.net.toUri
import androidx.core.os.bundleOf
import androidx.fragment.app.setFragmentResult
import androidx.fragment.app.setFragmentResultListener
import androidx.fragment.app.viewModels
import androidx.lifecycle.lifecycleScope
import androidx.lifecycle.viewModelScope
import com.au.formpanda.R
import com.au.formpanda.base.BaseBottomSheetFragment
import com.au.formpanda.common.FetchState
import com.au.formpanda.databinding.FragmentProfileSelfieBinding
import com.au.formpanda.extensions.cast
import com.au.formpanda.extensions.gone
import com.au.formpanda.extensions.hasCameraPermission
import com.au.formpanda.extensions.isClickAllowed
import com.au.formpanda.extensions.navigate
import com.au.formpanda.extensions.observe
import com.au.formpanda.extensions.safeUnwrap
import com.au.formpanda.extensions.screenPixels
import com.au.formpanda.extensions.showBottomMessage
import com.au.formpanda.extensions.showToast
import com.au.formpanda.extensions.toStringValue
import com.au.formpanda.extensions.uriToBase64Image
import com.au.formpanda.extensions.visible
import com.au.formpanda.feature.profile.data.model.DocumentBase64
import com.au.formpanda.feature.profile.data.model.UploadDocumentRequest
import com.au.formpanda.feature.profile.presentation.model.UploadDocumentResponse
import com.au.formpanda.feature.profileselfie.presentation.SelfieViewModel
import com.au.formpanda.interfaces.OnClickListener
import com.au.formpanda.network.response.SuccessResponse
import com.au.formpanda.utils.Keys
import com.au.formpanda.utils.Keys.ITEM_UPDATE
import com.au.formpanda.utils.Keys.PROFILE_ITEM
import com.au.formpanda.utils.enums.UploadDocumentKeys
import dagger.hilt.android.AndroidEntryPoint
import kotlinx.coroutines.launch

@AndroidEntryPoint
class ProfileSelfieFragment :
    BaseBottomSheetFragment<FragmentProfileSelfieBinding>(R.layout.fragment_profile_selfie),
    OnClickListener {

    private val selfieViewModel: SelfieViewModel by viewModels()
    private val uploadDocList: ArrayList<DocumentBase64> = arrayListOf()
    private var selfieImage = ""
    private var capturedPhotoUri: Uri? = null
    private var userId: Int = 0

    override fun init() {
        selfieImage = selfieViewModel.getSelfieImage()
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setFragmentResultListener(Keys.CAPTURED_PHOTO_URI) { _, bundle ->
            val result = bundle.getString(Keys.CAPTURED_PHOTO_URI).safeUnwrap()
            if (result.isEmpty()) {
                hideProgressBar()
                requireContext().showToast(getString(R.string.an_error_occurred_please_try_again))
                return@setFragmentResultListener
            }
            capturedPhotoUri = result.toUri()
            binding?.selfieCameraConstraint?.gone()
            binding?.imgProfile?.setImageURI(capturedPhotoUri)
            setupCameraHandler()

        }
    }

    override fun onBind() {
        lifecycleScope.launch(selfieViewModel.coroutineContextProvider.io) {
            userId = selfieViewModel.getUserId()
        }
    }

    override fun setupObservers() {
        observe(selfieViewModel.uploadResponseState, ::uploadDocumentResponse)
    }

    private fun uploadDocumentResponse(fetchState: FetchState) {
        when (fetchState) {
            is FetchState.Loading -> Unit
            is FetchState.Success<*> -> {
                hideProgressBar()
                fetchState.data?.cast<SuccessResponse<UploadDocumentResponse>> { response ->
                    if (response.isSucceeded) {
                        hideProgressBar()
                        capturedPhotoUri.let {
                            it?.toStringValue()
                                ?.let { it1 -> selfieViewModel.setSelfieImage(selfieImage = it1) }
                        }
                        alertDialog(
                            title = getString(R.string.success), getString(
                                R.string.selfie_upload_success
                            ), icon = R.drawable.ic_success_dialog
                        ) {
                            if (isAdded) {
                                hideProgressBar()
                                setFragmentResult(
                                    PROFILE_ITEM, bundleOf(ITEM_UPDATE to true)
                                )
                            }
                            dismiss()
                        }
                    } else {
                        alertDialog(
                            title = getString(R.string.error),
                            response.message.safeUnwrap(),
                            icon = R.drawable.ic_alert
                        ) {
                            hideProgressBar()
                        }
                    }
                }
            }

            is FetchState.Failure -> {
                hideProgressBar()
                alertDialog(
                    title = getString(R.string.error),
                    fetchState.error.message.safeUnwrap(),
                    icon = R.drawable.ic_alert
                ) {
                    hideProgressBar()
                }

            }
        }
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        initView()
    }

    private fun setupCameraHandler() {
        capturedPhotoUri.let { uri ->
            val selfieImage =
                uri?.uriToBase64Image(context = requireContext(), maxResolution = 1000)
            binding?.profileImage = selfieImage
            uploadDocList.clear()
            uploadDocList.add(
                DocumentBase64(
                    documentTypeID = UploadDocumentKeys.INSTALLER_SELFIE.intValue,
                    imageBase64 = selfieImage
                )
            )
            sendServerRequest()
            setInitStateVisibility(isVisible = false)
            setProfileVisibility(isVisible = true)
            setRetakeButtonVisibility(isVisible = true)
        }
    }

    override fun onStart() {
        super.onStart()
        context?.let { dialog?.screenPixels(screenHeightFloat = 1F, screenWidthFloat = 1.0F, it) }
    }

    private fun initView() {
        binding?.apply {
            clickListener = this@ProfileSelfieFragment
            guidelines = getString(R.string.selfie_guidelines)
            if (selfieImage.isNotEmpty() && (selfieViewModel.isProfileVerified() || selfieViewModel.isProfilePending())) {
                profileImage = selfieImage
                setInitStateVisibility(isVisible = false)
                isImageClickEnable(isEnabled = false)
                setRetakeButtonVisibility(isVisible = false)
                setProfileVisibility(isVisible = true)
            } else if (selfieImage.isEmpty() && (selfieViewModel.isProfileVerified() || selfieViewModel.isProfilePending())) {
                setInitStateVisibility(isVisible = true)
                isImageClickEnable(isEnabled = false)
                setProfileVisibility(isVisible = false)
                setRetakeButtonVisibility(isVisible = false)
            } else if (selfieImage.isEmpty() && (!selfieViewModel.isProfileVerified() || !selfieViewModel.isProfilePending())) {
                setInitStateVisibility(isVisible = true)
                isImageClickEnable(isEnabled = true)
                setProfileVisibility(isVisible = false)
                setRetakeButtonVisibility(isVisible = false)
            } else {
                profileImage = selfieImage
                setInitStateVisibility(isVisible = false)
                isImageClickEnable(isEnabled = true)
                setRetakeButtonVisibility(isVisible = true)
                setProfileVisibility(isVisible = true)
            }
        }
    }

    private fun isImageClickEnable(isEnabled: Boolean) {
        binding?.apply {
            selfieCameraConstraint.isEnabled = isEnabled
            selfieCameraConstraint.isClickable = isEnabled
        }
    }

    private fun setInitStateVisibility(isVisible: Boolean) {
        binding?.apply {
            if (isVisible) {
                selfieCameraConstraint.visible()
                tvGuidelines.visible()
                tvGuidelinesTxt.visible()
            } else {
                selfieCameraConstraint.gone()
                tvGuidelines.gone()
                tvGuidelinesTxt.gone()
            }
        }
    }

    private fun setRetakeButtonVisibility(isVisible: Boolean) {
        if (isVisible) {
            binding?.imgRetake?.visible()
        } else {
            binding?.imgRetake?.gone()
        }
    }

    private fun setProfileVisibility(isVisible: Boolean) {
        if (isVisible) {
            binding?.imgProfile?.visible()
        } else {
            binding?.imgProfile?.gone()
        }
    }

    @RequiresApi(Build.VERSION_CODES.Q)
    override fun onClick(view: View) {
        if (!isClickAllowed()) return
        when (view.id) {
            R.id.selfieCameraConstraint -> handlePermissionRequest()
            R.id.close -> {
                dismiss()
            }

            R.id.btn_cancel -> {
                dismiss()
            }

            R.id.btn_save -> {

            }

            R.id.img_retake -> handlePermissionRequest()
        }
    }

    private fun sendServerRequest() {
        binding?.apply {
            if (uploadDocList.isNotEmpty()) {
                showProgressBar()
                selfieViewModel.uploadDocument(
                    viewModelScope = selfieViewModel.viewModelScope,
                    apiCallJobs = selfieViewModel.apiCallJobs,
                    uploadDocumentRequest = UploadDocumentRequest(
                        documentBase64List = uploadDocList.safeUnwrap(),
                        userId = userId,
                        issueDate = null,
                        expiryDate = null,
                        documentTypeID = UploadDocumentKeys.INSTALLER_SELFIE.intValue,
                        performedById = userId
                    ),
                )
            } else if (binding?.profileImage.isNullOrBlank()) {
                binding?.tvGuidelines?.showBottomMessage(message = getString(R.string.please_add_image))
            } else {
                dismiss()
            }

        }
    }

    @RequiresApi(Build.VERSION_CODES.Q)
    private fun handlePermissionRequest() {
        if (requireContext().hasCameraPermission()) {
            navigate(
                ProfileSelfieFragmentDirections.actionProfileSelfieFragmentToCameraFragment(
                    frontCam = true, isLicense = false
                )
            )
        } else {
            requestPermissions()
        }
    }

}