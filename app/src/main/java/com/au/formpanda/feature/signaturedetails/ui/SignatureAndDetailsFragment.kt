/*
 * Copyright (c) 2023 Qasim Abbasi
 */


package com.au.formpanda.feature.signaturedetails.ui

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
import com.au.formpanda.databinding.FragmentSignatureAndDetailsBinding
import com.au.formpanda.extensions.ensureHighAccuracyLocation
import com.au.formpanda.extensions.gone
import com.au.formpanda.extensions.isConnectionOn
import com.au.formpanda.extensions.isLocationEnabled
import com.au.formpanda.extensions.isLocationEnabledWithHighAccuracy
import com.au.formpanda.extensions.navigate
import com.au.formpanda.extensions.newDialogInstance
import com.au.formpanda.extensions.observe
import com.au.formpanda.extensions.safeCast
import com.au.formpanda.extensions.safeUnwrap
import com.au.formpanda.extensions.setSafeText
import com.au.formpanda.extensions.setupOnBackPressedCallback
import com.au.formpanda.extensions.showToast
import com.au.formpanda.extensions.visible
import com.au.formpanda.feature.home.presentation.model.JobsListResponse
import com.au.formpanda.feature.job.ui.JobsFragment
import com.au.formpanda.feature.signaturedetails.presentation.SignatureDetailsViewModel
import com.au.formpanda.feature.signaturedetails.presentation.model.Signature
import com.au.formpanda.feature.signaturedetails.ui.adapter.SignatureDetailsAdapter
import com.au.formpanda.interfaces.IGetSignatureListener
import com.au.formpanda.interfaces.ISendSignatureListener
import com.au.formpanda.interfaces.OnClickListener
import com.au.formpanda.network.response.SuccessResponse
import com.au.formpanda.utils.Keys
import com.au.formpanda.utils.Keys.EMAIL
import com.au.formpanda.utils.Keys.JOB_ID
import com.au.formpanda.utils.Keys.LABEL
import com.au.formpanda.utils.Keys.MOBILE_NUM
import com.au.formpanda.utils.Keys.NAME
import com.au.formpanda.utils.Keys.SIGNATURE_TYPE_ID
import com.au.formpanda.utils.Utils
import com.au.formpanda.utils.enums.AllowJobSubmissionStages
import com.au.formpanda.utils.enums.SignatureTypeKeys
import dagger.hilt.android.AndroidEntryPoint
import kotlinx.coroutines.launch

@AndroidEntryPoint
class SignatureAndDetailsFragment :
    BaseFragment<FragmentSignatureAndDetailsBinding>(R.layout.fragment_signature_and_details),
    OnClickListener, IGetSignatureListener, ISendSignatureListener,
    SwipeRefreshLayout.OnRefreshListener {
    private lateinit var signatureAdapter: SignatureDetailsAdapter
    private val signatureDetailsViewModel: SignatureDetailsViewModel by viewModels()

    var backPressedCallback: OnBackPressedCallback? = null
    private var itemName = ""
    private var jobChecklistTemplateItemID = 0
    private var signatureTypeUserId: Int = 0
    private var signatureTypeId = 0
    private var mobileNum: String? = ""
    private var label: String? = ""
    private var jobId: Int? = 0
    private var jobVisitId = 0
    private var jobTypeId = 0
    private var classTypeId = 0
    private var performedById = 0
    private var allowToAddSign = false
    private var installerId: Int = 0
    private var electricianId: Int = 0
    private var designerId: Int = 0
    private var otpVerifiedUserIds: MutableSet<Int>? = mutableSetOf()
    private var otpVerifiedMobileNumbers: MutableSet<String>? = mutableSetOf()

    override fun init() {
        backPress()
    }

    override fun onBind() {
        startShimmer()
        getArgument()
        JobsFragment().hideBottomNavigation()
        getJobStage(jobId = jobId.safeUnwrap())
        lifecycleScope.launch(signatureDetailsViewModel.coroutineContextProvider.io) {
            performedById = signatureDetailsViewModel.getUserId()
            getJobById(jobId = jobId.safeUnwrap())
        }
        signatureAdapter = SignatureDetailsAdapter(
            signatureItemClick = { signatureTypeUserID, signatureTypeId, mobileNumber, label ->
                this.signatureTypeUserId = signatureTypeUserID
                this.signatureTypeId = signatureTypeId
                this.mobileNum = mobileNumber
                this.label = label
                allowToSignature()
            }, getSignatureListener = this
        )
        binding?.apply {
            adapterSignatureDetails = signatureAdapter
            customToolbar.tvWelcome.setSafeText(getString(R.string.signature))
            customToolbar.clickListener = this@SignatureAndDetailsFragment
            signatureSwipeRefresh.setOnRefreshListener(this@SignatureAndDetailsFragment)
        }
    }

    private fun getJobById(jobId: Int) {
        signatureDetailsViewModel.getJobByJobId(
            viewModelScope = signatureDetailsViewModel.viewModelScope, jobId = jobId
        )
    }

    private fun allowToSignature() {
        if (allowToAddSign) {
            if (requireContext().isLocationEnabled()) {
                lifecycleScope.launch(signatureDetailsViewModel.coroutineContextProvider.main) {
                    if (!requireContext().isLocationEnabledWithHighAccuracy()) {
                        requireActivity().ensureHighAccuracyLocation(
                            onEnabled = {
                                handlePermissionRequest()
                            },

                            onUnavailable = {
                                requireContext().showToast(getString(R.string.high_accuracy_location_is_required))
                            })

                    } else {
                        handlePermissionRequest()
                    }
                }

            } else {
                showLocationDisabledDialog(context = requireContext())
            }
        } else {
            alertDialog(
                title = getString(R.string.alert),
                message = getString(R.string.unfortunately_signing_is_not_permitted)
            ) {}
        }

    }

    private fun getArgument() {
        jobId = requireArguments().getInt(JOB_ID).safeUnwrap()
        jobVisitId = requireArguments().getInt(Keys.JOB_VISIT_ID).safeUnwrap()
        jobTypeId = requireArguments().getInt(Keys.JOB_TYPE_ID).safeUnwrap()
        jobChecklistTemplateItemID = requireArguments().getInt(Keys.TEMPLATE_ITEM_ID).safeUnwrap()
        itemName = requireArguments().getString(Keys.ITEM_NAME).safeUnwrap()
        classTypeId = requireArguments().getInt(Keys.CLASS_TYPE_ID).safeUnwrap()
    }

    private fun getJobStage(jobId: Int) {
        signatureDetailsViewModel.getJobStage(
            viewModelScope = signatureDetailsViewModel.viewModelScope, jobId = jobId
        )
    }

    override fun setupObservers() {
        observe(
            singleLiveEvent = signatureDetailsViewModel.signatureDetailsResponseState,
            action = ::signatureDetailsResponse
        )
        observe(
            singleLiveEvent = signatureDetailsViewModel.jobByIdResponseState,
            action = ::jobByIdResponse
        )
        observe(
            singleLiveEvent = signatureDetailsViewModel.jobStageResponseState,
            action = ::jobStagesResponse
        )
        observe(
            singleLiveEvent = signatureDetailsViewModel.sendSignatureResponseState,
            action = ::getSignatureResponse
        )
    }

    private fun getSignatureResponse(fetchState: FetchState) {
        when (fetchState) {
            is FetchState.Loading -> Unit
            is FetchState.Success<*> -> {
                hideProgressBar()
                val signResponse = fetchState.data.safeCast<SuccessResponse<Any>>()
                if (signResponse?.isSucceeded.safeUnwrap()) {
                    alertDialog(
                        title = getString(R.string.success),
                        message = signResponse?.message.safeUnwrap(),
                        icon = R.drawable.ic_success_dialog
                    ) {

                    }
                } else {
                    alertDialog(
                        title = getString(R.string.error),
                        message = signResponse?.message.safeUnwrap()
                    ) {

                    }
                }
            }

            is FetchState.Failure -> {
                hideProgressBar()
                alertDialog(
                    title = getString(R.string.error),
                    message = fetchState.error.message.safeUnwrap()
                ) {

                }
            }
        }
    }

    private fun jobStagesResponse(fetchState: FetchState) {
        when (fetchState) {
            is FetchState.Success<*> -> {
                val stages = fetchState.data as? Int
                allowAddSignature(stages = stages.safeUnwrap())
            }

            is FetchState.Failure -> Unit
            is FetchState.Loading -> Unit
        }
    }

    private fun allowAddSignature(stages: Int) {
        binding?.apply {
            allowToAddSign = AllowJobSubmissionStages.entries.any { it.stages == stages }
        }
    }

    private fun handlePermissionRequest() {
        if (Utils.checkCameraStorageAndLocationPermission(requireContext())) {
            if (signatureTypeId == Keys.OTHERS_SIGN_TPE_ID) {
                navigate(
                    SignatureAndDetailsFragmentDirections.actionSignatureAndDetailsFragmentToSignatureFragment(
                        jobId = jobId.safeUnwrap(),
                        isProfile = false,
                        signatureTypeId = signatureTypeId,
                        signatureTypeUserID = signatureTypeUserId,
                        isSignatureDetails = true,
                        templateId = jobChecklistTemplateItemID,
                        ClassTypeId = classTypeId,
                        mobileNumber = ""
                    )
                )
            } else if (mobileNum.safeUnwrap().isNotEmpty()) {
                val isOwner = signatureTypeId == SignatureTypeKeys.CLIENT_SIGNATURE.value
                val bypassOtp = if (isOwner) {
                    false
                } else {
                    otpVerifiedUserIds?.contains(signatureTypeUserId) == true || otpVerifiedMobileNumbers?.contains(
                        mobileNum
                    ) == true
                }
                navigate(
                    SignatureAndDetailsFragmentDirections.actionSignatureAndDetailsFragmentToWrittenStatementFragment(
                        isSignatureDetails = true,
                        isProfile = false,
                        signatureTypeUserID = signatureTypeUserId,
                        signatureTypeId = signatureTypeId,
                        jobId = jobId.safeUnwrap(),
                        jobTypeId = jobTypeId,
                        templateId = jobChecklistTemplateItemID,
                        ClassTypeId = classTypeId,
                        mobileNum = mobileNum.safeUnwrap(),
                        label = label.safeUnwrap(),
                        isOtpVerified = bypassOtp.safeUnwrap()
                    ), popUpTo = R.id.signatureAndDetailsFragment, // Pop up to this destination
                    inclusive = false
                )
            } else {
                alertDialog(
                    title = getString(R.string.alert),
                    message = getString(R.string.unfortunately_signing_is_not_permitted)
                ) {}
            }
        } else {
            requestPermissions()
        }
    }

    private fun jobByIdResponse(fetchState: FetchState) {
        when (fetchState) {
            is FetchState.Success<*> -> {
                val jobResponse = fetchState.data.safeCast<JobsListResponse>()
                installerId = jobResponse?.installerID.safeUnwrap()
                designerId = jobResponse?.jobDesignerID.safeUnwrap()
                electricianId = jobResponse?.jobElectricianID.safeUnwrap()
                if (requireContext().isConnectionOn()) {
                    signatureDetailsViewModel.getSignatureDetailsRequest(
                        jobId = jobId.safeUnwrap(),
                        jobVisitId = jobVisitId,
                        jobCheckListTemplateId = jobChecklistTemplateItemID,
                        isRefresh = true
                    )
                } else {
                    signatureDetailsViewModel.getSignatureDetailsRequest(
                        jobId = jobId.safeUnwrap(),
                        jobVisitId = jobVisitId,
                        jobCheckListTemplateId = jobChecklistTemplateItemID,
                        isRefresh = false
                    )
                }

            }

            is FetchState.Failure -> {
                stopShimmer()
            }

            is FetchState.Loading -> Unit
        }
    }

    private fun signatureDetailsResponse(fetchState: FetchState) {
        when (fetchState) {
            is FetchState.Loading -> Unit

            is FetchState.Success<*> -> {
                fetchState.data?.let { data ->
                    val signaturesList = data.safeCast<List<Signature>>()
                    if (signaturesList != null) {
                        otpVerifiedUserIds?.clear()
                        otpVerifiedMobileNumbers?.clear()
                        signaturesList.filter { it.isOTPVerified }.forEach { sig ->
                            otpVerifiedUserIds?.add(sig.signatureTypeUserID)
                            sig.mobileNo?.let { mobile ->
                                if (mobile.isNotEmpty()) otpVerifiedMobileNumbers?.add(mobile)
                            }
                        }
                        signaturesList.map { signature -> signature.signatureTypeID }
                        setAdapter(signaturesList)

                    } else {
                        binding?.tvEmpty?.visible()
                    }
                }
                stopLoaders()
                stopShimmer()
            }

            is FetchState.Failure -> {
                stopLoaders()
                stopShimmer()
            }
        }
    }

    private fun setAdapter(signatureDetailsResponse: List<Signature>) {
        if (signatureDetailsResponse.size.safeUnwrap() > 0) {
            val requiredSignatureTypes = listOfNotNull(
                SignatureTypeKeys.CLIENT_SIGNATURE to true,
                SignatureTypeKeys.ELECTRICIAN_SIGNATURE to (electricianId != 0),
                SignatureTypeKeys.INSTALLER_SIGNATURE to (installerId != 0),
                SignatureTypeKeys.DESIGNER_SIGNATURE to (designerId != 0),
                SignatureTypeKeys.WITNESS_SIGNATURE to true
            ).filter { it.second }.map { it.first.value }.toSet()

            val activeSignatureList =
                signatureDetailsResponse.filter { it.signatureTypeID in requiredSignatureTypes }

            signatureAdapter.setItems(signatureList = activeSignatureList.safeUnwrap())
            updateSignatureCount(signatureDetailsResponse = activeSignatureList)
            binding?.tvEmpty?.gone()
        } else {
            binding?.tvEmpty?.visible()
        }
        stopShimmer()
    }

    private fun updateSignatureCount(signatureDetailsResponse: List<Signature>) {
        val capturedSignature = signatureDetailsResponse.filter { predicate ->
            (!predicate.signatureURL.isNullOrEmpty() || !predicate.signatureBase64.isNullOrEmpty())
        }
        signatureDetailsViewModel.updateUploadedCount(
            viewModelScope = signatureDetailsViewModel.viewModelScope,
            jobId = jobId.safeUnwrap(),
            jobChecklistTemplateItemID = jobChecklistTemplateItemID,
            uploadedCount = capturedSignature.size
        )
        val areAllSignaturesCaptured = signatureDetailsResponse.all { it.isSignatureCaptured }
        setIsChecked(areAllSignaturesCaptured)
    }

    private fun setIsChecked(areAllSignaturesCaptured: Boolean) {
        if (areAllSignaturesCaptured) {
            signatureDetailsViewModel.updateIsCheckedStatus(
                viewModelScope = signatureDetailsViewModel.viewModelScope,
                jobId = jobId.safeUnwrap(),
                jobChecklistTemplateItemID = jobChecklistTemplateItemID,
                isChecked = true
            )
        } else {
            signatureDetailsViewModel.updateIsCheckedStatus(
                viewModelScope = signatureDetailsViewModel.viewModelScope,
                jobId = jobId.safeUnwrap(),
                jobChecklistTemplateItemID = jobChecklistTemplateItemID,
                isChecked = false
            )
        }
    }

    override fun onClick(view: View) {
        when (view.id) {
            R.id.img_back -> {
                backPressedCallback?.handleOnBackPressed()
            }
        }
    }

    private fun startShimmer() {
        binding?.apply {
            shimmerLayout.shimmerEffect.startShimmer()
            shimmerLayout.shimmerEffect.visible()
            signatureDetailsRecyclerview.gone()
        }
    }

    private fun stopShimmer() {
        binding?.apply {
            shimmerLayout.shimmerEffect.stopShimmer()
            shimmerLayout.shimmerEffect.gone()
            signatureDetailsRecyclerview.visible()
        }
    }

    override fun onRefresh() {
        getSignature()
    }

    private fun getSignature() {
        if (requireContext().isConnectionOn()) {
            signatureDetailsViewModel.getSignatureDetailsRequest(
                jobId = jobId.safeUnwrap(),
                jobVisitId = jobVisitId,
                jobCheckListTemplateId = jobChecklistTemplateItemID,
                isRefresh = true
            )
        } else {
            signatureDetailsViewModel.getSignatureDetailsRequest(
                jobId = jobId.safeUnwrap(),
                jobVisitId = jobVisitId,
                jobCheckListTemplateId = jobChecklistTemplateItemID,
                isRefresh = false
            )
        }
    }

    private fun stopLoaders() {
        binding?.apply {
            signatureSwipeRefresh.isRefreshing = false
        }
    }

    private fun backPress() {
        backPressedCallback = setupOnBackPressedCallback {
            Keys.IS_FRAGMENT = getString(R.string.isRequirements)
            findNavController().popBackStack()
        }
    }

    override fun getSignature(
        signatureTypeId: Int,
        jobId: Int,
        email: String,
        mobileNumber: String,
        name: String,
        label: String
    ) {
        val dialog = newDialogInstance<GetSignatureDialogFragment> {
            putInt(JOB_ID, jobId)
            putInt(SIGNATURE_TYPE_ID, signatureTypeId)
            putString(MOBILE_NUM, mobileNumber)
            putString(EMAIL, email)
            putString(NAME, name)
            putString(LABEL, label)
        }
        dialog.setClickListener(listener = this)
        dialog.show(childFragmentManager, "GetSignatureDialog")
    }

    override fun sendSignature(signatureTypeId: Int, jobId: Int, sendTo: Int) {
        showProgressBar()
        signatureDetailsViewModel.sendSignatureRequest(
            jobId = jobId, signatureTypeId = signatureTypeId, sendType = sendTo
        )
    }

}
