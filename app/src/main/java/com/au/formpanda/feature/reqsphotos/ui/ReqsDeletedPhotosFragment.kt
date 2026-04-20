package com.au.formpanda.feature.reqsphotos.ui

import android.content.Intent
import android.os.Build
import android.view.View
import androidx.annotation.RequiresApi
import androidx.core.content.FileProvider
import androidx.core.net.toUri
import androidx.core.view.isVisible
import androidx.fragment.app.viewModels
import androidx.lifecycle.lifecycleScope
import androidx.lifecycle.viewModelScope
import androidx.swiperefreshlayout.widget.SwipeRefreshLayout
import com.au.formpanda.R
import com.au.formpanda.base.BaseFragment
import com.au.formpanda.common.FetchState
import com.au.formpanda.databinding.FragmentReqsDeletedPhotosBinding
import com.au.formpanda.dialog.ImageViewerDialog
import com.au.formpanda.extensions.getAndroidId
import com.au.formpanda.extensions.gone
import com.au.formpanda.extensions.isBase64Image
import com.au.formpanda.extensions.isClickAllowed
import com.au.formpanda.extensions.isHttpUrl
import com.au.formpanda.extensions.observe
import com.au.formpanda.extensions.safeCast
import com.au.formpanda.extensions.safeUnwrap
import com.au.formpanda.extensions.setSafeText
import com.au.formpanda.extensions.showToast
import com.au.formpanda.extensions.visible
import com.au.formpanda.extensions.withInternetCheck
import com.au.formpanda.feature.reqsphotos.ui.adapter.ReqsPhotosAdapter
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
import java.io.File

@AndroidEntryPoint
class ReqsDeletedPhotosFragment :
    BaseFragment<FragmentReqsDeletedPhotosBinding>(R.layout.fragment_reqs_deleted_photos),
    OnClickListener, ChecklistItemCheckListener,
    ChecklistPhotoClickListener, SwipeRefreshLayout.OnRefreshListener {

    private val reqsViewModel: ReqsViewModel by viewModels()
    private lateinit var checklistPhotosAdapter: ReqsPhotosAdapter
    private var jobChecklistTemplateItemID = 0
    private var jobId = 0
    private var classTypeId = 0
    private var itemName = ""
    private var checkListPhotos: ArrayList<CheckListPhoto>? = arrayListOf()
    private val selectedPhotosList: ArrayList<String> = arrayListOf()
    private var performedById = 0
    private var deviceId = ""
    private var jobVisitId: Int = 0
    private var isItemChecked = false
    private var isDeletedReq: Boolean = false

    override fun init() {
        getArgument()
        checklistPhotosAdapter = ReqsPhotosAdapter(
            checklistItemCheckListener = this, checklistPhotoClickListener = this
        )
    }

    override fun onResume() {
        super.onResume()
        if (!isAutoTimeEnabled(context = requireContext())) {
            showAutoTimeAlert()
        }
    }

    private fun getArgument() {
        jobId = requireArguments().getInt(Keys.JOB_ID).safeUnwrap()
        jobVisitId = requireArguments().getInt(Keys.JOB_VISIT_ID).safeUnwrap()
        jobChecklistTemplateItemID = requireArguments().getInt(Keys.TEMPLATE_ITEM_ID).safeUnwrap()
        itemName = requireArguments().getString(Keys.ITEM_NAME).safeUnwrap()
        classTypeId = requireArguments().getInt(Keys.CLASS_TYPE_ID).safeUnwrap()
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

    @RequiresApi(Build.VERSION_CODES.TIRAMISU)
    override fun onBind() {

        val listener = this
        deviceId = requireContext().getAndroidId()
        startShimmer()
        getJobStage(jobId = jobId)

        binding?.apply {
            photosAdapter = checklistPhotosAdapter
            photosSwipeRefresh.setOnRefreshListener(listener)
            clickListener = listener
        }
        lifecycleScope.launch(reqsViewModel.coroutineContextProvider.io) {
            performedById = reqsViewModel.getUserId()
            fetchData()
        }
    }

    @RequiresApi(Build.VERSION_CODES.O)
    override fun setupObservers() {
        observe(reqsViewModel.localDeletedPhotosResponseState, ::getPhotosResponse)
    }

    private fun getJobStage(jobId: Int) {
        reqsViewModel.getJobStage(viewModelScope = reqsViewModel.viewModelScope, jobId = jobId)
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

    private fun setViewsVisibility(isVisible: Boolean) {
        binding?.apply {
            setViewsVisibility(
                isVisible = isVisible,
                visibleViews = listOf(photosRecyclerView),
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

    private fun getPhotosResponse(fetchState: FetchState) {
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
                stopLoader()
                setAdapter()
                stopShimmer()
                hideProgressBar()
            }

            is FetchState.Loading -> Unit
        }
    }

    @RequiresApi(Build.VERSION_CODES.Q)
    override fun onClick(view: View) {
        if (!isClickAllowed()) return
        when (view.id) {
            R.id.bottomLayout -> Unit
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
            fileData.isBase64Image() ||
                    (fileData.isHttpUrl() && !fileData.endsWith(".pdf", true)) -> {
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
                    } catch (e: Exception) {
                        context.showToast(getString(R.string.no_app_available_to_open_pdf))
                    }
                }
            }

            fileData.endsWith(".pdf", true) -> {
                val file = File(fileData)
                if (file.exists()) {
                    val uri = FileProvider.getUriForFile(
                        context,
                        "${context.packageName}.fileprovider",
                        file
                    )
                    val intent = Intent(Intent.ACTION_VIEW).apply {
                        setDataAndType(uri, "application/pdf")
                        addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
                        addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP or Intent.FLAG_ACTIVITY_NEW_TASK)
                    }
                    try {
                        context.startActivity(intent)
                    } catch (e: Exception) {
                        context.showToast(getString(R.string.unable_to_open_local_pdf_no_viewer_app_found))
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
        if (isConnectionOn(
                context = requireContext()
            )
        ) {
            fetchData()
        }
    }

    private fun stopLoader() {
        binding?.apply {
            photosSwipeRefresh.isRefreshing = false
        }
    }

}