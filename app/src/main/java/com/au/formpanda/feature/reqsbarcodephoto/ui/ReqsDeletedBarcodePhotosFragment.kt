/*
 * Copyright (c) 2023 Qasim Abbasi
 */

package com.au.formpanda.feature.reqsbarcodephoto.ui

import android.os.Build
import android.view.View
import androidx.annotation.RequiresApi
import androidx.fragment.app.viewModels
import androidx.lifecycle.lifecycleScope
import androidx.lifecycle.viewModelScope
import androidx.swiperefreshlayout.widget.SwipeRefreshLayout
import com.au.formpanda.R
import com.au.formpanda.base.BaseFragment
import com.au.formpanda.common.FetchState
import com.au.formpanda.databinding.FragmentReqsDeletedBarcodePhotosBinding
import com.au.formpanda.dialog.ImageViewerDialog
import com.au.formpanda.extensions.getUpdatedLocation
import com.au.formpanda.extensions.gone
import com.au.formpanda.extensions.observe
import com.au.formpanda.extensions.safeCast
import com.au.formpanda.extensions.safeUnwrap
import com.au.formpanda.extensions.setSafeText
import com.au.formpanda.extensions.visible
import com.au.formpanda.feature.reqsbarcodephoto.ui.adapter.ReqsBarcodePhotoAdapter
import com.au.formpanda.feature.requirements.presentation.ReqsViewModel
import com.au.formpanda.feature.requirements.presentation.model.CheckListPhoto
import com.au.formpanda.feature.requirements.presentation.model.ChecklistPhotosResponse
import com.au.formpanda.interfaces.ChecklistItemCheckListener
import com.au.formpanda.interfaces.ChecklistPhotoClickListener
import com.au.formpanda.interfaces.OnClickListener
import com.au.formpanda.utils.Keys
import com.au.formpanda.utils.Utils.isConnectionOn
import dagger.hilt.android.AndroidEntryPoint
import kotlinx.coroutines.launch

@AndroidEntryPoint
class ReqsDeletedBarcodePhotosFragment :
    BaseFragment<FragmentReqsDeletedBarcodePhotosBinding>(R.layout.fragment_reqs_deleted_barcode_photos),
    OnClickListener, ChecklistItemCheckListener, ChecklistPhotoClickListener,
    SwipeRefreshLayout.OnRefreshListener {

    private lateinit var barcodeAdapter: ReqsBarcodePhotoAdapter
    private var itemName = ""
    private var isAllowFromGallery = false
    private var requiredUploadCount = 0
    private var jobChecklistTemplateItemID = 0
    private var jobId = 0
    private var classTypeId = 0
    private var performedById = 0
    private var isItemChecked = false
    private var checkListPhotos: ArrayList<CheckListPhoto>? = arrayListOf()
    private val reqsViewModel: ReqsViewModel by viewModels()
    private val selectedPhotosList: ArrayList<String> = arrayListOf()
    private var isUpdatingSelectAll = false
    private var visitId = 0
    private var latitude = 0.0
    private var longitude = 0.0
    private var isDeletedReq: Boolean = false

    override fun init() = Unit

    override fun onBind() {
        val listener = this
        startShimmer()
        getArgument()
        lifecycleScope.launch(reqsViewModel.coroutineContextProvider.io) {
            performedById = reqsViewModel.getUserId()
            fetchData()
        }
        binding?.apply {
            barcodePhotoAdapter = barcodeAdapter
            barcodeRecyclerView.setHasFixedSize(true)
            clickListener = listener
            onclickItem = listener
            barcodeSwipeRefresh.setOnRefreshListener(listener)
        }
    }

    private fun getArgument() {
        barcodeAdapter = ReqsBarcodePhotoAdapter(
            checklistItemCheckListener = this,
            checklistPhotoClickListener = this
        )
        jobId = requireArguments().getInt(Keys.JOB_ID).safeUnwrap()
        isAllowFromGallery = requireArguments().getBoolean(Keys.IS_ALLOW_GALLERY)
        jobChecklistTemplateItemID = requireArguments().getInt(Keys.TEMPLATE_ITEM_ID).safeUnwrap()
        itemName = requireArguments().getString(Keys.ITEM_NAME).safeUnwrap()
        visitId = requireArguments().getInt(Keys.JOB_VISIT_ID).safeUnwrap()
        classTypeId = requireArguments().getInt(Keys.CLASS_TYPE_ID).safeUnwrap()
        requiredUploadCount = requireArguments().getInt(Keys.REQUIRED_ITEM_COUNT)
        isDeletedReq = requireArguments().getBoolean(Keys.IS_DELETED_REQ).safeUnwrap()
    }

    override fun setupObservers() {
        observe(reqsViewModel.localDeletedPhotosResponseState, ::getDeletedPhotosResponse)
    }

    private fun fetchData() {
        reqsViewModel.getLocalDeletedPhotos(
            viewModelScope = reqsViewModel.viewModelScope,
            jobId = jobId,
            templateId = jobChecklistTemplateItemID,
            performedBy = performedById,
            classTypeId = classTypeId.safeUnwrap()
        )
    }

    private fun startLocationUpdates() {
        requireContext().getUpdatedLocation(onLocationSuccess = { location ->
            this.latitude = location.latitude
            this.longitude = location.longitude
        }, onLocationFailed = {})
    }

    override fun onResume() {
        super.onResume()
        startLocationUpdates()
        if (!isAutoTimeEnabled(context = requireContext())) {
            showAutoTimeAlert()
        }
    }

    private fun setViewsVisibility(isVisible: Boolean) {
        binding?.apply {
            when (isVisible) {
                true -> {
                    barcodeRecyclerView.visible()
                    layoutEmpty.root.gone()
                }

                false -> {
                    barcodeRecyclerView.gone()
                    layoutEmpty.root.visible()
                    layoutEmpty.tvEmpty.setSafeText(getString(R.string.nothing_to_display))
                    layoutEmpty.tvStartUpload.setSafeText(getString(R.string.please_scan_barcode_to_be_display_here))
                }
            }
        }
    }

    private fun getDeletedPhotosResponse(fetchState: FetchState) {
        when (fetchState) {
            is FetchState.Success<*> -> {
                stopShimmer()
                stopLoader()
                fetchState.data?.let { data ->
                    val response = data.safeCast<ChecklistPhotosResponse>()
                    if (response != null) {
                        val checklistPhotosList = response.jobChecklistPhotosResponse
                        checkListPhotos = checklistPhotosList?.filter { it.isDeleted }
                            .safeCast<ArrayList<CheckListPhoto>>()
                        setAdapter()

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

    private fun setAdapter() {
        if (checkListPhotos?.size.safeUnwrap() > 0) {
            setViewsVisibility(isVisible = true)
            checkListPhotos?.let { barcodeAdapter.setItems(it) }
            binding?.barcodeRecyclerView?.scrollToPosition(0)
        } else {
            setViewsVisibility(isVisible = false)
        }
    }

    @RequiresApi(Build.VERSION_CODES.Q)
    override fun onClick(view: View) {
        when (view.id) {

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
        if (isConnectionOn(
                context = requireContext()
            )
        ) {
            fetchData()
        }
    }

}