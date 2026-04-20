/*
 * Copyright (c) 2023 Qasim Abbasi
 */

package com.au.formpanda.feature.reqsbarcode.ui

import android.content.Intent
import android.view.View
import androidx.activity.OnBackPressedCallback
import androidx.fragment.app.viewModels
import androidx.lifecycle.lifecycleScope
import androidx.lifecycle.viewModelScope
import androidx.navigation.fragment.findNavController
import androidx.swiperefreshlayout.widget.SwipeRefreshLayout
import com.au.formpanda.R
import com.au.formpanda.base.BaseFragment
import com.au.formpanda.common.FetchState
import com.au.formpanda.databinding.FragmentReqsBarcodeBinding
import com.au.formpanda.extensions.delayOnLifecycle
import com.au.formpanda.extensions.gone
import com.au.formpanda.extensions.isClickAllowed
import com.au.formpanda.extensions.isLocationEnabled
import com.au.formpanda.extensions.observe
import com.au.formpanda.extensions.safeCast
import com.au.formpanda.extensions.safeUnwrap
import com.au.formpanda.extensions.setSafeText
import com.au.formpanda.extensions.setupOnBackPressedCallback
import com.au.formpanda.extensions.shareTexts
import com.au.formpanda.extensions.showConfirmationAlertDialog
import com.au.formpanda.extensions.visible
import com.au.formpanda.feature.reqsbarcode.ui.adapter.ReqsBarcodeAdapter
import com.au.formpanda.feature.requirements.presentation.ReqsViewModel
import com.au.formpanda.feature.requirements.presentation.model.CheckListPhoto
import com.au.formpanda.feature.requirements.presentation.model.ChecklistPhotosResponse
import com.au.formpanda.feature.scanner.ui.ScannerActivity
import com.au.formpanda.interfaces.ChecklistItemCheckListener
import com.au.formpanda.interfaces.OnClickListener
import com.au.formpanda.interfaces.ServiceCallback
import com.au.formpanda.utils.Keys
import com.au.formpanda.utils.Utils
import com.au.formpanda.utils.Utils.isConnectionOn
import com.au.formpanda.utils.enums.AllowJobSubmissionStages
import com.google.android.gms.location.FusedLocationProviderClient
import com.google.android.gms.location.LocationServices
import dagger.hilt.android.AndroidEntryPoint
import kotlinx.coroutines.launch

@AndroidEntryPoint
class ReqsBarcodeFragment :
    BaseFragment<FragmentReqsBarcodeBinding>(R.layout.fragment_reqs_barcode), OnClickListener,
    ChecklistItemCheckListener, SwipeRefreshLayout.OnRefreshListener {

    private lateinit var serialAdapter: ReqsBarcodeAdapter
    private var itemName = ""
    private var onBackPressedCallback: OnBackPressedCallback? = null
    private var jobChecklistTemplateItemID = 0
    private var jobId = 0
    private var classTypeId = 0
    private var checkListPhotos: ArrayList<CheckListPhoto>? = arrayListOf()
    private lateinit var fusedLocationProviderClient: FusedLocationProviderClient
    private val requirementsViewModel: ReqsViewModel by viewModels()
    private val selectedPhotosList: ArrayList<String> = arrayListOf()
    private val shareImageList: ArrayList<String> = arrayListOf()
    private var isItemChecked = false
    private var jobVisitId: Int = 0
    private var requiredUploadCount = 0
    private var isUpdatingSelectAll = false
    private var isScanBarcodeAllowed = false
    private var userId = 0
    private var resolution: Int? = 0
    override fun init() {
        fusedLocationProviderClient =
            LocationServices.getFusedLocationProviderClient(requireContext())
        serialAdapter = ReqsBarcodeAdapter(checklistItemCheckListener = this)
        backPress()
    }

    override fun onBind() {
        val listener = this
        startShimmer()
        getArgument()
        getJobStage(jobId = jobId)
        binding?.apply {
            layoutHeader.tvWelcome.setSafeText(itemName)
            clickListener = listener
            layoutHeader.clickListener = listener
            serialSwipeRefresh.setOnRefreshListener(listener)
            layoutOptions.itemClick = listener
            layoutOptions.imgZip.gone()
            layoutOptions.tvZip.gone()
            adapterBarcode = serialAdapter
            selectAll.buttonTintList = null
            onclickItem = listener

            selectAll.setOnCheckedChangeListener { _, isChecked ->
                if (isUpdatingSelectAll) return@setOnCheckedChangeListener
                selectedPhotosList.clear()
                if (isChecked) {
                    checkListPhotos?.forEach { item ->
                        selectedPhotosList.add(item.identifier.safeUnwrap())
                    }
                }
                optionButtons(isVisible = isChecked)
                serialAdapter.selectAll(isAllSelected = isChecked)
            }
        }
        lifecycleScope.launch(requirementsViewModel.coroutineContextProvider.io) {
            userId = requirementsViewModel.getUserId()
            fetchData(isRefresh = false)
        }
    }

    private fun getJobStage(jobId: Int) {
        requirementsViewModel.getJobStage(
            viewModelScope = requirementsViewModel.viewModelScope, jobId = jobId
        )
    }

    override fun setupObservers() {
        observe(
            singleLiveEvent = requirementsViewModel.checkListItemsResponseState,
            action = ::checkListItemsResponse
        )
        observe(
            singleLiveEvent = requirementsViewModel.jobStageResponseState,
            action = ::jobStagesResponse
        )
    }

    private fun jobStagesResponse(fetchState: FetchState) {
        when (fetchState) {
            is FetchState.Success<*> -> {
                val stages = fetchState.data as? Int
                isScanBarcodeAllowed = AllowJobSubmissionStages.entries.any { it.stages == stages }
            }

            is FetchState.Failure -> Unit
            is FetchState.Loading -> Unit
        }
    }

    private fun getArgument() {
        jobId = requireArguments().getInt(Keys.JOB_ID).safeUnwrap()
        jobVisitId = requireArguments().getInt(Keys.JOB_VISIT_ID).safeUnwrap()
        jobChecklistTemplateItemID = requireArguments().getInt(Keys.TEMPLATE_ITEM_ID).safeUnwrap()
        itemName = requireArguments().getString(Keys.ITEM_NAME).safeUnwrap()
        classTypeId = requireArguments().getInt(Keys.CLASS_TYPE_ID).safeUnwrap()
        resolution = requireArguments().getInt(Keys.RESOLUTION).safeUnwrap()
        requiredUploadCount = requireArguments().getInt(Keys.REQUIRED_ITEM_COUNT)
    }

    private fun checkListItemsResponse(fetchState: FetchState) {
        when (fetchState) {
            is FetchState.Success<*> -> {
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
                        hideProgressBar()
                    }
                }
            }

            is FetchState.Failure -> {
                hideProgressBar()
                stopLoader()
                stopShimmer()
                setAdapter()
            }

            is FetchState.Loading -> Unit
        }
    }

    private fun fetchData(isRefresh: Boolean) {
        requirementsViewModel.getPhotos(
            viewModelScope = requirementsViewModel.viewModelScope,
            jobId = jobId,
            templateId = jobChecklistTemplateItemID,
            performedBy = userId,
            isRefresh = isRefresh,
            classTypeId = classTypeId.safeUnwrap()
        )
    }

    override fun onDestroyView() {
        super.onDestroyView()
        hideProgressBar()
    }

    private fun setAdapter() {
        if (checkListPhotos?.size.safeUnwrap() > 0) {
            setViewsVisibility(isVisible = true)
            val filteredItems = checkListPhotos?.filter { item ->
                item.scannedCode.safeUnwrap().isNotEmpty()
            }
            serialAdapter.setItems(filteredItems.safeUnwrap())
            binding?.barcodeRecyclerView?.scrollToPosition(0)

        } else {
            setViewsVisibility(isVisible = false)
        }
    }

    private fun clearDeleteList() {
        isItemChecked = false
        optionButtons(isVisible = false)
        selectedPhotosList.clear()
        updateSelectAllCheckbox()
    }

    private fun selectAllOption() {
        if (selectedPhotosList.isNotEmpty()) {
            optionButtons(isVisible = true)
        } else {
            optionButtons(isVisible = false)
        }
    }

    private fun updateUploadedCount(checkListPhoto: ArrayList<CheckListPhoto>) {
        requirementsViewModel.updateUploadedCount(
            viewModelScope = requirementsViewModel.viewModelScope,
            jobId = jobId,
            jobChecklistTemplateItemID = jobChecklistTemplateItemID,
            uploadedCount = checkListPhoto.size
        )
        setIsChecked(itemSize = checkListPhoto.size)

    }

    private fun setIsChecked(itemSize: Int) {
        if (itemSize >= requiredUploadCount) {
            requirementsViewModel.updateIsCheckedStatus(
                viewModelScope = requirementsViewModel.viewModelScope,
                jobId = jobId.safeUnwrap(),
                jobChecklistTemplateItemID = jobChecklistTemplateItemID,
                isChecked = true
            )
        } else {
            requirementsViewModel.updateIsCheckedStatus(
                viewModelScope = requirementsViewModel.viewModelScope,
                jobId = jobId.safeUnwrap(),
                jobChecklistTemplateItemID = jobChecklistTemplateItemID,
                isChecked = false
            )
        }
    }

    private fun updateSelectAllCheckbox() {
        isUpdatingSelectAll = true
        binding?.selectAll?.isChecked = selectedPhotosList.size == checkListPhotos?.size
        isUpdatingSelectAll = false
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
                    layoutEmpty.tvEmpty.setSafeText(getString(R.string.no_Serial_found))
                    layoutEmpty.tvStartUpload.setSafeText(getString(R.string.please_scan_barcode_to_be_display_here))
                }
            }
        }
    }

    override fun onResume() {
        super.onResume()
        if (!isAutoTimeEnabled(context = requireContext())) {
            showAutoTimeAlert()
        }
    }

    override fun onClick(view: View) {
        if (!isClickAllowed()) return
        when (view.id) {
            R.id.scanBarcode -> {
                handlePermissionRequest()
            }

            R.id.img_back -> {
                onBackPressedCallback?.handleOnBackPressed()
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
                            requirementsViewModel.updateIsDeletedStatusByIdentifier(
                                identifier = identifier, templateId = jobChecklistTemplateItemID
                            )
                        }
                        delayOnLifecycle(
                            delayInMs = 1500L,
                            coroutineContext = requirementsViewModel.coroutineContextProvider.main,
                            block = {
                                selectedPhotosList.forEach { identifier ->
                                    requirementsViewModel.getActivePhotos(
                                        viewModelScope = requirementsViewModel.viewModelScope,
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

            R.id.img_share -> {
                shareImageList.clear()
                for (identifier in selectedPhotosList) {
                    val photo = checkListPhotos?.find { it.identifier == identifier }
                    photo?.let {
                        shareImageList.add(it.photoURL.safeUnwrap())
                    }
                }
                requireContext().shareTexts(urls = shareImageList)
            }

        }
    }

    private fun startScannerActivity() {
        val intent = Intent(requireContext(), ScannerActivity::class.java)
        intent.apply {
            putExtra(Keys.JOB_ID, jobId)
            putExtra(Keys.TEMPLATE_ITEM_ID, jobChecklistTemplateItemID)
            putExtra(Keys.CLASS_TYPE_ID, classTypeId)
            putExtra(Keys.RESOLUTION, resolution)
        }
        startActivity(intent)

    }

    private fun serviceCallback(): ServiceCallback? {
        return activity as? ServiceCallback
    }

    private fun handlePermissionRequest() {
        if (isScanBarcodeAllowed) {
            if (Utils.checkCameraStorageAndLocationPermission(requireContext())) {
                if (requireContext().isLocationEnabled().safeUnwrap()) {
                    showBarcodeDialog(context = requireContext(), onOkClickListener = {
                        startScannerActivity()
                    })
                } else {
                    showLocationDisabledDialog(context = requireContext())
                }

            } else {
                requestPermissions()
            }
        } else {
            alertDialog(
                title = getString(R.string.alert),
                message = getString(R.string.scan_not_allow_take_image),
                icon = R.drawable.ic_warning
            ) {}
        }
    }

    private fun backPress() {
        onBackPressedCallback = setupOnBackPressedCallback {
            findNavController().popBackStack()
        }
    }

    override fun onItemCheck(position: Int, isChecked: Boolean) {
        isItemChecked = isChecked
        checkListPhotos?.get(position)?.isSelected = isItemChecked
        val identifier = checkListPhotos?.get(position)?.identifier.safeUnwrap()

        if (isChecked) {
            if (selectedPhotosList.contains(identifier).safeUnwrap().not()) {
                selectedPhotosList.add(identifier)
            }

        } else {
            selectedPhotosList.remove(identifier)

        }
        updateSelectAllCheckbox()
        selectAllOption()
    }

    private fun stopLoader() {
        binding?.apply {
            serialSwipeRefresh.isRefreshing = false
        }
    }

    override fun onRefresh() {
        if (isConnectionOn(
                context = requireContext()
            )
        ) {
            fetchData(isRefresh = true)
        }
    }

}