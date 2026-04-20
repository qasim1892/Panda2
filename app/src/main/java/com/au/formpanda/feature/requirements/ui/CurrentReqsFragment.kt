/*
 * Copyright (c) Qasim Abbasi 2023.
 */

package com.au.formpanda.feature.requirements.ui


import android.os.Bundle
import android.util.Log
import android.view.View
import androidx.fragment.app.viewModels
import androidx.lifecycle.lifecycleScope
import androidx.lifecycle.viewModelScope
import androidx.navigation.fragment.findNavController
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.swiperefreshlayout.widget.SwipeRefreshLayout
import com.au.formpanda.R
import com.au.formpanda.base.BaseFragment
import com.au.formpanda.common.FetchState
import com.au.formpanda.databinding.FragmentCurrentReqsBinding
import com.au.formpanda.extensions.gone
import com.au.formpanda.extensions.isClickAllowed
import com.au.formpanda.extensions.observe
import com.au.formpanda.extensions.safeCast
import com.au.formpanda.extensions.safeUnwrap
import com.au.formpanda.extensions.setSafeText
import com.au.formpanda.extensions.setVisible
import com.au.formpanda.extensions.showConfirmationAlertDialog
import com.au.formpanda.extensions.stringToMilliseconds
import com.au.formpanda.extensions.visible
import com.au.formpanda.feature.requirements.presentation.ReqsViewModel
import com.au.formpanda.feature.requirements.presentation.model.ReqResponse
import com.au.formpanda.feature.requirements.presentation.model.SelfieTimes
import com.au.formpanda.feature.requirements.ui.adapter.ReqsAdapter
import com.au.formpanda.interfaces.IDisableInfoClickListener
import com.au.formpanda.interfaces.OnClickListener
import com.au.formpanda.interfaces.OnSelfieTimeUpdateListener
import com.au.formpanda.interfaces.ServiceCallback
import com.au.formpanda.utils.Keys
import com.au.formpanda.utils.Keys.REQUIRED_ITEM_COUNT
import com.au.formpanda.utils.Keys.REQ_SELFIE_ITEM
import com.au.formpanda.utils.Keys.REQ_SELFIE_TIME
import com.au.formpanda.utils.Keys.REQ_SELFIE_TYPE_ID
import com.au.formpanda.utils.Keys.SELFIE_TIME_INTERVAL
import com.au.formpanda.utils.Keys.SELFIE_TYPE_ID
import com.au.formpanda.utils.Keys.UPLOADED_ITEM_COUNT
import com.au.formpanda.utils.Utils
import com.au.formpanda.utils.Utils.isConnectionOn
import com.au.formpanda.utils.enums.AllowJobSubmissionStages
import com.au.formpanda.utils.enums.ChecklistKeys
import com.au.formpanda.utils.enums.JobStatusKeys
import com.au.formpanda.utils.enums.ReqSelfieKeys
import dagger.hilt.android.AndroidEntryPoint
import kotlinx.coroutines.async
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

/***
 * Current and deleted requirements fragment
 */
@AndroidEntryPoint
class CurrentReqsFragment :
    BaseFragment<FragmentCurrentReqsBinding>(R.layout.fragment_current_reqs), OnClickListener,
    OnSelfieTimeUpdateListener, SwipeRefreshLayout.OnRefreshListener, IDisableInfoClickListener {
    private val reqsViewModel: ReqsViewModel by viewModels()
    private var jobId = 0
    private var jobTypeId = 0
    private var jobVisitId = 0
    private var selfieTypeId = 0
    private var jobVisitStatusId: Int = 0
    private lateinit var adapter: ReqsAdapter
    private var firstSelfieTime: String? = null
    private var secondSelfieTime: String? = null
    private var isDeletedReq: Boolean = false
    private var jobStatusForLocalUpdate = ""
    private var timeIntervals: Long = 0L
    private var isFinalisedBtnShown: Boolean = false

    override fun init() = Unit

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        getArgument()
        fetchItems()
        getJobStage(jobId = jobId)
        val bundle = Bundle()
        adapter = ReqsAdapter(
            onSelfieTimeUpdateListener = this,
            iItemDisableInfoClickListener = this,
            itemClickListener = { checklistItem ->
                selfieTypeId = checklistItem.selfieTypeId.safeUnwrap()
                timeIntervals = checklistItem.timeIntervals.safeUnwrap()
                bundle.putString(Keys.ITEM_NAME, checklistItem.itemName)
                bundle.putInt(Keys.CLASS_TYPE_ID, checklistItem.checkListClassTypeID)
                bundle.putInt(Keys.RESOLUTION, checklistItem.resolution.safeUnwrap())
                bundle.putBoolean(Keys.IS_ALLOW_GALLERY, checklistItem.isAllowFromGallery)
                bundle.putInt(Keys.TEMPLATE_ITEM_ID, checklistItem.templateId)
                bundle.putInt(SELFIE_TYPE_ID, selfieTypeId)
                bundle.putInt(UPLOADED_ITEM_COUNT, checklistItem.itemCount.safeUnwrap())
                bundle.putInt(REQUIRED_ITEM_COUNT, checklistItem.requiredUploadCount.safeUnwrap())
                bundle.putLong(SELFIE_TIME_INTERVAL, timeIntervals)
                bundle.putInt(Keys.JOB_ID, jobId)
                bundle.putInt(Keys.JOB_TYPE_ID, jobTypeId)
                bundle.putInt(Keys.JOB_VISIT_ID, jobVisitId)
                navigateToDestination(
                    selfieTypeId = selfieTypeId,
                    checkListClassTypeID = checklistItem.checkListClassTypeID,
                    bundle = bundle
                )
            })
    }

    override fun onBind() {
        startShimmer()
        setUploadItemResult()
        binding?.apply {
            clickListener = this@CurrentReqsFragment
            requirementsSwipeRefresh.setOnRefreshListener(this@CurrentReqsFragment)
            rvChecklist.layoutManager =
                LinearLayoutManager(context, LinearLayoutManager.VERTICAL, false)
        }
    }

    private fun serviceCallback(): ServiceCallback? {
        return activity as? ServiceCallback
    }

    private fun getArgument() {
        jobId = requireArguments().getInt(Keys.JOB_ID).safeUnwrap()
        jobTypeId = requireArguments().getInt(Keys.JOB_TYPE_ID).safeUnwrap()
        jobVisitId = requireArguments().getInt(Keys.JOB_VISIT_ID).safeUnwrap()
        jobVisitStatusId = requireArguments().getInt(Keys.JOB_VISIT_STATUS_ID).safeUnwrap()
        isDeletedReq = requireArguments().getBoolean(Keys.IS_DELETED_REQ).safeUnwrap()
    }

    private fun getJobStage(jobId: Int) {
        reqsViewModel.getJobStage(
            viewModelScope = reqsViewModel.viewModelScope, jobId = jobId
        )
    }

    override fun setupObservers() {
        observe(reqsViewModel.checkListResponseState, ::checkListResponse)
        observe(reqsViewModel.jobStageResponseState, ::jobStagesResponse)
        observe(reqsViewModel.localSelfieTime, ::selfieTimeResponse)
        observe(reqsViewModel.selfieUpdateLiveData, ::selfieUpdateResponse)
    }

    private fun selfieUpdateResponse(fetchState: Pair<Int, String>) {
        if (fetchState.second.isNotEmpty()) {
            fetchData(isRefresh = false)
        }
    }

    private fun jobStagesResponse(fetchState: FetchState) {
        when (fetchState) {
            is FetchState.Success<*> -> {
                val stages = fetchState.data.safeCast<Int>()
                isFinalisedBtnShown =
                    ((jobVisitStatusId == JobStatusKeys.FINALISED.value || !AllowJobSubmissionStages.entries.any { it.stages == stages } || isDeletedReq).not())
                binding?.bottomLayout?.setVisible(isVisible = isFinalisedBtnShown)
            }

            is FetchState.Failure -> Unit
            is FetchState.Loading -> Unit
        }
    }

    private fun checkSelfieStatus(firstTime: String?, secondTime: String?) {
        adapter.setTimer(
            initialSelfieTime = firstTime?.stringToMilliseconds(pattern = Utils.INPUT_DATE_FORMAT)
                .safeUnwrap(),
            midSelfieTime = secondTime?.stringToMilliseconds(pattern = Utils.INPUT_DATE_FORMAT)
                .safeUnwrap()
        )
        val enableSecondSelfie = !firstTime.isNullOrEmpty()
        val enableThirdSelfie = !secondTime.isNullOrEmpty()

        adapter.setSelfieStatus(
            enableFirstSelfie = true,
            enableSecondSelfie = enableSecondSelfie,
            enableThirdSelfie = enableThirdSelfie
        )
    }

    private fun loadSelfieTime(selfieTypeId: Int?, selfieTime: Long) {
        val currentTime = System.currentTimeMillis()
        val endTime = selfieTime + timeIntervals
        if (currentTime < endTime) {
            val remainingTime = endTime - currentTime
            updateAdapterWithTime(time = remainingTime, selfieTypeId = selfieTypeId)
        } else {
            updateAdapterWithTime(time = 0L, selfieTypeId = selfieTypeId)
        }
    }

    override fun onResume() {
        super.onResume()
        if (!isAutoTimeEnabled(context = requireContext())) {
            showAutoTimeAlert()
        }
    }

    private fun fetchData(isRefresh: Boolean = false) {
        reqsViewModel.getCheckList(
            jobId = jobId, jobVisitId = jobVisitId, isRefresh = isRefresh
        )
    }

    private fun updateAdapterWithTime(time: Long?, selfieTypeId: Int?) {
        if (time != 0L) {
            val currentTime = System.currentTimeMillis()
            if (selfieTypeId == ReqSelfieKeys.INITIAL_SELFIE.intValue) {
                adapter.setTimer(initialSelfieTime = currentTime, midSelfieTime = 0L)
            } else if (selfieTypeId == ReqSelfieKeys.MID_SELFIE.intValue) {
                adapter.setTimer(initialSelfieTime = 1L, midSelfieTime = currentTime)
            }
        } else {
            adapter.setTimer(initialSelfieTime = 0L, midSelfieTime = 0L)
        }
    }

    private fun navigateToDestination(
        checkListClassTypeID: Int, bundle: Bundle, selfieTypeId: Int?
    ) {
        val destinationId = when {
            checkListClassTypeID == ChecklistKeys.PHOTOS_CLASS_TYPE.value && (selfieTypeId in 1..3) -> {
                R.id.reqsSelfieFragment
            }

            checkListClassTypeID == ChecklistKeys.PHOTOS_CLASS_TYPE.value && (selfieTypeId == 0 || selfieTypeId == null) -> {
                R.id.reqPhotosHostFragment
            }

            checkListClassTypeID in listOf(ChecklistKeys.SCANNER_CLASS_TYPE.value) -> {
                R.id.reqBarcodePhotosHostFragment
            }

            checkListClassTypeID == ChecklistKeys.SIGNATURE_CLASS_TYPE.value -> {
                R.id.signatureAndDetailsFragment
            }

            checkListClassTypeID == ChecklistKeys.CES_CLASS_TYPE.value -> {
                R.id.reqPhotosHostFragment
            }

            checkListClassTypeID == ChecklistKeys.SERIALS_CLASS_TYPE.value -> {
                R.id.reqBarcodePhotosHostFragment
            }

            else -> throw IllegalArgumentException("Invalid checkListClassTypeID: $checkListClassTypeID")
        }

        findNavController().navigate(destinationId, bundle)
    }

    private fun setUploadItemResult() {
        parentFragmentManager.setFragmentResultListener(
            REQ_SELFIE_ITEM, viewLifecycleOwner
        ) { _, bundle ->
            val selfieTime = bundle.getLong(REQ_SELFIE_TIME)
            val selfieTypeId = bundle.getInt(REQ_SELFIE_TYPE_ID)
            timeIntervals = bundle.getLong(SELFIE_TIME_INTERVAL)
            reqsViewModel.updateSelfieTime(
                jobId = jobId,
                selfieTypeId = selfieTypeId,
                time = selfieTime.toString(),
                viewModelScope = reqsViewModel.viewModelScope
            )

            handleSelfieTimeUpdate(selfieTypeId = selfieTypeId, selfieTime)
        }
    }

    private fun handleSelfieTimeUpdate(selfieTypeId: Int, selfieTime: Long) {
        when (selfieTypeId) {
            ReqSelfieKeys.INITIAL_SELFIE.intValue -> {
                loadSelfieTime(selfieTime = selfieTime, selfieTypeId = selfieTypeId)
            }

            ReqSelfieKeys.MID_SELFIE.intValue -> {
                loadSelfieTime(selfieTime = selfieTime, selfieTypeId = selfieTypeId)

            }

        }

    }

    private fun checkListResponse(fetchState: FetchState) {
        when (fetchState) {
            is FetchState.Loading -> Unit
            is FetchState.Success<*> -> {
                hideProgressBar()
                stopLoaders()
                fetchState.data?.let { data ->
                    val checklistArray = data.safeCast<List<ReqResponse>>()
                    setupCheckList(checkListArray = checklistArray)
                }
            }

            is FetchState.Failure -> {
                hideProgressBar()
                stopLoaders()
                stopShimmer()
                setupCheckList(checkListArray = emptyList())
            }
        }
    }

    private fun updateVisitStatus() {
        requireContext().showConfirmationAlertDialog(
            title = getString(R.string.confirmation),
            message = getString(R.string.submitted_job_completed),
            icon = R.drawable.form_panda_logo,
            positiveButtonText = getString(R.string.yes),
            negativeButtonText = getString(R.string.no),
            onPositiveClick = {
                serviceCallback()?.shouldStartService(shouldStart = true)
                val updatedVisitStatusId = JobStatusKeys.FINALISED.value
                jobStatusForLocalUpdate = getString(R.string.completed_schedule)
                reqsViewModel.updateJobVisitStatusOffline(
                    viewModelScope = reqsViewModel.viewModelScope,
                    jobId = jobId,
                    visitStatus = jobStatusForLocalUpdate,
                    visitStatusId = updatedVisitStatusId
                )
                reqsViewModel.updateIsFinalizedStatus(
                    viewModelScope = reqsViewModel.viewModelScope, jobId = jobId, isSync = false
                )

                findNavController().popBackStack()
            },
            onNegativeClick = {})

    }

    private fun startShimmer() {
        binding?.apply {
            shimmerLayout.shimmerEffect.startShimmer()
            shimmerLayout.shimmerEffect.visible()
            tvTitle.gone()
            rvChecklist.gone()
        }
    }

    private fun stopShimmer() {
        binding?.apply {
            shimmerLayout.shimmerEffect.stopShimmer()
            shimmerLayout.shimmerEffect.gone()
            rvChecklist.visible()
            tvTitle.visible()
        }
    }

    private fun setupCheckList(checkListArray: List<ReqResponse>?) {
        serviceCallback()?.shouldStartService(shouldStart = true)
        val isPvJob =
            checkListArray?.any { it.selfieTypeId == ReqSelfieKeys.INITIAL_SELFIE.intValue } == true

        if (!isPvJob) {
            adapter.setSelfieStatus(
                enableFirstSelfie = true, enableSecondSelfie = true, enableThirdSelfie = true
            )
        }
        binding?.apply {
            var checkedCount = 0
            val filteredItems = checkListArray?.filter { item ->
                item.isDeleted.safeUnwrap() == isDeletedReq
            }?.toMutableList()

            if (filteredItems?.isNotEmpty() == true) {
                val templateItemIds: List<Int> = filteredItems.map { it.jobChecklistTemplateItemID }
                val signaturesTemplateItemId =
                    filteredItems.filter { it.checkListClassTypeID == ChecklistKeys.SIGNATURE_CLASS_TYPE.value }
                lifecycleScope.launch(reqsViewModel.coroutineContextProvider.io) {
                    val uploadedPhotoDeferred = async {
                        reqsViewModel.getPhotoCountLocallySuspend(
                            jobId = jobId, templateIds = templateItemIds
                        )
                    }
                    val unsyncedPhotoDeferred = async {
                        reqsViewModel.getUnsyncedPhotoCountLocallySuspend(
                            jobId = jobId, templateIds = templateItemIds
                        )
                    }

                    val uploadedSigCountDeferred = async {
                        reqsViewModel.getSignatureCountLocallySuspend(
                            jobId = jobId,
                            templateId = signaturesTemplateItemId.first().jobChecklistTemplateItemID
                        )
                    }
                    val unsyncedSigCountDeferred = async {
                        reqsViewModel.getUnsyncedSignatureCountLocallySuspend(
                            jobId = jobId,
                            templateId = signaturesTemplateItemId.first().jobChecklistTemplateItemID
                        )
                    }

                    val uploadedPhotoCountList = uploadedPhotoDeferred.await()
                    val unsyncedPhotoCountLocalList = unsyncedPhotoDeferred.await()
                    val uploadedSignatureCount = uploadedSigCountDeferred.await()
                    val unsyncedSignatureCountLocal = unsyncedSigCountDeferred.await()

                    if (uploadedPhotoCountList.isNotEmpty() && unsyncedPhotoCountLocalList.isNotEmpty()) {
                        uploadedPhotoCountList.let { counts ->
                            filteredItems.forEachIndexed { index, item ->
                                val uploadedCount =
                                    if (item.checkListClassTypeID == ChecklistKeys.SIGNATURE_CLASS_TYPE.value) {
                                        if (uploadedSignatureCount == 0) {
                                            item.uploadedPhotoCount.safeUnwrap()
                                        } else {
                                            uploadedSignatureCount
                                        }
                                    } else {
                                        val countValue = counts.getOrNull(index)?.safeUnwrap()
                                        if (countValue == 0) {
                                            item.uploadedPhotoCount.safeUnwrap()
                                        } else {
                                            countValue
                                        }
                                    }
                                filteredItems[index] = item.copy(uploadedPhotoCount = uploadedCount)
                            }
                        }
                        unsyncedPhotoCountLocalList.let { counts ->
                            filteredItems.forEachIndexed { index, item ->

                                val unsyncedCount =
                                    if (item.checkListClassTypeID == ChecklistKeys.SIGNATURE_CLASS_TYPE.value) {
                                        unsyncedSignatureCountLocal
                                    } else {
                                        (counts.getOrNull(index)?.safeUnwrap())
                                    }


                                when {
                                    // Case 1: If uploadedPhotoCount == 0, the item is neither checked nor unsynced.
                                    item.uploadedPhotoCount == 0 -> {
                                        item.isUnSynced = false
                                        item.isChecked = false
                                    }
                                    // Case 2: If uploadedPhotoCount < requiredUploadCount and unsyncedCount == 0, it's neither checked nor unsynced.
                                    item.uploadedPhotoCount.safeUnwrap() < item.requiredUploadCount.safeUnwrap() && unsyncedCount.safeUnwrap() == 0 -> {
                                        item.isChecked = false
                                        item.isUnSynced = false
                                    }
                                    // Case 3: If uploadedPhotoCount < requiredUploadCount and unsyncedCount > 0, it's unsynced but not checked.
                                    item.uploadedPhotoCount.safeUnwrap() < item.requiredUploadCount.safeUnwrap() && unsyncedCount.safeUnwrap() > 0 -> {
                                        item.isChecked = false
                                        item.isUnSynced = true
                                    }
                                    // Case 4: If uploadedPhotoCount >= requiredUploadCount and there are unsynced photos, mark as unsynced.
                                    item.uploadedPhotoCount.safeUnwrap() >= item.requiredUploadCount.safeUnwrap() && unsyncedCount.safeUnwrap() > 0 -> {
                                        item.isUnSynced = true
                                        checkedCount++
                                    }
                                    // Case 5: If uploadedPhotoCount >= requiredUploadCount and unsyncedCount == 0, mark as not unsynced.
                                    item.uploadedPhotoCount.safeUnwrap() >= item.requiredUploadCount.safeUnwrap() && unsyncedCount.safeUnwrap() == 0 -> {
                                        item.isUnSynced = false
                                        checkedCount++

                                    }

                                    else -> {
                                        item.isUnSynced = false
                                    }
                                }
                            }
                        }
                        withContext(context = reqsViewModel.coroutineContextProvider.main) {
                            tvTitle.setSafeText(
                                getString(
                                    R.string.installer_checklist_11_14_items_completed,
                                    "$checkedCount/${filteredItems.size}"
                                )
                            )
                            adapter.setItems(newReqList = filteredItems, isPvJob = isPvJob)
                            rvChecklist.adapter = adapter
                            stopShimmer()
                        }
                    } else {
                        withContext(context = reqsViewModel.coroutineContextProvider.main) {
                            stopShimmer()
                            setEmptyLayout()
                        }
                    }

                }
            } else {
                stopShimmer()
                setEmptyLayout()
            }
        }
    }

    private fun setEmptyLayout() {
        binding?.apply {
            layoutEmpty.tvEmpty.setSafeText("")
            layoutEmpty.tvStartUpload.setSafeText(getString(R.string.no_checklist_found))
            rvChecklist.gone()
            layoutEmpty.root.visible()
            tvTitle.gone()
        }
    }

    override fun onClick(view: View) {
        if (!isClickAllowed()) return
        when (view.id) {
            R.id.tv_install -> {
                updateVisitStatus()
            }
        }
    }

    private fun selfieTimeResponse(selfiesTime: SelfieTimes?) {
        if (firstSelfieTime.isNullOrEmpty() && !selfiesTime?.firstSelfieTime.isNullOrEmpty()) {
            firstSelfieTime = selfiesTime.firstSelfieTime
            reqsViewModel.updateSelfieTime(
                viewModelScope = reqsViewModel.viewModelScope,
                jobId = jobId,
                time = selfiesTime.firstSelfieTime.safeUnwrap(),
                selfieTypeId = ReqSelfieKeys.INITIAL_SELFIE.intValue
            )

        }
        if (secondSelfieTime.isNullOrEmpty() && !selfiesTime?.secondSelfieTime.isNullOrEmpty()) {
            secondSelfieTime = selfiesTime.secondSelfieTime
            reqsViewModel.updateSelfieTime(
                viewModelScope = reqsViewModel.viewModelScope,
                jobId = jobId,
                time = selfiesTime.secondSelfieTime.safeUnwrap(),
                selfieTypeId = ReqSelfieKeys.MID_SELFIE.intValue
            )

        }
        checkSelfieStatus(
            firstTime = firstSelfieTime, secondTime = secondSelfieTime
        )
    }

    override fun onSelfieTimeUpdated(
        firstSelfieTime: String?,
        secondSelfieTime: String?,
        firstSelfieChecklistTemplateId: Int,
        secondSelfieChecklistTemplateId: Int
    ) {
        this.firstSelfieTime = firstSelfieTime
        this.secondSelfieTime = secondSelfieTime
        reqsViewModel.fetchLocalSelfieTimes(
            jobId = jobId,
            firstTemplateId = firstSelfieChecklistTemplateId,
            secondTemplateId = secondSelfieChecklistTemplateId
        )
    }

    override fun onRefresh() {
        fetchItems()
    }

    private fun fetchItems() {
        if (isConnectionOn(context = requireContext())) {
            Log.d(TAG, "checklist calls")
            fetchData(isRefresh = true)
        } else {
            fetchData(isRefresh = false)
        }
    }

    private fun stopLoaders() {
        binding?.apply {
            requirementsSwipeRefresh.isRefreshing = false
        }
    }

    override fun onDisabledItemClick(itemTypeName: String) {
        val itemName = "\"${itemTypeName}\""
        val message = getString(R.string.requirements_item_blocked, itemName)
        alertDialog(
            title = getString(R.string.temp_blocked),
            message = message,
            icon = R.drawable.ic_warning
        ) {}
    }

    override fun onDestroyView() {
        super.onDestroyView()
        if (binding != null) binding = null
    }

}