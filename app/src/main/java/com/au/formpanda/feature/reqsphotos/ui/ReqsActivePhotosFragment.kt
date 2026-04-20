/*
 * Copyright (c) 2023 Qasim Abbasi
 */

package com.au.formpanda.feature.reqsphotos.ui

import android.content.Intent
import android.graphics.Color
import android.location.Location
import android.net.Uri
import android.os.Bundle
import android.util.Log
import android.view.View
import androidx.activity.result.ActivityResultLauncher
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.core.content.ContextCompat
import androidx.core.content.FileProvider
import androidx.core.net.toUri
import androidx.core.view.isVisible
import androidx.fragment.app.setFragmentResultListener
import androidx.fragment.app.viewModels
import androidx.lifecycle.lifecycleScope
import androidx.lifecycle.viewModelScope
import androidx.swiperefreshlayout.widget.SwipeRefreshLayout
import com.au.formpanda.BuildConfig
import com.au.formpanda.R
import com.au.formpanda.base.BaseFragment
import com.au.formpanda.common.FetchState
import com.au.formpanda.common.GalleryHandler
import com.au.formpanda.databinding.FragmentReqsActivePhotosBinding
import com.au.formpanda.dialog.ImageViewerDialog
import com.au.formpanda.extensions.bitmapToBase64
import com.au.formpanda.extensions.delayOnLifecycle
import com.au.formpanda.extensions.ensureHighAccuracyLocation
import com.au.formpanda.extensions.getAndroidId
import com.au.formpanda.extensions.getCurrentDateTime
import com.au.formpanda.extensions.getUpdatedLocation
import com.au.formpanda.extensions.gone
import com.au.formpanda.extensions.identifier
import com.au.formpanda.extensions.isBase64Image
import com.au.formpanda.extensions.isClickAllowed
import com.au.formpanda.extensions.isHttpUrl
import com.au.formpanda.extensions.isInvalidBase64
import com.au.formpanda.extensions.isLocationEnabled
import com.au.formpanda.extensions.isLocationEnabledWithHighAccuracy
import com.au.formpanda.extensions.isValid
import com.au.formpanda.extensions.logCrashlytics
import com.au.formpanda.extensions.navigate
import com.au.formpanda.extensions.observe
import com.au.formpanda.extensions.safeCast
import com.au.formpanda.extensions.safeToString
import com.au.formpanda.extensions.safeUnwrap
import com.au.formpanda.extensions.setSafeText
import com.au.formpanda.extensions.setVisible
import com.au.formpanda.extensions.showBottomMessage
import com.au.formpanda.extensions.showBottomSheetFragment
import com.au.formpanda.extensions.showConfirmationAlertDialog
import com.au.formpanda.extensions.showToast
import com.au.formpanda.extensions.splitBase64IntoParts
import com.au.formpanda.extensions.toStringOrEmpty
import com.au.formpanda.extensions.uriToBase64Image
import com.au.formpanda.extensions.visible
import com.au.formpanda.extensions.withInternetCheck
import com.au.formpanda.feature.reqsphotos.ui.adapter.ReqsPhotosAdapter
import com.au.formpanda.feature.requirements.data.model.Photo
import com.au.formpanda.feature.requirements.presentation.ReqsViewModel
import com.au.formpanda.feature.requirements.presentation.model.CheckListPhoto
import com.au.formpanda.feature.requirements.presentation.model.ChecklistPhotosResponse
import com.au.formpanda.geotag.GeoTagImage
import com.au.formpanda.interfaces.ChecklistItemCheckListener
import com.au.formpanda.interfaces.ChecklistPhotoClickListener
import com.au.formpanda.interfaces.ImageOrPdfInterface
import com.au.formpanda.interfaces.OnClickListener
import com.au.formpanda.interfaces.ServiceCallback
import com.au.formpanda.utils.Keys
import com.au.formpanda.utils.Utils
import com.au.formpanda.utils.Utils.JPEG_IMAGE
import com.au.formpanda.utils.Utils.PDF_DOC
import com.au.formpanda.utils.Utils.isConnectionOn
import com.au.formpanda.utils.enums.AllowJobSubmissionStages
import com.au.formpanda.utils.enums.ChecklistKeys
import com.au.formpanda.utils.enums.UploadPhotoType
import dagger.hilt.android.AndroidEntryPoint
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.io.File
import java.lang.System.currentTimeMillis
import java.util.Random


@AndroidEntryPoint
class ReqsActivePhotosFragment :
    BaseFragment<FragmentReqsActivePhotosBinding>(R.layout.fragment_reqs_active_photos),
    GalleryHandler.GalleryResultListener, OnClickListener, ChecklistItemCheckListener,
    ChecklistPhotoClickListener, SwipeRefreshLayout.OnRefreshListener, ImageOrPdfInterface {

    private val reqsViewModel: ReqsViewModel by viewModels()
    private lateinit var checklistPhotosAdapter: ReqsPhotosAdapter
    private lateinit var galleryHandler: GalleryHandler
    private lateinit var galleryLauncher: ActivityResultLauncher<PickVisualMediaRequest>
    private lateinit var pdfLauncher: ActivityResultLauncher<Intent>
    private var geoTagImage: GeoTagImage? = null
    private var jobChecklistTemplateItemID = 0
    private var jobId = 0
    private var classTypeId = 0
    private var itemName = ""
    private val photosList: ArrayList<Photo> = arrayListOf()
    private var checkListPhotos: ArrayList<CheckListPhoto>? = arrayListOf()
    private val selectedPhotosList: ArrayList<String> = arrayListOf()
    private var performedById = 0
    private var deviceId = ""
    private var jobVisitId: Int = 0
    private var requiredUploadCount = 0
    private var isItemChecked = false
    private var isUpdatingSelectAll = false
    private var isAllowFromGallery = false
    private var isGalleryPickerOpened = false
    private var isTakePhotosAllowed = false
    private var location: Location? = null
    private var capturedPhotoUri: Uri? = null
    private var resolution: Int? = 0
    private var isDeletedReq: Boolean = false

    override fun init() {
        setupGalleryHandler()
        getArgument()
        checklistPhotosAdapter = ReqsPhotosAdapter(
            checklistItemCheckListener = this, checklistPhotoClickListener = this
        )
        geoTagImage = GeoTagImage(context = requireContext())
        setupPdfHandler()
        setFragmentResultListener()

    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        startLocationUpdates()
    }

    private fun setFragmentResultListener() {
        setFragmentResultListener(Keys.CAPTURED_PHOTO_URI) { _, bundle ->
            val result = bundle.getString(Keys.CAPTURED_PHOTO_URI).safeUnwrap()
            showProgressBar()
            startLocationUpdates()
            delayOnLifecycle(
                delayInMs = 2000,
                coroutineContext = reqsViewModel.coroutineContextProvider.main,
                block = {
                    if (result.isNotEmpty()) {
                        if (location.isValid()) {
                            capturedPhotoUri = result.toUri()
                            handleImageProcessing(
                                fileUri = capturedPhotoUri,
                                captureTime = currentTimeMillis().getCurrentDateTime()
                            )
                        } else {
                            startLocationUpdates()
                            hideProgressBar()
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

    override fun onResume() {
        super.onResume()
        if (!isAutoTimeEnabled(context = requireContext())) {
            showAutoTimeAlert()
        }
    }

    private fun startLocationUpdates() {
        requireContext().getUpdatedLocation(onLocationSuccess = { location ->
            this.location = location

        }, onLocationFailed = {
            Log.d(TAG, "Location failed")
        })
    }

    private fun getArgument() {
        isAllowFromGallery = requireArguments().getBoolean(Keys.IS_ALLOW_GALLERY)
        jobId = requireArguments().getInt(Keys.JOB_ID).safeUnwrap()
        jobVisitId = requireArguments().getInt(Keys.JOB_VISIT_ID).safeUnwrap()
        jobChecklistTemplateItemID = requireArguments().getInt(Keys.TEMPLATE_ITEM_ID).safeUnwrap()
        itemName = requireArguments().getString(Keys.ITEM_NAME).safeUnwrap()
        classTypeId = requireArguments().getInt(Keys.CLASS_TYPE_ID).safeUnwrap()
        resolution = requireArguments().getInt(Keys.RESOLUTION).safeUnwrap()
        requiredUploadCount = requireArguments().getInt(Keys.REQUIRED_ITEM_COUNT)
        isDeletedReq = requireArguments().getBoolean(Keys.IS_DELETED_REQ).safeUnwrap()
    }

    private fun setAdapter() {
        hideProgressBar()
        if (checkListPhotos?.size.safeUnwrap() > 0) {
            setViewsVisibility(isVisible = true)
            checkListPhotos?.let { checklistPhotosAdapter.setItems(it) }
            binding?.photosRecyclerView?.scrollToPosition(0)
        } else {
            setViewsVisibility(isVisible = false)
        }
    }

    override fun onBind() {
        val listener = this
        deviceId = requireContext().getAndroidId()
        startShimmer()
        getJobStage(jobId = jobId)
        pickFromGallery(isAllowFromGallery = isAllowFromGallery)
        binding?.apply {
            photosAdapter = checklistPhotosAdapter
            photosSwipeRefresh.setOnRefreshListener(listener)
            selectAll.buttonTintList = null
            clickListener = listener
            layoutOptions.itemClick = listener
            selectAll.setOnCheckedChangeListener { _, isChecked ->
                if (isUpdatingSelectAll) return@setOnCheckedChangeListener
                selectedPhotosList.clear()
                if (isChecked) {
                    checkListPhotos?.forEach {
                        selectedPhotosList.add(it.identifier.safeUnwrap())
                    }
                }
                optionButtons(isVisible = isChecked)
                checklistPhotosAdapter.selectAll(isAllSelected = isChecked)
            }
        }
        lifecycleScope.launch(reqsViewModel.coroutineContextProvider.io) {
            performedById = reqsViewModel.getUserId()
            getPhotos()
        }
    }

    override fun setupObservers() {
        observe(reqsViewModel.checkListItemsResponseState, ::getPhotosResponse)
        observe(reqsViewModel.jobStageResponseState, ::jobStagesResponse)
    }

    private fun getJobStage(jobId: Int) {
        reqsViewModel.getJobStage(viewModelScope = reqsViewModel.viewModelScope, jobId = jobId)
    }

    private fun updateUploadedCount(checkListPhoto: ArrayList<CheckListPhoto>) {
        val itemSize = checkListPhoto.size
        reqsViewModel.updateUploadedCount(
            viewModelScope = reqsViewModel.viewModelScope,
            jobId = jobId,
            jobChecklistTemplateItemID = jobChecklistTemplateItemID,
            uploadedCount = itemSize
        )
        setIsChecked(itemSize = checkListPhoto.size)
    }

    private fun fetchData(isRefresh: Boolean) {
        reqsViewModel.getPhotos(
            viewModelScope = reqsViewModel.viewModelScope,
            jobId = jobId,
            templateId = jobChecklistTemplateItemID,
            performedBy = performedById,
            isRefresh = isRefresh,
            classTypeId = classTypeId.safeUnwrap()
        )
    }

    private fun pickFromGallery(isAllowFromGallery: Boolean) {
        binding?.apply {
            btnGallery.setVisible(isAllowFromGallery)
            tvGallery.setVisible(isAllowFromGallery)
        }
    }

    override fun onGalleryResult(uri: List<Uri>?) {
        if (uri != null) {
            photosList.clear()
            showProgressBar()
            lifecycleScope.launch {
                uri.forEach { resultUri ->
                    val mimeType = requireContext().contentResolver.getType(resultUri)
                    val fileExtension = when {
                        mimeType?.startsWith("image/") == true -> JPEG_IMAGE
                        mimeType == "application/pdf" -> PDF_DOC
                        else -> "image/"
                    }
                    var resultBase64: String? = null
                    var filePath: String? = null
                    withContext(reqsViewModel.coroutineContextProvider.io) {
                        when (fileExtension) {
                            JPEG_IMAGE -> {
                                resultBase64 = resultUri.uriToBase64Image(
                                    context = requireContext(),
                                    maxResolution = resolution.safeUnwrap()
                                )
                            }

                            PDF_DOC -> {
                                val cacheFile = File(
                                    requireContext().cacheDir, "pdf_${currentTimeMillis()}.pdf"
                                )
                                requireContext().contentResolver.openInputStream(resultUri)
                                    ?.use { input ->
                                        cacheFile.outputStream().use { output ->
                                            input.copyTo(output)
                                        }
                                    }
                                filePath = cacheFile.absolutePath
                            }

                            else -> return@withContext
                        }
                    }
                    if ((!resultBase64.isNullOrEmpty() || !filePath.isNullOrEmpty())) {
                        photosList.add(
                            Photo(
                                photoBase64 = resultBase64,
                                photoPath = filePath,
                                fileExtension = fileExtension,
                                photoCaptureTime = currentTimeMillis().getCurrentDateTime(),
                                latitude = location?.latitude.safeToString(),
                                longitude = location?.longitude.safeToString(),
                                source = Keys.PLATFORM_ANDROID,
                                identifier = String.identifier(),
                                ipAddress = Utils.getDeviceIpAddress().safeUnwrap(),
                                userDeviceID = deviceId.safeToString(),
                                uploadTypeId = UploadPhotoType.GALLERY.intValue,
                                appVersion = BuildConfig.VERSION_NAME,
                                isOnlineCapture = isConnectionOn(context = requireContext()).safeUnwrap()
                            )
                        )
                    }
                }

                if (photosList.isNotEmpty()) {
                    photosList.forEach { photo ->
                        saveOfflinePhoto(
                            photo = photo.photoBase64.safeToString(),
                            photoPath = photo.photoPath.safeToString(),
                            latitude = location?.latitude,
                            longitude = location?.longitude,
                            captureTime = currentTimeMillis().getCurrentDateTime(),
                            uploadTypeId = photo.uploadTypeId.safeUnwrap(),
                            fileExtension = photo.fileExtension.safeUnwrap(),
                            isOnlineCapture = isConnectionOn(context = requireContext()).safeUnwrap()
                        )
                    }
                } else {
                    hideProgressBar()
                }
            }
        }
    }

    private fun saveOfflinePhoto(
        photo: String,
        latitude: Double?,
        longitude: Double?,
        captureTime: String,
        uploadTypeId: Int,
        fileExtension: String,
        photoPath: String,
        isOnlineCapture: Boolean?
    ) {
        val (p1, p2, p3) = splitBase64IntoParts(base64 = photo)
        reqsViewModel.savePhotoToLocal(
            CheckListPhoto(
                id = Random().nextInt().safeUnwrap(),
                photoURL = null,
                fileExtension = fileExtension,
                photoBase64 = p1,
                photoBase64Part2 = p2,
                photoBase64Part3 = p3,
                photoPath = photoPath,
                scannedCode = "",
                jobID = jobId,
                checklistClassTypeID = classTypeId,
                isSelected = false,
                isSync = false,
                photoCaptureTime = captureTime,
                jobChecklistTemplateItemID = jobChecklistTemplateItemID,
                createdOn = captureTime,
                latitude = latitude.safeToString(),
                longitude = longitude.safeToString(),
                createdByID = performedById,
                source = Keys.PLATFORM_ANDROID,
                identifier = String.identifier(),
                uploadTypeId = uploadTypeId,
                isOnlineCapture = isOnlineCapture.safeUnwrap()
            )
        )
        delayOnLifecycle(
            delayInMs = 500L,
            coroutineContext = reqsViewModel.coroutineContextProvider.io,
            block = {
                fetchData(isRefresh = false)
            })

    }

    private fun setupGalleryHandler() {
        galleryHandler = GalleryHandler(listener = this)
        galleryLauncher = registerForActivityResult(
            ActivityResultContracts.PickMultipleVisualMedia(
                maxItems = 5
            )
        ) { resultUri ->
            if (resultUri.isNotEmpty()) {
                onGalleryResult(uri = resultUri)
            }
            isGalleryPickerOpened = false
        }
    }

    private fun setViewsVisibility(isVisible: Boolean) {
        binding?.apply {
            setViewsVisibility(
                isVisible = isVisible,
                visibleViews = listOf(tvCheckbox, selectAll, photosRecyclerView),
                hiddenViews = listOf(layoutEmpty.root)
            )

            if (!isVisible) {
                layoutEmpty.tvEmpty.setSafeText(getString(R.string.empty_photos))
                layoutEmpty.tvStartUpload.setSafeText(getString(R.string.upload_photos_to_display))
            }
        }
    }

    private fun setViewsVisibility(
        isVisible: Boolean, visibleViews: List<View>, hiddenViews: List<View>
    ) {
        visibleViews.forEach { it.isVisible = isVisible }
        hiddenViews.forEach { it.isVisible = !isVisible }
    }

    private fun setIsChecked(itemSize: Int) {
        if (itemSize >= requiredUploadCount) {
            reqsViewModel.updateIsCheckedStatus(
                viewModelScope = reqsViewModel.viewModelScope,
                jobId = jobId.safeUnwrap(),
                jobChecklistTemplateItemID = jobChecklistTemplateItemID,
                isChecked = true
            )
        } else {
            reqsViewModel.updateIsCheckedStatus(
                viewModelScope = reqsViewModel.viewModelScope,
                jobId = jobId.safeUnwrap(),
                jobChecklistTemplateItemID = jobChecklistTemplateItemID,
                isChecked = false
            )
        }
    }

    private fun jobStagesResponse(fetchState: FetchState) {
        when (fetchState) {
            is FetchState.Success<*> -> {
                val stages = fetchState.data.safeCast<Int>()
                isTakePhotosAllowed = AllowJobSubmissionStages.entries.any { it.stages == stages }
            }

            is FetchState.Failure -> Unit
            is FetchState.Loading -> Unit
        }
    }

    private fun getPhotosResponse(fetchState: FetchState) {
        when (fetchState) {
            is FetchState.Success<*> -> {
                clearDeleteList()
                stopShimmer()
                stopLoader()
                binding?.selectAll?.isChecked = false
                fetchState.data?.let { data ->
                    val response = data.safeCast<ChecklistPhotosResponse>()
                    if (response != null) {
                        val checklistPhotosList = response.jobChecklistPhotosResponse
                        checkListPhotos = checklistPhotosList?.filter { !it.isDeleted }
                            .safeCast<ArrayList<CheckListPhoto>>()
                        if (checkListPhotos?.isNotEmpty() == true) {
                            updateUploadedCount(checkListPhoto = checkListPhotos.safeUnwrap())
                        } else {
                            updateUploadedCount(checkListPhoto = arrayListOf())
                        }
                        setAdapter()

                    }
                }
            }

            is FetchState.Failure -> {
                stopLoader()
                setAdapter()
                stopShimmer()
                hideProgressBar()
            }

            is FetchState.Loading -> Unit
        }
    }

    private fun handlePermissionRequest() {
        if (isTakePhotosAllowed) {
            if (Utils.checkCameraStorageAndLocationPermission(requireContext())) {
                if (requireContext().isLocationEnabled().safeUnwrap()) {
                    lifecycleScope.launch(reqsViewModel.coroutineContextProvider.main) {
                        if (!requireContext().isLocationEnabledWithHighAccuracy()) {

                            requireActivity().ensureHighAccuracyLocation(

                                onEnabled = {
                                    navigateToCamera()
                                },

                                onUnavailable = {
                                    requireContext().showToast(getString(R.string.high_accuracy_location_is_required))
                                })

                        } else {
                            navigateToCamera()
                        }
                    }

                } else {
                    showLocationDisabledDialog(context = requireContext())
                }
            } else {
                requestPermissions()
            }
        } else {
            alertDialog(
                title = getString(R.string.alert),
                message = getString(R.string.not_allow_take_image),
                icon = R.drawable.ic_warning
            ) {}
        }
    }

    private fun navigateToCamera() {
        navigate(
            ReqsActivePhotosFragmentDirections.actionChecklistPhotosFragmentToCameraFragment(
                frontCam = false, isLicense = false
            )
        )
    }

    private fun handleImageProcessing(
        fileUri: Uri?, captureTime: String
    ) {
        try {
            if (fileUri == null) return
            if (classTypeId != ChecklistKeys.CES_CLASS_TYPE.value) {
                geoTagImage?.createImage(
                    jobId = jobId.toStringOrEmpty(),
                    fileUri = fileUri,
                    fileName = "${jobId}_${currentTimeMillis()}$JPEG_IMAGE",
                    location = location,
                )
                geoTagImage?.apply {
                    setBackgroundColor(
                        ContextCompat.getColor(
                            requireContext(), R.color.image_background
                        )
                    )
                    setTextColor(Color.WHITE)
                }
                val geoTagImageBitmap = geoTagImage?.getGeoTagBitmap()
                delayOnLifecycle(
                    delayInMs = 500L,
                    coroutineContext = reqsViewModel.coroutineContextProvider.main,
                    block = {
                        val resultImageBase64 =
                            geoTagImageBitmap?.bitmapToBase64(maxResolution = resolution.safeUnwrap())
                        if (resultImageBase64.isInvalidBase64()) {
                            handleInvalidImage()
                        } else {
                            storeImage(
                                image = resultImageBase64,
                                captureTime = captureTime,
                                isOnlineCapture = isConnectionOn(context = requireContext()).safeUnwrap()
                            )
                        }

                    })
            } else {
                val resultImage = fileUri.uriToBase64Image(
                    context = requireContext(), maxResolution = resolution.safeUnwrap()
                )
                storeImage(
                    image = resultImage.safeUnwrap(),
                    captureTime = captureTime,
                    isOnlineCapture = isConnectionOn(context = requireContext()).safeUnwrap()
                )
            }


        } catch (ex: Exception) {
            logCrashlytics(
                throwable = ex,
                tag = "handleImageProcessing",
                message = "handleImageProcessing failed in ReqsActivePhotosFragment"
            )
        }
    }

    private fun handleInvalidImage() {
        hideProgressBar()
        alertDialog(
            title = getString(R.string.error),
            message = getString(R.string.an_error_occurred_please_try_again)
        ) {

        }

    }

    private fun storeImage(
        image: String?, captureTime: String, photoPath: String? = "", isOnlineCapture: Boolean
    ) {
        if (!image.isNullOrEmpty()) {
            saveOfflinePhoto(
                photo = image,
                latitude = location?.latitude.safeUnwrap(),
                longitude = location?.longitude.safeUnwrap(),
                captureTime = captureTime,
                uploadTypeId = UploadPhotoType.CAMERA.intValue,
                fileExtension = JPEG_IMAGE,
                photoPath = photoPath.safeToString(),
                isOnlineCapture = isOnlineCapture
            )
        } else {
            binding?.btnGallery?.showBottomMessage(getString(R.string.an_error_occurred_please_try_again))
            hideProgressBar()
        }

    }


    override fun onClick(view: View) {
        if (!isClickAllowed()) return
        when (view.id) {
            R.id.btn_camera -> {
                handlePermissionRequest()
            }

            R.id.btn_gallery -> {
                if (classTypeId == ChecklistKeys.CES_CLASS_TYPE.value) {
                    openImageOrPdfBottomSheet()
                } else {
                    openGallery()
                }
            }

            R.id.bottomLayout -> Unit
            R.id.img_delete -> {
                requireContext().showConfirmationAlertDialog(
                    title = getString(R.string.alert),
                    message = getString(R.string.are_you_sure_you_want_to_delete_selected_items),
                    icon = R.drawable.ic_alert,
                    positiveButtonText = getString(R.string.yes),
                    negativeButtonText = getString(R.string.no),
                    onPositiveClick = {
                        showProgressBar()
                        val itemsToDelete = selectedPhotosList.size
                        val currentItemSize = checkListPhotos?.size ?: 0
                        val newItemSize = if (currentItemSize > itemsToDelete) {
                            currentItemSize - itemsToDelete
                        } else {
                            0
                        }
                        reqsViewModel.updateUploadedCount(
                            viewModelScope = reqsViewModel.viewModelScope,
                            jobId = jobId,
                            jobChecklistTemplateItemID = jobChecklistTemplateItemID,
                            uploadedCount = newItemSize
                        )
                        serviceCallback()?.shouldStartService(shouldStart = false)
                        setIsChecked(itemSize = newItemSize)
                        selectedPhotosList.forEach { identifier ->
                            reqsViewModel.updateIsDeletedStatusByIdentifier(
                                identifier = identifier, templateId = jobChecklistTemplateItemID
                            )
                        }
                        delayOnLifecycle(
                            delayInMs = 1500L,
                            coroutineContext = reqsViewModel.coroutineContextProvider.main,
                            block = {
                                selectedPhotosList.forEach { identifier ->
                                    reqsViewModel.getActivePhotos(
                                        viewModelScope = reqsViewModel.viewModelScope,
                                        jobId = jobId,
                                        templateId = jobChecklistTemplateItemID,
                                        identifier = identifier
                                    )
                                }
                                clearDeleteList()
                                serviceCallback()?.shouldStartService(shouldStart = true)
                                hideProgressBar()
                            })
                    },
                    onNegativeClick = {})

            }

        }
    }

    private fun clearDeleteList() {
        isItemChecked = false
        optionButtons(isVisible = false)
        selectedPhotosList.clear()
        updateSelectAllCheckbox()
    }

    private fun startShimmer() {
        binding?.apply {
            shimmerLayout.shimmerEffect.startShimmer()
            shimmerLayout.shimmerEffect.visible()
        }
    }

    private fun stopShimmer() {
        binding?.apply {
            shimmerLayout.shimmerEffect.stopShimmer()
            shimmerLayout.shimmerEffect.gone()

        }
    }

    private fun optionButtons(isVisible: Boolean) {
        binding?.layoutOptions?.apply {
            if (isVisible) {
                root.visible()
            } else {
                root.gone()
            }

        }
    }

    private fun selectAllOption() {
        if (selectedPhotosList.isNotEmpty()) {
            optionButtons(isVisible = true)
        } else {
            optionButtons(isVisible = false)
        }
    }

    private fun updateSelectAllCheckbox() {
        isUpdatingSelectAll = true
        binding?.selectAll?.isChecked = selectedPhotosList.size == checkListPhotos?.size
        isUpdatingSelectAll = false
    }

    override fun onItemCheck(position: Int, isChecked: Boolean) {
        isItemChecked = isChecked
        checkListPhotos?.get(position)?.isSelected = isItemChecked
        val itemIdentifier = checkListPhotos?.get(position)?.identifier.safeUnwrap()

        if (isChecked) {
            if (selectedPhotosList.contains(itemIdentifier).safeUnwrap().not()) {
                selectedPhotosList.add(itemIdentifier)
            }

        } else {
            selectedPhotosList.remove(itemIdentifier)

        }
        updateSelectAllCheckbox()
        selectAllOption()
    }

    private fun imageViewerDialog(image: String) {
        val customDialog = ImageViewerDialog(context = requireContext(), image = image)
        customDialog.setCloseButton {
            customDialog.hide()
        }
        customDialog.show()
    }

    override fun onDestroyView() {
        super.onDestroyView()
        reqsViewModel.cancelAllJobs()
        hideProgressBar()
        checklistPhotosAdapter.clearListeners()
    }

    override fun onItemClick(photoUrl: String?) {
        val context = requireContext()
        val fileData = photoUrl.safeUnwrap()
        when {
            fileData.isBase64Image() || (fileData.isHttpUrl() && !fileData.endsWith(
                ".pdf", true
            )) -> {
                imageViewerDialog(image = fileData)
            }

            fileData.isHttpUrl() && fileData.endsWith(".pdf", true) -> {
                withInternetCheck {
                    val intent = Intent(Intent.ACTION_VIEW).apply {
                        setDataAndType(fileData.toUri(), "application/pdf")
                        addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
                        addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP or Intent.FLAG_ACTIVITY_NEW_TASK)
                    }
                    try {
                        context.startActivity(intent)
                    } catch (ex: Exception) {
                        logCrashlytics(
                            throwable = ex,
                            tag = "onItemClick",
                            message = "open pdf error ReqsActivePhotosFragment"
                        )
                        context.showToast(getString(R.string.no_app_available_to_open_pdf))
                    }
                }
            }

            fileData.endsWith(".pdf", true) -> {
                val file = File(fileData)
                if (file.exists()) {
                    val uri = FileProvider.getUriForFile(
                        context, "${context.packageName}.fileprovider", file
                    )
                    val intent = Intent(Intent.ACTION_VIEW).apply {
                        setDataAndType(uri, "application/pdf")
                        addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
                        addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP or Intent.FLAG_ACTIVITY_NEW_TASK)
                    }
                    try {
                        context.startActivity(intent)
                    } catch (ex: Exception) {
                        context.showToast(getString(R.string.unable_to_open_local_pdf_no_viewer_app_found))
                        logCrashlytics(
                            throwable = ex,
                            tag = "onItemClick",
                            message = "open local pdf ReqsActivePhotosFragment"
                        )
                    }
                } else {
                    context.showToast(getString(R.string.pdf_file_not_found_on_device))
                }
            }

            else -> {
                context.showToast(getString(R.string.unsupported_file_format_or_missing_file))
            }
        }
    }

    override fun onRefresh() {
        getPhotos()
    }

    private fun getPhotos() {
        if (isConnectionOn(requireContext())) {
            fetchData(isRefresh = true)
        } else {
            fetchData(isRefresh = false)
        }
    }

    private fun stopLoader() {
        binding?.apply {
            photosSwipeRefresh.isRefreshing = false
        }
    }

    private fun serviceCallback(): ServiceCallback? {
        return activity as? ServiceCallback
    }

    private fun setupPdfHandler() {
        galleryHandler = GalleryHandler(this)
        pdfLauncher =
            registerForActivityResult(ActivityResultContracts.StartActivityForResult()) { result ->
                galleryHandler.handleGalleryResult(result)
            }
    }

    private fun openImageOrPdfBottomSheet() {
        if (isTakePhotosAllowed) {
            val imageOrPdfBottomSheet = ImageOrPdfBottomSheet.getInstance()
            childFragmentManager.showBottomSheetFragment(
                bottomSheetFragment = imageOrPdfBottomSheet,
                tag = getString(R.string.select_image_or_pdf),
                bundle = Bundle(),
                configureBottomSheet = {
                    imageOrPdfBottomSheet.setClickListener(listener = this)
                })
        } else {
            alertDialog(
                title = getString(R.string.alert),
                message = getString(R.string.not_allow_take_image),
                icon = R.drawable.ic_warning
            ) {}
        }
    }

    private fun openGallery() {
        if (isGalleryPickerOpened) return
        isGalleryPickerOpened = true
        galleryHandler.launchPickVisualMedia(
            galleryLauncher = galleryLauncher
        )
    }

    override fun selectedOption(isImage: Boolean) {
        if (isImage) {
            openGallery()
        } else {
            galleryHandler.launchPhotoPicker(
                galleryLauncher = pdfLauncher,
                intentType = "application/pdf",
                mimeType = arrayOf("application/pdf"),
                multiFileEnable = false
            )
        }
    }
}