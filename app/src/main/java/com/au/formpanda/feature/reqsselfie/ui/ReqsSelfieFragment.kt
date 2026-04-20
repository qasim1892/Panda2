/*
 * Copyright (c) 2023 Qasim Abbasi
 */

package com.au.formpanda.feature.reqsselfie.ui

import android.content.Intent
import android.graphics.Color
import android.location.Location
import android.net.Uri
import android.os.Bundle
import android.util.Log
import android.view.View
import androidx.activity.result.ActivityResultLauncher
import androidx.core.content.ContextCompat
import androidx.core.net.toUri
import androidx.fragment.app.setFragmentResultListener
import androidx.fragment.app.viewModels
import androidx.lifecycle.lifecycleScope
import androidx.lifecycle.viewModelScope
import com.au.formpanda.R
import com.au.formpanda.base.BaseBottomSheetFragment
import com.au.formpanda.base.BaseFragment.Companion.TAG
import com.au.formpanda.common.FetchState
import com.au.formpanda.databinding.FragmentReqsSelfieBinding
import com.au.formpanda.extensions.bitmapToBase64
import com.au.formpanda.extensions.delayOnLifecycle
import com.au.formpanda.extensions.ensureHighAccuracyLocation
import com.au.formpanda.extensions.getCurrentDateTime
import com.au.formpanda.extensions.getUpdatedLocation
import com.au.formpanda.extensions.gone
import com.au.formpanda.extensions.identifier
import com.au.formpanda.extensions.isClickAllowed
import com.au.formpanda.extensions.isConnectionOn
import com.au.formpanda.extensions.isLocationEnabled
import com.au.formpanda.extensions.isLocationEnabledWithHighAccuracy
import com.au.formpanda.extensions.isValid
import com.au.formpanda.extensions.logCrashlytics
import com.au.formpanda.extensions.mergeBase64Parts
import com.au.formpanda.extensions.navigate
import com.au.formpanda.extensions.observe
import com.au.formpanda.extensions.safeCast
import com.au.formpanda.extensions.safeToString
import com.au.formpanda.extensions.safeUnwrap
import com.au.formpanda.extensions.screenPixels
import com.au.formpanda.extensions.setVisible
import com.au.formpanda.extensions.showBottomMessage
import com.au.formpanda.extensions.showToast
import com.au.formpanda.extensions.splitBase64IntoParts
import com.au.formpanda.extensions.toStringOrEmpty
import com.au.formpanda.extensions.visible
import com.au.formpanda.feature.requirements.presentation.ReqsViewModel
import com.au.formpanda.feature.requirements.presentation.model.CheckListPhoto
import com.au.formpanda.feature.requirements.presentation.model.ChecklistPhotosResponse
import com.au.formpanda.geotag.GeoTagImage
import com.au.formpanda.interfaces.OnClickListener
import com.au.formpanda.utils.Keys
import com.au.formpanda.utils.Keys.REQ_SELFIE_ITEM
import com.au.formpanda.utils.Keys.REQ_SELFIE_TIME
import com.au.formpanda.utils.Keys.REQ_SELFIE_TYPE_ID
import com.au.formpanda.utils.Keys.SELFIE_TIME_INTERVAL
import com.au.formpanda.utils.Keys.SELFIE_TYPE_ID
import com.au.formpanda.utils.StcException
import com.au.formpanda.utils.Utils
import com.au.formpanda.utils.Utils.JPEG_IMAGE
import com.au.formpanda.utils.Utils.isConnectionOn
import com.au.formpanda.utils.enums.AllowJobSubmissionStages
import com.au.formpanda.utils.enums.UploadPhotoType
import dagger.hilt.android.AndroidEntryPoint
import kotlinx.coroutines.launch
import java.util.Random


@AndroidEntryPoint
class ReqsSelfieFragment :
    BaseBottomSheetFragment<FragmentReqsSelfieBinding>(R.layout.fragment_reqs_selfie),
    OnClickListener {

    private val reqsViewmodel: ReqsViewModel by viewModels()
    private var geoTagImage: GeoTagImage? = null
    private var jobChecklistTemplateItemID = 0
    private var jobId = 0
    private var itemCount: Int? = 0
    private var classTypeId = 0
    private var itemName = ""
    private var isSelfieAllowed = false
    private var performedById = 0
    private var jobVisitId: Int = 0
    private var selfieTypeId: Int = 0
    private var cameraActivityResultLauncher: ActivityResultLauncher<Intent>? = null
    private var selfieImage: String? = ""
    private var capturedPhotoUri: Uri? = null
    private var location: Location? = null
    private var timeInterval = 0L
    private var resolution: Int? = 0

    override fun init() {
        getArgument()
        geoTagImage = GeoTagImage(context = requireContext())
        startLocationUpdates()
        try {
            lifecycleScope.launch(reqsViewmodel.coroutineContextProvider.io) {
                performedById = reqsViewmodel.getUserId()
            }
        } catch (ex: Exception) {
            ex.printStackTrace()
        }
    }

    override fun onBind() {
        binding?.clickListener = this
        startShimmer()
        getSelfiePhoto()
    }

    override fun onStart() {
        super.onStart()
        context?.let {
            dialog?.screenPixels(
                screenHeightFloat = 1F, screenWidthFloat = 1.0F, it
            )
        }
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        setCameraResultListener()
    }

    private fun getSelfiePhoto() {
        getJobStage(jobId = jobId)
        fetchData()
    }

    private fun setCameraResultListener() {
        setFragmentResultListener(Keys.CAPTURED_PHOTO_URI) { _, bundle ->
            showProgressBar()
            delayOnLifecycle(
                delayInMs = 1000L,
                coroutineContext = reqsViewmodel.coroutineContextProvider.main,
                block = {
                    val result = bundle.getString(Keys.CAPTURED_PHOTO_URI).safeUnwrap()
                    if (result.isNotEmpty()) {
                        if (location.isValid()) {
                            capturedPhotoUri = result.toUri()
                            binding?.selfieCameraConstraint?.gone()
                            binding?.imgSelfie?.setImageURI(capturedPhotoUri)
                            setupCameraHandler(
                                fileUri = capturedPhotoUri,
                            )
                        } else {
                            hideProgressBar()
                            startLocationUpdates()
                            requireContext().showToast(getString(R.string.location_error))
                            return@delayOnLifecycle
                        }
                    } else {
                        hideProgressBar()
                        requireContext().showToast(getString(R.string.an_error_occurred_please_try_again))
                        return@delayOnLifecycle
                    }
                })
        }
    }

    private fun getJobStage(jobId: Int) {
        reqsViewmodel.getJobStage(viewModelScope = reqsViewmodel.viewModelScope, jobId = jobId)
    }

    override fun setupObservers() {
        observe(
            singleLiveEvent = reqsViewmodel.checkListItemsResponseState,
            action = ::getPhotosResponse
        )
        observe(singleLiveEvent = reqsViewmodel.jobStageResponseState, action = ::jobStagesResponse)
    }

    private fun getArgument() {
        selfieTypeId = requireArguments().getInt(SELFIE_TYPE_ID).safeUnwrap()
        jobId = requireArguments().getInt(Keys.JOB_ID).safeUnwrap()
        itemCount = requireArguments().getInt(Keys.UPLOADED_ITEM_COUNT).safeUnwrap()
        jobVisitId = requireArguments().getInt(Keys.JOB_VISIT_ID).safeUnwrap()
        jobChecklistTemplateItemID = requireArguments().getInt(Keys.TEMPLATE_ITEM_ID).safeUnwrap()
        itemName = requireArguments().getString(Keys.ITEM_NAME).safeUnwrap()
        classTypeId = requireArguments().getInt(Keys.CLASS_TYPE_ID).safeUnwrap()
        resolution = requireArguments().getInt(Keys.RESOLUTION).safeUnwrap()
        timeInterval = requireArguments().getLong(SELFIE_TIME_INTERVAL).safeUnwrap()

    }

    private fun getPhotosResponse(fetchState: FetchState) {
        when (fetchState) {
            is FetchState.Success<*> -> {
                val response = fetchState.data.safeCast<ChecklistPhotosResponse>()
                val selfieList = response?.jobChecklistPhotosResponse.safeUnwrap()
                getSelfieImageList(selfieList = selfieList)
            }

            is FetchState.Failure -> {
                stopShimmer()
                getSelfieImageList(selfieList = arrayListOf())
            }

            is FetchState.Loading -> Unit
        }
    }

    private fun jobStagesResponse(fetchState: FetchState) {
        when (fetchState) {
            is FetchState.Success<*> -> {
                val stages = fetchState.data.safeCast<Int>()
                isSelfieAllowed = AllowJobSubmissionStages.entries.any { it.stages == stages }
            }

            is FetchState.Failure -> Unit
            is FetchState.Loading -> Unit
        }
    }

    private fun updateSelfieTime(timeInMillis: Long, selfieTypeId: Int) {
        reqsViewmodel.updateSelfieTime(
            viewModelScope = reqsViewmodel.viewModelScope,
            jobId = jobId,
            selfieTypeId = selfieTypeId,
            time = timeInMillis.getCurrentDateTime()
        )
        val result = Bundle().apply {
            putLong(REQ_SELFIE_TIME, timeInMillis)
            putInt(REQ_SELFIE_TYPE_ID, selfieTypeId)
            putLong(SELFIE_TIME_INTERVAL, timeInterval)
        }
        parentFragmentManager.setFragmentResult(REQ_SELFIE_ITEM, result)
    }

    private fun setupCameraHandler(
        fileUri: Uri?
    ) {
        try {
            if (fileUri == null) return
            binding?.selfieCameraConstraint?.gone()
            setSelfieVisibility(isVisible = true)
            setRetakeButtonVisibility(isVisible = true)
            setInitStateVisibility(isVisible = false)
            geoTagImage?.createImage(
                jobId = jobId.toStringOrEmpty(),
                fileUri = fileUri,
                fileName = "${jobId}_${System.currentTimeMillis()}${JPEG_IMAGE}",
                location = location
            )
            geoTagImage?.apply {
                geoTagImage?.setBackgroundColor(
                    ContextCompat.getColor(
                        requireContext(), R.color.image_background
                    )
                )
                geoTagImage?.setTextColor(Color.WHITE)
            }
            val geoTagImageBitmap = geoTagImage?.getGeoTagBitmap()

            delayOnLifecycle(
                delayInMs = 500L,
                coroutineContext = reqsViewmodel.coroutineContextProvider.main,
                block = {
                    val resultImageBase64 =
                        geoTagImageBitmap?.bitmapToBase64(maxResolution = resolution.safeUnwrap())
                    if (!resultImageBase64.isNullOrEmpty()) {
                        try {
                            val captureTime = System.currentTimeMillis()
                            val selfieCaptureFormatedTime = captureTime.getCurrentDateTime()
                            val (p1, p2, p3) = splitBase64IntoParts(base64 = resultImageBase64)
                            reqsViewmodel.deleteExistingSelfies(
                                CheckListPhoto(
                                    id = Random().nextInt().safeUnwrap(),
                                    identifier = String.identifier(),
                                    photoURL = null,
                                    photoBase64 = p1,
                                    photoBase64Part2 = p2,
                                    photoBase64Part3 = p3,
                                    fileExtension = JPEG_IMAGE,
                                    scannedCode = "",
                                    jobID = jobId,
                                    isSelected = false,
                                    isSync = false,
                                    jobChecklistTemplateItemID = jobChecklistTemplateItemID,
                                    checklistClassTypeID = classTypeId,
                                    createdOn = selfieCaptureFormatedTime,
                                    photoCaptureTime = selfieCaptureFormatedTime,
                                    latitude = location?.latitude.safeToString(),
                                    longitude = location?.longitude.safeToString(),
                                    createdByID = performedById,
                                    source = Keys.PLATFORM_ANDROID,
                                    uploadTypeId = UploadPhotoType.CAMERA.intValue,
                                    isOnlineCapture = isConnectionOn(context = requireContext()).safeUnwrap()
                                ),
                                jobId = jobId,
                                templateId = jobChecklistTemplateItemID,
                            )
                            hideProgressBar()
                            setSelfieTime(timeInMillis = captureTime)
                            alertDialog(
                                title = getString(R.string.success), message = getString(
                                    R.string.selfie_upload_success,
                                ), icon = R.drawable.ic_success_dialog
                            ) {
                                dismiss()
                            }
                        } catch (ex: StcException) {
                            logCrashlytics(
                                throwable = ex,
                                tag = "resultImageBase64",
                                message = "resultImageBase64 failed in ReqsSelfieFragment:${ex.message}"
                            )

                        }
                    } else {
                        binding?.imgRetake?.showBottomMessage(getString(R.string.an_error_occurred_please_try_again))
                        hideProgressBar()
                    }
                })

        } catch (ex: StcException) {
            logCrashlytics(
                throwable = ex,
                tag = "setupCameraHandler",
                message = "setupCameraHandler failed in ReqsSelfieFragment"
            )
        }
    }

    private fun getSelfieImageList(selfieList: ArrayList<CheckListPhoto>?) {
        val selfie = selfieList
            ?.firstOrNull { !it.displayImageData.isNullOrBlank() }
            ?: selfieList?.firstOrNull()
        stopShimmer()
        if (selfieList.isNullOrEmpty()) {
            setSelfieVisibility(isVisible = false)
            setInitStateVisibility(isVisible = true)
            setRetakeButtonVisibility(isVisible = false)
        } else {
            val selfieBase64 = mergeBase64Parts(
                part1 = selfie?.photoBase64,
                part2 = selfie?.photoBase64Part2,
                part3 = selfie?.photoBase64Part3
            )

            selfieImage = selfieBase64.takeIf { it.isNotBlank() } ?: selfie?.photoURL

            binding?.selfieImage = selfieImage
            setSelfieVisibility(isVisible = true)
            setInitStateVisibility(isVisible = false)
            setRetakeButtonVisibility(isVisible = true)
        }

    }

    private fun startLocationUpdates() {
        requireContext().getUpdatedLocation(onLocationSuccess = { location ->
            this.location = location
        }, onLocationFailed = {
            Log.d(TAG, "location failed")
        })
    }

    private fun setSelfieTime(timeInMillis: Long) {
        val updatedTime = if (itemCount.safeUnwrap() > 0) 0L else timeInMillis
        val updatedSelfieTypeId = if (itemCount.safeUnwrap() > 0) 0 else selfieTypeId
        updateSelfieTime(timeInMillis = updatedTime, selfieTypeId = updatedSelfieTypeId)
    }

    private fun setRetakeButtonVisibility(isVisible: Boolean) {
        binding?.imgRetake?.setVisible(isVisible = isVisible)
    }

    private fun setSelfieVisibility(isVisible: Boolean) {
        binding?.imgSelfie?.setVisible(isVisible = isVisible)
    }

    override fun onClick(view: View) {
        if (!isClickAllowed()) return
        when (view.id) {
            R.id.selfieCameraConstraint -> {
                handlePermissionRequest()
            }

            R.id.close -> {
                dismiss()
            }

            R.id.img_retake -> {
                handlePermissionRequest()
            }
        }
    }

    private fun setInitStateVisibility(isVisible: Boolean) {
        binding?.apply {
            selfieCameraConstraint.setVisible(isVisible = isVisible)
        }
    }

    private fun handlePermissionRequest() {
        takePhotoPermissionRequest(
            isAllowed = isSelfieAllowed,
            checkPermissions = { Utils.checkCameraStorageAndLocationPermission(requireContext()) },
            isLocationEnabled = { requireContext().isLocationEnabled().safeUnwrap() },
            requestPermissions = { requestCameraAndLocationPermissions() },
            onPermissionsGranted = {
                navigate(
                    ReqsSelfieFragmentDirections.actionReqsSelfieFragmentToCameraFragment(
                        frontCam = true, isLicense = false
                    )
                )

            },
            onImageNotAllowed = {
                alertDialog(
                    title = getString(R.string.alert),
                    message = getString(R.string.not_allow_take_image),
                    icon = R.drawable.ic_warning
                ) {
                    dismiss()
                }
            })
    }

    private fun takePhotoPermissionRequest(
        isAllowed: Boolean,
        checkPermissions: () -> Boolean,
        isLocationEnabled: () -> Boolean,
        requestPermissions: () -> Unit,
        onPermissionsGranted: () -> Unit,
        onImageNotAllowed: () -> Unit
    ) {
        if (isAllowed) {
            if (checkPermissions()) {
                lifecycleScope.launch(reqsViewmodel.coroutineContextProvider.main) {
                    if (isLocationEnabled()) {
                        if (!requireContext().isLocationEnabledWithHighAccuracy()) {
                            requireActivity().ensureHighAccuracyLocation(
                                onEnabled = {
                                    onPermissionsGranted()
                                },

                                onUnavailable = {
                                    requireContext().showToast(getString(R.string.high_accuracy_location_is_required))
                                })

                        } else {
                            onPermissionsGranted()
                        }
                    } else {
                        showLocationDisabledDialog(context = requireContext())
                    }
                }

            } else {
                requestPermissions()
            }
        } else {
            onImageNotAllowed()
        }
    }

    private fun fetchData() {
        if (requireContext().isConnectionOn()) {
            reqsViewmodel.getPhotos(
                viewModelScope = reqsViewmodel.viewModelScope,
                jobId = jobId,
                templateId = jobChecklistTemplateItemID,
                performedBy = performedById,
                isRefresh = true,
                classTypeId = classTypeId.safeUnwrap()
            )
        } else {
            reqsViewmodel.getPhotos(
                viewModelScope = reqsViewmodel.viewModelScope,
                jobId = jobId,
                templateId = jobChecklistTemplateItemID,
                performedBy = performedById,
                isRefresh = false,
                classTypeId = classTypeId.safeUnwrap()
            )
        }

    }

    private fun startShimmer() {
        binding?.apply {
            shimmerLayout.shimmerEffect.startShimmer()
            shimmerLayout.shimmerEffect.visible()
            tvSelfieTitle.gone()
            close.gone()
            selfieCameraConstraint.gone()
        }
    }

    private fun stopShimmer() {
        binding?.apply {
            shimmerLayout.shimmerEffect.stopShimmer()
            shimmerLayout.shimmerEffect.gone()
            tvSelfieTitle.visible()
            close.visible()
            selfieCameraConstraint.visible()
        }
    }

    private fun requestCameraAndLocationPermissions() {
        requestAllPermission.launch(Utils.getRequiredPermissions())
    }

    override fun onDestroyView() {
        super.onDestroyView()
        if (binding != null) {
            binding = null
        }
        if (cameraActivityResultLauncher != null) {
            cameraActivityResultLauncher = null
        }
    }
}
