/*
 * Copyright (c) 2023 Qasim Abbasi
 */

package com.au.formpanda.feature.license.ui

import android.content.Intent
import android.net.Uri
import android.os.Bundle
import android.view.View
import androidx.activity.result.ActivityResultLauncher
import androidx.activity.result.contract.ActivityResultContracts
import androidx.core.net.toUri
import androidx.core.os.bundleOf
import androidx.fragment.app.setFragmentResult
import androidx.fragment.app.setFragmentResultListener
import androidx.fragment.app.viewModels
import androidx.lifecycle.lifecycleScope
import androidx.lifecycle.viewModelScope
import androidx.navigation.fragment.navArgs
import com.au.formpanda.R
import com.au.formpanda.base.BaseBottomSheetFragment
import com.au.formpanda.common.FetchState
import com.au.formpanda.common.GalleryHandler
import com.au.formpanda.custemviews.CustomTextView
import com.au.formpanda.databinding.FragmentLicenseBinding
import com.au.formpanda.extensions.cast
import com.au.formpanda.extensions.convertDateFormat
import com.au.formpanda.extensions.formatDate
import com.au.formpanda.extensions.getFormattedString
import com.au.formpanda.extensions.gone
import com.au.formpanda.extensions.hasCameraPermission
import com.au.formpanda.extensions.invisible
import com.au.formpanda.extensions.isClickAllowed
import com.au.formpanda.extensions.navigate
import com.au.formpanda.extensions.observe
import com.au.formpanda.extensions.safeUnwrap
import com.au.formpanda.extensions.screenPixels
import com.au.formpanda.extensions.setSafeText
import com.au.formpanda.extensions.setTextOrImageHint
import com.au.formpanda.extensions.setVisible
import com.au.formpanda.extensions.showBottomMessage
import com.au.formpanda.extensions.showBottomSheetFragment
import com.au.formpanda.extensions.showDatePicker
import com.au.formpanda.extensions.showToast
import com.au.formpanda.extensions.toDate
import com.au.formpanda.extensions.uriToBase64Image
import com.au.formpanda.extensions.visible
import com.au.formpanda.feature.license.presentation.LicenseViewModel
import com.au.formpanda.feature.license.presentation.model.LicenseImageFunctions
import com.au.formpanda.feature.profile.data.model.DocumentBase64
import com.au.formpanda.feature.profile.data.model.UploadDocumentRequest
import com.au.formpanda.feature.profile.presentation.model.UploadDocumentResponse
import com.au.formpanda.interfaces.CameraOrGalleryInterface
import com.au.formpanda.interfaces.OnClickListener
import com.au.formpanda.network.response.SuccessResponse
import com.au.formpanda.utils.Keys
import com.au.formpanda.utils.Keys.ITEM_UPDATE
import com.au.formpanda.utils.Keys.PROFILE_ITEM
import com.au.formpanda.utils.Utils
import com.au.formpanda.utils.enums.ProfileKeys
import com.au.formpanda.utils.enums.UploadDocumentKeys
import dagger.hilt.android.AndroidEntryPoint
import kotlinx.coroutines.launch

@AndroidEntryPoint
class LicenseFragment : BaseBottomSheetFragment<FragmentLicenseBinding>(R.layout.fragment_license),
    GalleryHandler.GalleryResultListener, OnClickListener, CameraOrGalleryInterface {

    private val licenseViewModel: LicenseViewModel by viewModels()
    private var isFrontCam = false
    private var isBackCam = false
    private var isFrontGallery = false
    private var isBackGallery = false
    private var frontImageFile: String? = null
    private var backImageFile: String? = null
    private var licenseFrontImage: String? = null
    private val uploadDocList: ArrayList<DocumentBase64> = arrayListOf()
    private var licenseBackImage: String? = null
    private var frontDocumentBase64: DocumentBase64? = null
    private var backDocumentBase64: DocumentBase64? = null
    private var licenseId = 0
    private var documentTypeIdFront = 0
    private var documentTypeIdBack = 0
    private var documentTypeId = 0
    private val args: LicenseFragmentArgs by navArgs()
    private var issueDate: String = ""
    private var expiryDate: String = ""
    private var userId: Int = 0
    private lateinit var galleryHandler: GalleryHandler
    private lateinit var galleryLauncher: ActivityResultLauncher<Intent>

    override fun init() {
        getArgument()
        getLicense()
        setupGalleryHandler()
    }

    private fun getArgument() {
        licenseId = args.licenseId.safeUnwrap()
    }

    override fun onBind() {
        initView()
        setTitles(licenseId)
        lifecycleScope.launch(licenseViewModel.coroutineContextProvider.io) {
            userId = licenseViewModel.getUserId()
        }
        setFragmentResultListener(Keys.CAPTURED_PHOTO_URI) { _, bundle ->
            val result = bundle.getString(Keys.CAPTURED_PHOTO_URI).safeUnwrap()
            if (result.isEmpty()) {
                hideProgressBar()
                requireContext().showToast(getString(R.string.an_error_occurred_please_try_again))
                return@setFragmentResultListener
            }
            val capturedPhotoUri = result.toUri()
            handleImageProcessing(imageUri = capturedPhotoUri)
        }
    }

    private fun setTitles(licenseId: Int) {
        binding?.apply {
            when (licenseId) {
                ProfileKeys.PROFILE_TO_DRIVING_LICENSE.intValue -> {
                    tvTitle.setSafeText(
                        requireContext().getFormattedString(
                            text = R.string.take_license_photo, formattedTxt = R.string.driving
                        )
                    )
                    hideIssueDateSection()
                }

                ProfileKeys.PROFILE_TO_ASO.intValue -> {
                    tvTitle.setSafeText(
                        requireContext().getFormattedString(
                            text = R.string.take_license_photo, formattedTxt = R.string.aso
                        )
                    )
                }

                ProfileKeys.PROFILE_TO_ELECTRICAL.intValue -> {
                    tvTitle.setSafeText(
                        requireContext().getFormattedString(
                            text = R.string.take_license_photo, formattedTxt = R.string.electrical
                        )
                    )
                    hideIssueDateSection()
                    hideBackLicense()
                }
            }
        }
    }

    private fun initView() {
        binding?.apply {
            guidelines = getString(R.string.license_guidelines)
            tvIssue.setTextOrImageHint(
                context = requireContext(),
                text = issueDate,
                drawableRes = R.drawable.ic_input_number
            )
            tvExpiry.setTextOrImageHint(
                context = requireContext(),
                text = expiryDate,
                drawableRes = R.drawable.ic_input_number
            )

            val listener = this@LicenseFragment
            clickListener = listener
            layoutButtons.clickListener = listener

            setFrontImage(image = licenseFrontImage)
            setBackImage(image = licenseBackImage)
            fun handleLicenseImage(
                image: String,
                isProfilePending: Boolean,
                isProfileVerified: Boolean,
                setImageSection: (Boolean, Boolean, Boolean, Boolean) -> Unit,
                setButtonsVisibility: (Boolean) -> Unit
            ) {
                when {
                    image.isNotEmpty() && (!isProfilePending && !isProfileVerified) -> {
                        setImageSection(
                            false, true, true, true
                        )
                        setButtonsVisibility(true)
                    }

                    image.isNotEmpty() && (isProfilePending || isProfileVerified) -> {
                        setImageSection(
                            false, false, true, false
                        )
                        setButtonsVisibility(false)
                        setLicenseDateDisable()
                    }

                    image.isEmpty() && (isProfilePending || isProfileVerified) -> {
                        setImageSection(
                            true, false, false, false
                        )//isInitVisible, isRetakeVisible, isImageVisible
                        setButtonsVisibility(false)
                        setLicenseDateDisable()
                    }

                    else -> {
                        setImageSection(
                            true, false, false, true
                        )
                        setButtonsVisibility(isVisible = true)
                    }
                }
            }

            handleLicenseImage(
                image = licenseFrontImage.safeUnwrap(),
                isProfilePending = licenseViewModel.isProfilePending(),
                isProfileVerified = licenseViewModel.isProfileVerified(),
                setImageSection = { isInitVisible, isRetakeVisible, isImageVisible, isImageClick ->
                    setFrontImageSection(
                        isInitVisible = isInitVisible,
                        isRetakeVisible = isRetakeVisible,
                        isImageVisible = isImageVisible,
                        isImageClickEnable = isImageClick
                    )
                },
                setButtonsVisibility = { isVisible ->
                    setButtonsVisibility(isVisible = isVisible)
                })

            handleLicenseImage(
                image = licenseBackImage.safeUnwrap(),
                isProfilePending = licenseViewModel.isProfilePending(),
                isProfileVerified = licenseViewModel.isProfileVerified(),
                setImageSection = { isInitVisible, isRetakeVisible, isImageVisible, isImageClick ->
                    setBackImageSection(
                        isInitVisible = isInitVisible,
                        isRetakeVisible = isRetakeVisible,
                        isImageVisible = isImageVisible,
                        isImageClickEnable = isImageClick
                    )
                },
                setButtonsVisibility = { isVisible ->
                    setButtonsVisibility(isVisible)
                })
        }
    }

    private fun setFrontImage(image: String?) {
        if (!image.isNullOrEmpty()) {
            binding?.frontImage = image
        }
    }

    private fun setBackImage(image: String?) {
        if (!image.isNullOrEmpty()) {
            binding?.backImage = image
        }
    }

    private fun setFrontImageSection(
        isInitVisible: Boolean,
        isRetakeVisible: Boolean,
        isImageVisible: Boolean,
        isImageClickEnable: Boolean
    ) {
        isImageClickEnable(isImageClickEnable = isImageClickEnable)
        setFrontInitStateVisibility(isVisible = isInitVisible)
        setFrontRetakeButtonVisibility(isVisible = isRetakeVisible)
        setFrontImageVisibility(isVisible = isImageVisible)
    }

    private fun setBackImageSection(
        isInitVisible: Boolean,
        isRetakeVisible: Boolean,
        isImageVisible: Boolean,
        isImageClickEnable: Boolean
    ) {
        isImageClickEnable(isImageClickEnable = isImageClickEnable)
        setBackInitStateVisibility(isVisible = isInitVisible)
        setBackRetakeButtonVisibility(isVisible = isRetakeVisible)
        setBackImageVisibility(isVisible = isImageVisible)
    }

    private fun isImageClickEnable(isImageClickEnable: Boolean) {
        binding?.apply {
            licenseFrontFrame.isClickable = isImageClickEnable
            licenseFrontFrame.isEnabled = isImageClickEnable
            licenseBackFrame.isClickable = isImageClickEnable
            licenseBackFrame.isEnabled = isImageClickEnable
        }
    }

    override fun setupObservers() {
        observe(licenseViewModel.uploadResponseState, ::licenseResponse)
    }

    private fun licenseResponse(fetchState: FetchState) {
        when (fetchState) {
            is FetchState.Loading -> Unit
            is FetchState.Success<*> -> {
                hideProgressBar()
                fetchState.data?.cast<SuccessResponse<UploadDocumentResponse>> { response ->
                    if (response.isSucceeded) {
                        alertDialog(
                            title = getString(R.string.success), getString(
                                R.string.your_license_added_successfully
                            ), icon = R.drawable.ic_success_dialog
                        ) {
                            if (isAdded) {
                                setFragmentResult(
                                    PROFILE_ITEM, bundleOf(ITEM_UPDATE to true)
                                )
                            }
                            dismiss()
                        }
                        setLicense()

                    } else {
                        alertDialog(
                            title = getString(R.string.error),
                            response.message.safeUnwrap(),
                            icon = R.drawable.ic_alert
                        ) {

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

                }

            }
        }
    }

    private fun setLicense() {
        licenseImageFunctionsMap[licenseId]?.let { functions ->
            functions.setFrontImage(frontImageFile.safeUnwrap())
            functions.setBackImage(backImageFile.safeUnwrap())
            functions.setIssueDate(issueDate)
            functions.setExpiryDate(expiryDate)
        }
    }

    private fun getLicense() {
        licenseImageFunctionsMap[licenseId]?.let { functions ->
            licenseFrontImage = functions.getFrontImage().safeUnwrap()
            licenseBackImage = functions.getBackImage().safeUnwrap()
            documentTypeId = functions.documentTypeId
            documentTypeIdFront = functions.documentTypeIdFront
            documentTypeIdBack = functions.documentTypeIdBack
            issueDate = functions.getIssueDate().safeUnwrap()
            expiryDate = functions.getExpiryDate().safeUnwrap()

        }
    }

    private val licenseImageFunctionsMap = mapOf(
        ProfileKeys.PROFILE_TO_DRIVING_LICENSE.intValue to LicenseImageFunctions(
            setFrontImage = { image ->
            if (image.isNotEmpty()) {
                licenseViewModel.setFrontDrivingLicenseImage(image)
            }
        },
            setBackImage = { image ->
                if (image.isNotEmpty()) {
                    licenseViewModel.setBackDrivingLicenseImage(image)
                }
            },
            getFrontImage = { licenseViewModel.getFrontDrivingLicenseImage() },
            getBackImage = { licenseViewModel.getBackDrivingLicenseImage() },
            documentTypeId = UploadDocumentKeys.DRIVING_LICENSE.intValue,
            documentTypeIdFront = UploadDocumentKeys.DRIVING_LICENSE_FRONT.intValue,
            documentTypeIdBack = UploadDocumentKeys.DRIVING_LICENSE_BACK.intValue,
            setIssueDate = { issueDate ->
                if (issueDate.isNotEmpty()) {
                    licenseViewModel.setDrivingLicenseIssueDate(date = issueDate)
                }
            },
            setExpiryDate = { expiryDate ->
                if (expiryDate.isNotEmpty()) {
                    licenseViewModel.setDrivingLicenseExpiryDate(date = expiryDate)
                }
            },
            getIssueDate = { licenseViewModel.getDrivingLicenseIssueDate() },
            getExpiryDate = { licenseViewModel.getDrivingLicenseExpiryDate() }),
        ProfileKeys.PROFILE_TO_ASO.intValue to LicenseImageFunctions(
            setFrontImage = { image ->
                if (image.isNotEmpty()) {
                    licenseViewModel.setFrontAsoImage(image)
                }
            },
            setBackImage = { image ->
                if (image.isNotEmpty()) {
                    licenseViewModel.setBackAsoImage(image)
                }
            },
            getFrontImage = { licenseViewModel.getFrontAsoLicenseImage() },
            getBackImage = { licenseViewModel.getBackAsoLicenseImage() },
            documentTypeId = UploadDocumentKeys.ASO_LICENSE.intValue,
            documentTypeIdFront = UploadDocumentKeys.ASO_LICENSE_FRONT.intValue,
            documentTypeIdBack = UploadDocumentKeys.ASO_LICENSE_BACK.intValue,
            setIssueDate = { issueDate ->
                if (issueDate.isNotEmpty()) {
                    licenseViewModel.setAsoLicenseIssueDate(date = issueDate)
                }
            },
            setExpiryDate = { expiryDate ->
                if (expiryDate.isNotEmpty()) {
                    licenseViewModel.setAsoLicenseExpiryDate(date = expiryDate)
                }
            },
            getIssueDate = { licenseViewModel.getAsoLicenseIssueDate() },
            getExpiryDate = { licenseViewModel.getAsoLicenseExpiryDate() },
        ),
        ProfileKeys.PROFILE_TO_ELECTRICAL.intValue to LicenseImageFunctions(
            setFrontImage = { image ->
                if (image.isNotEmpty()) {
                    licenseViewModel.setFrontElectricalImage(image)
                }
            },
            setBackImage = {},
            getFrontImage = { licenseViewModel.getFrontElectricalLicenseImage() },
            getBackImage = { "" },
            documentTypeId = UploadDocumentKeys.ELECTRICAL_LICENSE.intValue,
            documentTypeIdFront = UploadDocumentKeys.ELECTRICAL_LICENSE_FRONT.intValue,
            documentTypeIdBack = UploadDocumentKeys.ELECTRICAL_LICENSE_BACK.intValue,
            setIssueDate = { issueDate ->
                if (issueDate.isNotEmpty()) {
                    licenseViewModel.setElectricalLicenseIssueDate(date = issueDate)
                }
            },
            setExpiryDate = { expiryDate ->
                if (expiryDate.isNotEmpty()) {
                    licenseViewModel.setElectricalLicenseExpiryDate(date = expiryDate)
                }
            },
            getIssueDate = { licenseViewModel.getElectricalLicenseIssueDate() },
            getExpiryDate = { licenseViewModel.getElectricalLicenseExpiryDate() },
        )
    )

    private fun handleImageProcessing(imageUri: Uri) {
        imageUri.let { resultUri ->
            if (isFrontCam || isFrontGallery) {
                frontImageFile =
                    resultUri.uriToBase64Image(context = requireContext(), maxResolution = 1000)
                frontDocumentBase64 = DocumentBase64(
                    documentTypeID = documentTypeIdFront, imageBase64 = frontImageFile
                )
                setFrontImage(image = frontImageFile)
                setFrontInitStateVisibility(isVisible = false)
                setFrontImageVisibility(isVisible = true)
                setFrontRetakeButtonVisibility(isVisible = true)
                setButtonsVisibility(isVisible = true)
                isFrontCam = false
            } else if (isBackCam || isBackGallery) {
                backImageFile =
                    resultUri.uriToBase64Image(context = requireContext(), maxResolution = 1000)
                setBackImage(image = backImageFile)
                backDocumentBase64 = DocumentBase64(
                    documentTypeID = documentTypeIdBack, imageBase64 = backImageFile
                )

                setBackInitStateVisibility(isVisible = false)
                setBackImageVisibility(isVisible = true)
                setBackRetakeButtonVisibility(isVisible = true)
                setButtonsVisibility(isVisible = true)
                isBackCam = false
            }


        }
    }

    override fun onStart() {
        super.onStart()
        context?.let { dialog?.screenPixels(1.0F, 1.0F, it) }
    }

    private fun setButtonsVisibility(isVisible: Boolean) {
        binding?.apply {
            layoutButtons.btnSave.setVisible(isVisible = isVisible)
            layoutButtons.btnCancel.setVisible(isVisible = isVisible)
        }
    }

    private fun setFrontInitStateVisibility(isVisible: Boolean) {
        binding?.apply {
            licenseFrontFrame.setVisible(isVisible = isVisible)
            tvGuidelines.setVisible(isVisible = isVisible)
            tvGuidelinesTxt.setVisible(isVisible = isVisible)
        }
    }

    private fun setBackInitStateVisibility(isVisible: Boolean) {
        binding?.apply {
            licenseBackFrame.setVisible(isVisible = isVisible)
        }
    }

    private fun setFrontRetakeButtonVisibility(isVisible: Boolean) {
        binding?.imgFrontRetake?.setVisible(isVisible = isVisible)
    }

    private fun setBackRetakeButtonVisibility(isVisible: Boolean) {
        binding?.imgBackRetake?.setVisible(isVisible = isVisible)
    }

    private fun setBackImageVisibility(isVisible: Boolean) {
        binding?.imgBack?.setVisible(isVisible = isVisible)
    }

    private fun setFrontImageVisibility(isVisible: Boolean) {
        binding?.imgFront?.setVisible(isVisible = isVisible)

    }

    private fun setLicenseDateDisable() {
        binding?.apply {
            tvExpiry.isClickable = false
            tvExpiry.isEnabled = false
            tvIssue.isClickable = false
            tvIssue.isEnabled = false
        }
    }

    private fun hideIssueDateSection() {
        binding?.apply {
            layoutIssueSection.gone()

        }
    }

    override fun onClick(view: View) {
        if (!isClickAllowed()) return
        when (view.id) {
            R.id.license_front_frame -> handlePermissionRequest(flagFront = true)
            R.id.license_back_frame -> handlePermissionRequest(flagFront = false)
            R.id.img__front_retake -> handlePermissionRequest(flagFront = true)
            R.id.img__back_retake -> handlePermissionRequest(flagFront = false)
            R.id.close -> dismiss()
            R.id.tv_issue -> {
                showDatePickerDialog(
                    textView = binding?.tvIssue!!,
                    textViewId = 1,
                    date = issueDate,
                    isExpiryDate = false
                )
            }

            R.id.tv_expiry -> {
                showDatePickerDialog(
                    textView = binding?.tvExpiry!!,
                    textViewId = 2,
                    date = expiryDate,
                    isExpiryDate = true,
                )
            }

            R.id.btn_cancel -> dismiss()
            R.id.btn_save -> {
                sendServerRequest()
            }
        }
    }

    private fun showDatePickerDialog(
        textView: CustomTextView, textViewId: Int, date: String, isExpiryDate: Boolean
    ) {
        showDatePicker(selectedDate = date, isExpiryDate = isExpiryDate) { selectedDate ->
            val formattedDate = selectedDate.formatDate(Utils.DISPLAY_DATE_FORMAT)
            when (textViewId) {
                1 -> {
                    if (expiryDate.isNotEmpty() && (selectedDate.after(expiryDate.toDate(Utils.DISPLAY_DATE_FORMAT)) || selectedDate == expiryDate.toDate(
                            Utils.DISPLAY_DATE_FORMAT
                        ))
                    ) {
                        binding?.tvIssueError?.setSafeText(getString(R.string.issue_date_must_be_earlier_than_the_expiry_date))
                        binding?.tvIssueError?.visible()
                        textView.setSafeText(formattedDate)
                        isEnableSaveButton(isEnable = false)
                    } else {
                        textView.setSafeText(formattedDate)
                        issueDate = formattedDate
                        binding?.tvIssueError?.gone()
                        isEnableSaveButton(isEnable = true)
                    }
                }

                2 -> {
                    if (issueDate.isNotEmpty() && (selectedDate.before(issueDate.toDate(Utils.DISPLAY_DATE_FORMAT)) || formattedDate == issueDate)) {
                        binding?.tvExpiryError?.setSafeText(getString(R.string.expiry_date_must_be_later_than_the_issue_date))
                        textView.setSafeText(formattedDate)
                        binding?.tvExpiryError?.visible()
                        isEnableSaveButton(isEnable = false)
                    } else {
                        textView.setSafeText(formattedDate)
                        expiryDate = formattedDate
                        binding?.tvExpiryError?.gone()
                        isEnableSaveButton(isEnable = true)
                    }
                }
            }
        }
    }

    private fun isEnableSaveButton(isEnable: Boolean) {
        binding?.layoutButtons?.btnSave?.isEnabled = isEnable
        binding?.layoutButtons?.btnSave?.isClickable = isEnable
    }

    private fun sendServerRequest() {
        uploadDocList.clear()
        frontDocumentBase64?.let { uploadDocList.add(it) }
        backDocumentBase64?.let { uploadDocList.add(it) }

        val isFrontBackImageAvailable = binding?.frontImage?.isNotEmpty().safeUnwrap()
        val isAso = licenseId == ProfileKeys.PROFILE_TO_ASO.intValue
        val isDriving = licenseId == ProfileKeys.PROFILE_TO_DRIVING_LICENSE.intValue
        val isElectrical = licenseId == ProfileKeys.PROFILE_TO_ELECTRICAL.intValue

        // For ASO, both dates are required
        if (isAso && (issueDate.isEmpty() || expiryDate.isEmpty())) {
            binding?.bottomScreen?.showBottomMessage(getString(R.string.please_capture_front_license_image))
            return
        }
        // For Driving/Electrical, only expiryDate is required
        if ((isDriving || isElectrical) && expiryDate.isEmpty()) {
            binding?.bottomScreen?.showBottomMessage(getString(R.string.please_capture_front_license_image))
            return
        }

        if (isFrontBackImageAvailable) {
            showProgressBar()

            val formattedIssueDate = when {
                isAso -> issueDate.convertDateFormat(
                    Utils.INPUT_DATE_FORMAT, Utils.DISPLAY_DATE_FORMAT
                )

                else -> null
            }
            val formattedExpiryDate = when {
                isAso || isDriving || isElectrical -> expiryDate.convertDateFormat(
                    Utils.INPUT_DATE_FORMAT, Utils.DISPLAY_DATE_FORMAT
                )

                else -> null
            }

            licenseViewModel.uploadDocument(
                apiCallJobs = licenseViewModel.apiCallJobs,
                viewModelScope = licenseViewModel.viewModelScope,
                uploadDocumentRequest = UploadDocumentRequest(
                    userId = userId,
                    documentTypeID = documentTypeId,
                    issueDate = formattedIssueDate,
                    expiryDate = formattedExpiryDate,
                    performedById = userId,
                    documentBase64List = uploadDocList
                )
            )
        } else {
            binding?.bottomScreen?.showBottomMessage(getString(R.string.please_capture_front_license_image))
        }
    }

    private fun handlePermissionRequest(flagFront: Boolean) {
        if (flagFront) {
            this.isFrontCam = true
            openCameraOrGalleryBottomSheet()
        } else {
            this.isBackCam = true
            openCameraOrGalleryBottomSheet()
        }
    }

    private fun handleGalleryPermissionRequest() {
        if (Utils.checkCameraStorageAndLocationPermission(requireContext())) {
            galleryHandler.launchPhotoPicker(
                galleryLauncher,
                intentType = Keys.PICK_IMAGE,
                mimeType = Keys.MIME_TYPE_IMAGE,
                multiFileEnable = false
            )
        } else {
            requestPermissions()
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
        if (!uri.isNullOrEmpty()) {
            handleImageProcessing(imageUri = uri.first())
        }
    }

    private fun hideBackLicense() {
        binding?.apply {
            tvBack.invisible()
            backImageConstraint.gone()
        }
    }

    private fun openCamera() {
        if (requireContext().hasCameraPermission()) {
            navigate(
                LicenseFragmentDirections.actionLicenseFragmentToCameraFragment(
                    frontCam = false, isLicense = true
                )
            )
        } else {
            requestPermissions()
        }
    }

    private fun openCameraOrGalleryBottomSheet() {
        if (requireContext().hasCameraPermission()) {
            val cameraOrGalleryBottomSheet = CameraOrGalleryBottomSheet.getInstance()
            childFragmentManager.showBottomSheetFragment(
                bottomSheetFragment = cameraOrGalleryBottomSheet,
                tag = getString(R.string.select_camera_or_gallery),
                bundle = Bundle(),
                configureBottomSheet = {
                    cameraOrGalleryBottomSheet.setClickListener(this)
                })
        } else {
            requestPermissions()
        }
    }

    override fun selectedOption(isCamera: Boolean) {
        if (isCamera) {
            openCamera()
        } else {
            handleGalleryPermissionRequest()
        }
    }

}

