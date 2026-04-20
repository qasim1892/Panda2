/*
 * Copyright (c) 2023 Qasim Abbasi
 */

package com.au.formpanda.feature.reqsbarcodephoto.ui

import android.content.Context
import android.content.Intent
import android.location.Location
import android.net.Uri
import android.os.Bundle
import android.view.View
import androidx.activity.result.ActivityResult
import androidx.activity.result.ActivityResultLauncher
import androidx.activity.result.contract.ActivityResultContracts
import androidx.fragment.app.viewModels
import androidx.lifecycle.lifecycleScope
import androidx.lifecycle.viewModelScope
import androidx.swiperefreshlayout.widget.SwipeRefreshLayout
import com.au.formpanda.R
import com.au.formpanda.base.BaseFragment
import com.au.formpanda.common.FetchState
import com.au.formpanda.common.GalleryHandler
import com.au.formpanda.databinding.FragmentReqsActiveBarcodePhotosBinding
import com.au.formpanda.dialog.BarcodeDialogFragment
import com.au.formpanda.dialog.ImageViewerDialog
import com.au.formpanda.extensions.bitmapToBase64
import com.au.formpanda.extensions.delayOnLifecycle
import com.au.formpanda.extensions.ensureHighAccuracyLocation
import com.au.formpanda.extensions.filepathToBitmap
import com.au.formpanda.extensions.getCurrentDateTime
import com.au.formpanda.extensions.getFileFromUri
import com.au.formpanda.extensions.getUpdatedLocation
import com.au.formpanda.extensions.gone
import com.au.formpanda.extensions.identifier
import com.au.formpanda.extensions.ignoreCase
import com.au.formpanda.extensions.isInvalidBase64
import com.au.formpanda.extensions.isLocationEnabled
import com.au.formpanda.extensions.isLocationEnabledWithHighAccuracy
import com.au.formpanda.extensions.logCrashlytics
import com.au.formpanda.extensions.observe
import com.au.formpanda.extensions.safeCast
import com.au.formpanda.extensions.safeToString
import com.au.formpanda.extensions.safeUnwrap
import com.au.formpanda.extensions.setSafeText
import com.au.formpanda.extensions.setVisible
import com.au.formpanda.extensions.shareTexts
import com.au.formpanda.extensions.showConfirmationAlertDialog
import com.au.formpanda.extensions.showToast
import com.au.formpanda.extensions.splitBase64IntoParts
import com.au.formpanda.extensions.visible
import com.au.formpanda.feature.reqsbarcodephoto.ui.adapter.ReqsBarcodePhotoAdapter
import com.au.formpanda.feature.requirements.presentation.ReqsViewModel
import com.au.formpanda.feature.requirements.presentation.model.CheckListPhoto
import com.au.formpanda.feature.requirements.presentation.model.ChecklistPhotosResponse
import com.au.formpanda.feature.scanner.ui.ScannerActivity
import com.au.formpanda.interfaces.ChecklistItemCheckListener
import com.au.formpanda.interfaces.ChecklistPhotoClickListener
import com.au.formpanda.interfaces.ManuallyEnterBarcodeDialogInterface
import com.au.formpanda.interfaces.OnClickListener
import com.au.formpanda.interfaces.ServiceCallback
import com.au.formpanda.utils.Keys
import com.au.formpanda.utils.Keys.SCAN_BARCODE
import com.au.formpanda.utils.Keys.SCAN_IMAGE
import com.au.formpanda.utils.Utils
import com.au.formpanda.utils.Utils.JPEG_IMAGE
import com.au.formpanda.utils.Utils.isConnectionOn
import com.au.formpanda.utils.enums.AllowJobSubmissionStages
import com.au.formpanda.utils.enums.UploadPhotoType
import dagger.hilt.android.AndroidEntryPoint
import kotlinx.coroutines.launch
import java.lang.System.currentTimeMillis
import java.util.Random

@AndroidEntryPoint
class ReqsActiveBarcodePhotosFragment :
    BaseFragment<FragmentReqsActiveBarcodePhotosBinding>(R.layout.fragment_reqs_active_barcode_photos),
    OnClickListener, ChecklistItemCheckListener, ChecklistPhotoClickListener,
    SwipeRefreshLayout.OnRefreshListener, GalleryHandler.GalleryResultListener,
    ManuallyEnterBarcodeDialogInterface {

    private lateinit var barcodeAdapter: ReqsBarcodePhotoAdapter
    private lateinit var galleryHandler: GalleryHandler
    private lateinit var galleryLauncher: ActivityResultLauncher<Intent>
    private var scannerLauncher: ActivityResultLauncher<Intent>? = null
    private var itemName = ""
    private var isAllowFromGallery = false
    private var requiredUploadCount = 0
    private var totalPhotoCount: Int? = 0
    private var jobChecklistTemplateItemID = 0
    private var jobId = 0
    private var classTypeId = 0
    private var performedById = 0
    private var isItemChecked = false
    private var isScanner = false
    private var checkListPhotos: ArrayList<CheckListPhoto>? = arrayListOf()
    private val reqsViewModel: ReqsViewModel by viewModels()
    private val selectedPhotosList: ArrayList<String> = arrayListOf()
    private val shareImageList: ArrayList<String> = arrayListOf()
    private var isScanBarcodeAllowed = false
    private var isUpdatingSelectAll = false
    private var visitId = 0
    private var location: Location? = null
    private var imageResolution = 0

    override fun init() {
        setupGalleryHandler()
        barcodeAdapter = ReqsBarcodePhotoAdapter(
            checklistItemCheckListener = this, checklistPhotoClickListener = this
        )
    }

    override fun onBind() {
        val listener = this
        startShimmer()
        getArgument()
        getJobStage(jobId = jobId)
        binding?.apply {
            barcodePhotoAdapter = barcodeAdapter
            barcodeRecyclerView.setHasFixedSize(true)
            selectAll.buttonTintList = null
            clickListener = listener
            layoutOptions.itemClick = listener
            onclickItem = listener
            barcodeSwipeRefresh.setOnRefreshListener(listener)
            selectAll.setOnCheckedChangeListener { _, isChecked ->
                if (isUpdatingSelectAll) return@setOnCheckedChangeListener
                selectedPhotosList.clear()
                if (isChecked) {
                    checkListPhotos?.forEach { item ->
                        selectedPhotosList.add(item.identifier.safeUnwrap())
                    }
                }
                optionButtons(isVisible = isChecked)
                barcodeAdapter.selectAll(isAllSelected = isChecked)
            }
        }
    }

    private fun getArgument() {
        jobId = requireArguments().getInt(Keys.JOB_ID).safeUnwrap()
        isAllowFromGallery = requireArguments().getBoolean(Keys.IS_ALLOW_GALLERY)
        jobChecklistTemplateItemID = requireArguments().getInt(Keys.TEMPLATE_ITEM_ID).safeUnwrap()
        itemName = requireArguments().getString(Keys.ITEM_NAME).safeUnwrap()
        visitId = requireArguments().getInt(Keys.JOB_VISIT_ID).safeUnwrap()
        classTypeId = requireArguments().getInt(Keys.CLASS_TYPE_ID).safeUnwrap()
        requiredUploadCount = requireArguments().getInt(Keys.REQUIRED_ITEM_COUNT)
        imageResolution = requireArguments().getInt(Keys.RESOLUTION)
        pickFromGallery(isAllowFromGallery = isAllowFromGallery)

    }

    override fun setupObservers() {
        observe(reqsViewModel.checkListItemsResponseState, ::checkListItemsResponseState)
        observe(reqsViewModel.jobStageResponseState, ::jobStagesResponse)
    }

    private fun pickFromGallery(isAllowFromGallery: Boolean) {
        binding?.apply {
            btnGallery.setVisible(isAllowFromGallery)
            tvGallery.setVisible(isAllowFromGallery)
        }
    }

    private fun setupGalleryHandler() {
        galleryHandler = GalleryHandler(listener = this)
        galleryLauncher =
            registerForActivityResult(ActivityResultContracts.StartActivityForResult()) { result ->
                galleryHandler.handleGalleryResult(result)
            }

    }

    override fun onGalleryResult(uri: List<Uri>?) {
        if (!uri.isNullOrEmpty()) {
            val barcodeImage = requireContext().getFileFromUri(uri = uri.first())
            val bundle = Bundle().apply {
                putString(SCAN_BARCODE, "")
                putString(SCAN_IMAGE, barcodeImage?.absolutePath.safeUnwrap())
                putBoolean(Keys.IS_UPLOAD_GALLERY, true)
            }
            val dialog = BarcodeDialogFragment()
            dialog.setClickListener(this)
            dialog.arguments = bundle
            dialog.show(
                parentFragmentManager, BarcodeDialogFragment::class.java.simpleName
            )
        }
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

    private fun getJobStage(jobId: Int) {
        reqsViewModel.getJobStage(viewModelScope = reqsViewModel.viewModelScope, jobId = jobId)
    }

    private fun handleDuplicateScannedCode() {
        hideProgressBar()
        alertDialog(
            title = getString(R.string.error),
            message = getString(R.string.scanned_code_already_exists)
        ) {
            //startScannerActivity()
        }

    }

    private fun getBarcodePhotos() {
        if (isConnectionOn(requireContext())) {
            fetchData(isRefresh = true)
        } else {
            fetchData(isRefresh = false)
        }
    }

    override fun onResume() {
        super.onResume()
        startLocationUpdates()
        lifecycleScope.launch(reqsViewModel.coroutineContextProvider.io) {
            performedById = reqsViewModel.getUserId()
            getBarcodePhotos()
        }
        if (!isAutoTimeEnabled(context = requireContext())) {
            showAutoTimeAlert()
        }
    }

    private fun handleInvalidBase64() {
        hideProgressBar()
        alertDialog(
            title = getString(R.string.error),
            message = getString(R.string.unable_to_scan_barcode)
        ) {

        }

    }

    private fun setViewsVisibility(isVisible: Boolean) {
        binding?.apply {
            when (isVisible) {
                true -> {
                    tvCheckbox.visible()
                    selectAll.visible()
                    barcodeRecyclerView.visible()
                    layoutEmpty.root.gone()
                }

                false -> {
                    tvCheckbox.gone()
                    selectAll.gone()
                    barcodeRecyclerView.gone()
                    layoutEmpty.root.visible()
                    layoutEmpty.tvEmpty.setSafeText(getString(R.string.nothing_to_display))
                    layoutEmpty.tvStartUpload.setSafeText(getString(R.string.please_scan_barcode_to_be_display_here))
                }
            }
        }
    }

    private fun jobStagesResponse(fetchState: FetchState) {
        when (fetchState) {
            is FetchState.Success<*> -> {
                val stages = fetchState.data.safeCast<Int>()
                isScanBarcodeAllowed = AllowJobSubmissionStages.entries.any { it.stages == stages }
            }

            is FetchState.Failure -> Unit

            is FetchState.Loading -> Unit
        }
    }

    private fun updateUploadedCount(checkListPhoto: ArrayList<CheckListPhoto>) {
        reqsViewModel.updateUploadedCount(
            viewModelScope = reqsViewModel.viewModelScope,
            jobId = jobId,
            jobChecklistTemplateItemID = jobChecklistTemplateItemID,
            uploadedCount = checkListPhoto.size
        )
        setIsChecked(itemSize = checkListPhoto.size)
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

    private fun checkListItemsResponseState(fetchState: FetchState) {
        when (fetchState) {
            is FetchState.Success<*> -> {
                stopShimmer()
                stopLoader()
                hideProgressBar()
                binding?.selectAll?.isChecked = false
                fetchState.data?.let { data ->
                    val response = data.safeCast<ChecklistPhotosResponse>()
                    if (response != null) {
                        val checklistPhotosList = response.jobChecklistPhotosResponse
                        checkListPhotos = checklistPhotosList?.filter { !it.isDeleted }
                            .safeCast<ArrayList<CheckListPhoto>>()
                        if (!checkListPhotos.isNullOrEmpty()) {
                            updateUploadedCount(checkListPhoto = checkListPhotos.safeUnwrap())
                        } else {
                            updateUploadedCount(checkListPhoto = arrayListOf())
                        }
                        setAdapter()
                        hideProgressBar()
                    }

                }
            }

            is FetchState.Failure -> {
                hideProgressBar()
                stopShimmer()
                stopLoader()
                setAdapter()
            }

            is FetchState.Loading -> Unit
        }
    }

    private fun stopLoader() {
        binding?.apply {
            barcodeSwipeRefresh.isRefreshing = false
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
            barcodeSwipeRefresh.gone()
        }
    }

    private fun stopShimmer() {
        binding?.apply {
            shimmerLayout.shimmerEffect.stopShimmer()
            shimmerLayout.shimmerEffect.gone()
            barcodeSwipeRefresh.visible()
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

    private fun setAdapter() {
        if (checkListPhotos?.size.safeUnwrap() > 0) {
            setViewsVisibility(isVisible = true)
            checkListPhotos?.let { barcodeAdapter.setItems(it) }
            binding?.barcodeRecyclerView?.scrollToPosition(0)
        } else {
            setViewsVisibility(isVisible = false)
        }
    }

    private fun startLocationUpdates() {
        requireContext().getUpdatedLocation(onLocationSuccess = { location ->
            this.location = location
        }, onLocationFailed = {})
    }

    override fun onClick(view: View) {
        when (view.id) {
            R.id.scanBarcode -> {
                handleButtonClick(isScanner = true)
            }

            R.id.btn_gallery -> {
                handleButtonClick(isScanner = false)
            }

            R.id.img_delete -> {
                requireContext().showConfirmationAlertDialog(
                    title = getString(R.string.alert),
                    message = getString(R.string.are_you_sure_you_want_to_delete_selected_items),
                    icon = R.drawable.ic_alert,
                    positiveButtonText = getString(R.string.yes),
                    negativeButtonText = getString(R.string.no),
                    onPositiveClick = {
                        showProgressBar()
                        serviceCallback()?.shouldStartService(shouldStart = false)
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
                                serviceCallback()?.shouldStartService(shouldStart = true)
                                clearDeleteList()
                                hideProgressBar()
                            })
                    },
                    onNegativeClick = {})

            }

            R.id.bottomLayout -> Unit

            R.id.img_share -> {
                shareImageList.clear()
                for (identifier in selectedPhotosList) {
                    val photo = checkListPhotos?.find { item -> item.identifier == identifier }
                    photo?.let {
                        shareImageList.add(it.photoURL.safeUnwrap())
                    }
                }
                requireContext().shareTexts(urls = shareImageList)
            }
        }
    }

    private fun handleButtonClick(isScanner: Boolean) {
        this.isScanner = isScanner
        handlePermissionRequest()
    }

    private fun handlePermissionRequest() {
        if (isScanBarcodeAllowed) {
            if (isScanner) {
                if (Utils.checkCameraStorageAndLocationPermission(requireContext())) {
                    if (requireContext().isLocationEnabled().safeUnwrap()) {
                        lifecycleScope.launch(reqsViewModel.coroutineContextProvider.main) {
                            if (!requireContext().isLocationEnabledWithHighAccuracy()) {
                                requireActivity().ensureHighAccuracyLocation(
                                    onEnabled = {
                                        openScannerWithLocation()
                                    },

                                    onUnavailable = {
                                        requireContext().showToast(getString(R.string.high_accuracy_location_is_required))
                                    })

                            } else {
                                openScannerWithLocation()
                            }
                        }
                    } else {
                        showLocationDisabledDialog(context = requireContext())
                    }
                } else {
                    requestPermissions()
                }
            } else {
                galleryHandler.launchPhotoPicker(
                    galleryLauncher,
                    intentType = Keys.PICK_IMAGE,
                    mimeType = Keys.MIME_TYPE_IMAGE,
                    multiFileEnable = false
                )
            }
        } else {
            alertDialog(
                title = getString(R.string.alert),
                message = getString(R.string.scan_not_allow_take_image),
                icon = R.drawable.ic_warning
            ) {}
        }
    }

    private fun openScannerWithLocation() {
        showBarcodeDialog(context = requireContext(), onOkClickListener = {
            totalPhotoCount = checkListPhotos?.size.safeUnwrap()
            startScannerActivity()
        })

    }

    private fun startScannerActivity() {
        if (!isAdded || scannerLauncher == null) {
            return
        }

        val intent = Intent(requireContext(), ScannerActivity::class.java)
        intent.apply {
            putExtra(Keys.JOB_ID, jobId)
            putExtra(Keys.RESOLUTION, imageResolution)
            putExtra(Keys.TEMPLATE_ITEM_ID, jobChecklistTemplateItemID)
            putExtra(Keys.JOB_VISIT_ID, visitId)
            putExtra(Keys.CLASS_TYPE_ID, classTypeId)
            putExtra(Keys.REQUIRED_ITEM_COUNT, requiredUploadCount)
        }

        try {
            scannerLauncher?.launch(input = intent)
        } catch (ex: IllegalStateException) {
            logCrashlytics(
                throwable = ex,
                tag = "startScannerActivity",
                message = "Start scanner activity failed in ReqsActiveBarcodePhotosFragment:$jobId"
            )
        }
    }

    override fun onAttach(context: Context) {
        super.onAttach(context)
        scannerLauncher = registerForActivityResult(
            ActivityResultContracts.StartActivityForResult()
        ) { _: ActivityResult ->
            startShimmer()
            getBarcodePhotos()
        }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        reqsViewModel.cancelAllJobs()
        hideProgressBar()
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
        selectAllOption()
        updateSelectAllCheckbox()
    }

    private fun updateSelectAllCheckbox() {
        isUpdatingSelectAll = true
        binding?.selectAll?.isChecked = selectedPhotosList.size == checkListPhotos?.size
        isUpdatingSelectAll = false
    }

    private fun selectAllOption() {
        if (selectedPhotosList.isNotEmpty()) {
            optionButtons(isVisible = true)
        } else {
            optionButtons(isVisible = false)
        }
    }

    override fun onItemClick(photoUrl: String?) {
        imageViewerDialog(image = photoUrl.safeUnwrap())
    }

    private fun imageViewerDialog(image: String) {
        val customDialog = ImageViewerDialog(context = requireContext(), image = image)
        customDialog.setCloseButton {
            customDialog.hide()
        }
        customDialog.show()
    }

    override fun onRefresh() {
        getBarcodePhotos()
    }

    private fun serviceCallback(): ServiceCallback? {
        return activity as? ServiceCallback
    }

    override fun submitManually(barcodeText: String, barcodeImage: String) {
        val exists = checkListPhotos?.any {
            it.scannedCode?.ignoreCase() == barcodeText.ignoreCase().safeUnwrap()
        }
        if (exists.safeUnwrap()) {
            handleDuplicateScannedCode()
        } else {
            showProgressBar()
            val bitmapFile = barcodeImage.filepathToBitmap()
            val photoBase64 = bitmapFile?.bitmapToBase64(maxResolution = imageResolution)
            if (photoBase64.isInvalidBase64()) {
                handleInvalidBase64()
            } else {
                handleLocalSave(
                    photoBase64 = photoBase64,
                    barcode = barcodeText,
                    latitude = location?.latitude,
                    longitude = location?.longitude,
                    captureTime = currentTimeMillis().getCurrentDateTime(),
                    uploadTypeId = UploadPhotoType.GALLERY.intValue,
                    isOnlineCapture = isConnectionOn(context = requireContext()).safeUnwrap()
                )
            }

        }
    }

    private fun handleLocalSave(
        photoBase64: String?,
        barcode: String?,
        latitude: Double?,
        longitude: Double?,
        captureTime: String,
        uploadTypeId: Int,
        isOnlineCapture: Boolean
    ) {
        val (p1, p2, p3) = splitBase64IntoParts(base64 = photoBase64.safeUnwrap())
        reqsViewModel.savePhotoToLocal(
            CheckListPhoto(
                id = Random().nextInt().safeUnwrap(),
                fileExtension = JPEG_IMAGE,
                photoURL = null,
                photoBase64 = p1,
                photoBase64Part2 = p2,
                photoBase64Part3 = p3,
                scannedCode = barcode.safeUnwrap(),
                jobID = jobId,
                checklistClassTypeID = classTypeId,
                isSelected = false,
                isSync = false,
                jobChecklistTemplateItemID = jobChecklistTemplateItemID,
                createdOn = captureTime,
                latitude = latitude.safeUnwrap().safeToString(),
                longitude = longitude.safeUnwrap().safeToString(),
                createdByID = performedById,
                photoCaptureTime = captureTime,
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
}