/*
 * Copyright (c) Qasim Abbasi 2023.
 */

package com.au.formpanda.feature.joboverview.ui

import android.view.View
import android.widget.AdapterView
import android.widget.Spinner
import androidx.activity.OnBackPressedCallback
import androidx.core.view.isVisible
import androidx.fragment.app.viewModels
import androidx.lifecycle.viewModelScope
import androidx.navigation.fragment.findNavController
import com.au.formpanda.R
import com.au.formpanda.application.AppDatabase
import com.au.formpanda.base.BaseFragment
import com.au.formpanda.common.FetchState
import com.au.formpanda.databinding.FragmentJobDetailBinding
import com.au.formpanda.extensions.getAndroidId
import com.au.formpanda.extensions.gone
import com.au.formpanda.extensions.invisible
import com.au.formpanda.extensions.observe
import com.au.formpanda.extensions.safeCast
import com.au.formpanda.extensions.safeUnwrap
import com.au.formpanda.extensions.setSafeText
import com.au.formpanda.extensions.setupOnBackPressedCallback
import com.au.formpanda.extensions.showConfirmationAlertDialog
import com.au.formpanda.extensions.showMaterialInputDialog
import com.au.formpanda.extensions.visible
import com.au.formpanda.extensions.withInternetCheck
import com.au.formpanda.feature.home.data.model.JobStatusSpinnerModel
import com.au.formpanda.feature.home.presentation.model.JobsListResponse
import com.au.formpanda.feature.home.ui.adapter.CustomSpinnerFilterAdapter
import com.au.formpanda.feature.joboverview.presentation.JobDetailViewModel
import com.au.formpanda.feature.joboverview.presentation.model.JobDetailResponse
import com.au.formpanda.feature.joboverview.ui.adapter.BatteryAdapter
import com.au.formpanda.feature.joboverview.ui.adapter.BrandAdapter
import com.au.formpanda.feature.joboverview.ui.adapter.InverterAdapter
import com.au.formpanda.feature.joboverview.ui.adapter.SolarAdapter
import com.au.formpanda.interfaces.OnClickListener
import com.au.formpanda.interfaces.ServiceCallback
import com.au.formpanda.network.response.SuccessResponse
import com.au.formpanda.utils.Keys
import com.au.formpanda.utils.enums.AllowJobSubmissionStages
import com.au.formpanda.utils.enums.JobStatusKeys
import dagger.hilt.android.AndroidEntryPoint
import javax.inject.Inject

@AndroidEntryPoint
class JobDetailFragment : BaseFragment<FragmentJobDetailBinding>(R.layout.fragment_job_detail),
    OnClickListener {
    private lateinit var solarAdapter: SolarAdapter
    private lateinit var inverterAdapter: InverterAdapter
    private lateinit var batteryAdapter: BatteryAdapter
    private lateinit var systemBrandAdapter: BrandAdapter
    private val jobDetailViewModel: JobDetailViewModel by viewModels()
    private var jobId = 0
    private var visitId = 0
    private var updatedVisitStatusId = 0
    private var visitStatusId = 0
    private var nmi = ""
    var onBackPressedCallback: OnBackPressedCallback? = null
    private var deviceId = ""
    private var jobStatusForLocalUpdate = ""
    private var isStatusUpdateBtnShown = false

    @Inject
    lateinit var appDatabase: AppDatabase

    override fun init() {
        backPress()
        getArgument()
        deviceId = requireContext().getAndroidId()
        solarAdapter = SolarAdapter(context = context)
        inverterAdapter = InverterAdapter(context = context)
        batteryAdapter = BatteryAdapter(context = context)
        systemBrandAdapter = BrandAdapter(context = context)
        jobDetailViewModel.getJobByJobId(
            jobId = jobId, viewModelScope = jobDetailViewModel.viewModelScope
        )
        getJobStage(jobId = jobId)
    }

    private fun getArgument() {
        jobId = requireArguments().getInt(Keys.JOB_ID)
    }

    override fun onBind() {
        val listener = this
        startShimmer()
        binding?.apply {
            srAdapter = solarAdapter
            irAdapter = inverterAdapter
            bateryAdapter = batteryAdapter
            brandAdapter = systemBrandAdapter
            layoutHeader.clickListener = listener
            layoutOwnerDetails.clickListener = listener
            layoutHeader.tvWelcome.setSafeText(resources.getString(R.string.job_overview))
            layoutHeader.tabs.visible()
        }
    }

    private fun serviceCallback(): ServiceCallback? {
        return activity as? ServiceCallback
    }

    override fun setupObservers() {
        observe(jobDetailViewModel.jobStageResponseState, ::jobStagesResponse)
        observe(jobDetailViewModel.jobByIdResponseState, ::jobByIdResponse)
        observe(jobDetailViewModel.nmiResponseState, ::updateNmiResponse)
    }

    private fun getJobStage(jobId: Int) {
        jobDetailViewModel.getJobStage(
            viewModelScope = jobDetailViewModel.viewModelScope, jobId = jobId
        )
    }

    private fun jobStagesResponse(fetchState: FetchState) {
        when (fetchState) {
            is FetchState.Success<*> -> {
                isStatusUpdateBtnShown =
                    (AllowJobSubmissionStages.entries.any { it.stages == fetchState.data.safeCast<Int>() })
                binding?.spinnerConstraints?.root?.isVisible = isStatusUpdateBtnShown
            }

            is FetchState.Failure -> Unit
            is FetchState.Loading -> Unit
        }
    }

    private fun jobByIdResponse(fetchState: FetchState) {
        when (fetchState) {
            is FetchState.Success<*> -> {
                stopShimmer()
                val jobResponse = fetchState.data.safeCast<JobsListResponse>()
                setupJobDetail(jobResponse?.let { jobDetailViewModel.getJobDetail(jobItem = it) })

            }

            is FetchState.Failure -> {
                hideProgressBar()
            }

            is FetchState.Loading -> Unit
        }
    }

    private fun updateNmiResponse(fetchState: FetchState) {
        when (fetchState) {
            is FetchState.Success<*> -> {
                hideProgressBar()
                val nmiResponse = fetchState.data.safeCast<SuccessResponse<Any>>()
                setNmi(nmi = nmi)
                alertDialog(
                    title = getString(R.string.success),
                    nmiResponse?.message.safeUnwrap(),
                    icon = R.drawable.ic_success_dialog
                ) {
                    jobDetailViewModel.getJobByJobId(
                        jobId = jobId, viewModelScope = jobDetailViewModel.viewModelScope
                    )
                }

            }

            is FetchState.Failure -> {
                hideProgressBar()
                alertDialog(
                    title = getString(R.string.error),
                    fetchState.error.message.safeUnwrap()
                ) {}
            }

            is FetchState.Loading -> Unit
        }
    }

    private fun setupJobDetail(jobDetailResponse: JobDetailResponse?) {
        binding?.apply {
            visitId = jobDetailResponse?.jobDetails?.jobVisitId.safeUnwrap()
            visitStatusId = jobDetailResponse?.jobDetails?.visitStatusId.safeUnwrap()
            nmi = jobDetailResponse?.jobOwnerDetails?.nmi.safeUnwrap()
            layoutJobDetails.jobDetails = jobDetailResponse?.jobDetails
            layoutOwnerDetails.ownerDetails = jobDetailResponse?.jobOwnerDetails
            layoutOwnerDetails.ownerAddress = jobDetailResponse?.jobOwnerAddress
            val solarList = jobDetailResponse?.jobPanel.safeUnwrap()
            val inverterList = jobDetailResponse?.jobInverter.safeUnwrap()
            val batteriesList = jobDetailResponse?.jobBattery.safeUnwrap()
            val brandList = jobDetailResponse?.systemBrand.safeUnwrap()
            setupStatusSpinner(visitStatusId = visitStatusId)
            setNmi(nmi = nmi)
            if (solarList.isEmpty() && inverterList.isEmpty() && batteriesList.isEmpty() && brandList.isEmpty()) {
                layoutEmptyDetails.tvEmpty.visible()
                recyclerViewSolar.gone()
                recyclerViewInverter.gone()
                recyclerViewBattery.gone()
                recyclerViewSystemBrand.gone()
            } else {
                layoutEmptyDetails.tvEmpty.gone()
                recyclerViewSolar.visible()
                recyclerViewInverter.visible()
                recyclerViewBattery.visible()
                recyclerViewSystemBrand.visible()
                solarAdapter.setItems(solarList)
                inverterAdapter.setItems(inverterList)
                batteryAdapter.setItems(batteriesList)
                brandAdapter?.setItems(brandList)
            }
        }
    }

    private fun setupStatusSpinner(visitStatusId: Int) {
        binding?.spinnerConstraints?.apply {
            val list = createStatusList(visitStatusId = visitStatusId)
            val spinnerAdapter = context?.let { CustomSpinnerFilterAdapter(it, list) }
            filterSpinner.adapter = spinnerAdapter
            filterSpinner.onItemSelectedListener = object : AdapterView.OnItemSelectedListener {
                override fun onItemSelected(
                    parent: AdapterView<*>, view: View?, position: Int, id: Long
                ) {
                    val selectedItemId = list[position].id
                    setupStatusItem(
                        selectedItem = selectedItemId, spinner = filterSpinner
                    )
                }

                override fun onNothingSelected(parent: AdapterView<*>) = Unit
            }

        }
    }

    private fun setNmi(nmi: String) {
        binding?.layoutOwnerDetails?.apply {
            if (nmi.isEmpty()) {
                tvNmi.setSafeText(getString(R.string.empty_nmi_display))
            } else {
                tvNmi.setSafeText(getString(R.string.nmi_display, nmi))
            }
        }
    }

    private fun setupStatusItem(selectedItem: Int, spinner: Spinner) {
        if (visitStatusId == JobStatusKeys.NEW.value && selectedItem == JobStatusKeys.FINALISED.value) {
            updatedVisitStatusId = JobStatusKeys.FINALISED.value
            requireContext().showConfirmationAlertDialog(
                title = getString(R.string.confirmation),
                message = getString(R.string.submitted_job_completed),
                icon = R.drawable.form_panda_logo,
                positiveButtonText = getString(R.string.yes),
                negativeButtonText = getString(R.string.no),
                onPositiveClick = {
                    serviceCallback()?.shouldStartService(shouldStart = true)
                    jobStatusForLocalUpdate = getString(R.string.completed_schedule)
                    jobDetailViewModel.updateJobVisitStatusOffline(
                        viewModelScope = jobDetailViewModel.viewModelScope,
                        jobId = jobId,
                        visitStatus = jobStatusForLocalUpdate,
                        visitStatusId = updatedVisitStatusId
                    )
                    jobDetailViewModel.updateIsFinalizedStatus(
                        viewModelScope = jobDetailViewModel.viewModelScope,
                        jobId = jobId,
                        isSync = false
                    )
                    onBackPressedCallback?.handleOnBackPressed()
                },
                onNegativeClick = {
                    spinner.setSelection(0)
                })

        } else if (visitStatusId == JobStatusKeys.FINALISED.value && selectedItem == JobStatusKeys.NEW.value) {
            updatedVisitStatusId = JobStatusKeys.NEW.value
            requireContext().showConfirmationAlertDialog(
                title = getString(R.string.confirmation),
                message = getString(R.string.reopen_job),
                icon = R.drawable.form_panda_logo,
                positiveButtonText = getString(R.string.yes),
                negativeButtonText = getString(R.string.no),
                onPositiveClick = {
                    jobStatusForLocalUpdate = getString(R.string.open_schedule)

                    jobDetailViewModel.updateJobVisitStatusOffline(
                        viewModelScope = jobDetailViewModel.viewModelScope,
                        jobId = jobId,
                        visitStatus = jobStatusForLocalUpdate,
                        visitStatusId = updatedVisitStatusId
                    )
                    jobDetailViewModel.updateIsFinalizedStatus(
                        viewModelScope = jobDetailViewModel.viewModelScope,
                        jobId = jobId,
                        isSync = false
                    )
                    onBackPressedCallback?.handleOnBackPressed()
                },
                onNegativeClick = {
                    spinner.setSelection(0)
                })
        }

    }

    private fun createStatusList(visitStatusId: Int): List<JobStatusSpinnerModel> {
        val statusList = listOf(
            JobStatusSpinnerModel(
                image = R.drawable.ic_new_status,
                id = JobStatusKeys.NEW.value,
                spinnerText = getString(R.string.status_new)
            ), JobStatusSpinnerModel(
                image = R.drawable.ic_finalized_status,
                id = JobStatusKeys.FINALISED.value,
                spinnerText = getString(R.string.Finalized)
            )
        )
        val itemsList = mutableListOf<JobStatusSpinnerModel>()
        itemsList.addAll(
            if (visitStatusId == JobStatusKeys.FINALISED.value) statusList.reversed() else statusList
        )
        return itemsList
    }

    private fun startShimmer() {
        binding?.apply {
            shimmerLayout.shimmerEffect.startShimmer()
            shimmerLayout.shimmerEffect.visible()
            scrollView.invisible()
            layoutBottom.gone()
            layoutFloating.root.invisible()
        }
    }

    private fun stopShimmer() {
        binding?.apply {
            shimmerLayout.shimmerEffect.stopShimmer()
            shimmerLayout.shimmerEffect.gone()
            scrollView.visible()
        }
    }

    private fun backPress() {
        Keys.IS_FRAGMENT = getString(R.string.isOverview)
        onBackPressedCallback = setupOnBackPressedCallback {
            findNavController().navigate(R.id.homeFragment)
        }
    }

    override fun onClick(view: View) {
        when (view.id) {
            R.id.img_back -> {
                onBackPressedCallback?.handleOnBackPressed()
            }

            R.id.tv_nmi -> {
                withInternetCheck(action = {
                    showEditAlert()
                })

            }
        }
    }

    private fun showEditAlert() {
        requireContext().showMaterialInputDialog(
            title = getString(R.string.update_nmi),
            fieldName = getString(R.string.nmi_cap),
            text = nmi,
            minLength = 10,
            maxLength = 11,
            isAlphaNumeric = true,
            onSave = { newNmi ->
                showProgressBar()
                jobDetailViewModel.updateNmi(jobId = jobId, nmi = newNmi)
            })
    }

    override fun onDestroyView() {
        super.onDestroyView()
        onBackPressedCallback?.remove()
        binding = null
    }
}