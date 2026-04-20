/*
 * Copyright (c) 2023 Qasim Abbasi
 */

package com.au.formpanda.feature.joboverview.presentation

import com.au.formpanda.base.BaseViewModel
import com.au.formpanda.common.FetchState
import com.au.formpanda.common.SingleLiveEvent
import com.au.formpanda.extensions.awaitForResult
import com.au.formpanda.extensions.doNetworkCallAsync
import com.au.formpanda.extensions.ioJob
import com.au.formpanda.extensions.onFailureResult
import com.au.formpanda.extensions.onSuccessResult
import com.au.formpanda.extensions.safeUnwrap
import com.au.formpanda.feature.home.data.JobsListDelegate
import com.au.formpanda.feature.home.presentation.model.JobsListResponse
import com.au.formpanda.feature.joboverview.data.JobDetailRepository
import com.au.formpanda.feature.joboverview.data.UpdateVisitDelegate
import com.au.formpanda.feature.joboverview.data.model.NmiRequest
import com.au.formpanda.feature.joboverview.presentation.model.JobDetailResponse
import com.au.formpanda.feature.joboverview.presentation.model.JobDetails
import com.au.formpanda.feature.joboverview.presentation.model.JobOwnerAddress
import com.au.formpanda.feature.joboverview.presentation.model.JobOwnerDetails
import com.au.formpanda.feature.requirements.data.ReqsPhotosDelegate
import com.au.formpanda.network.response.ErrorResponse
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject

@HiltViewModel
class JobDetailViewModel @Inject constructor(
    private val updateVisitDelegate: UpdateVisitDelegate,
    private val jobListDelegate: JobsListDelegate,
    private val checklistPhotosDelegate: ReqsPhotosDelegate,
    private val jobDetailsRepository: JobDetailRepository
) : BaseViewModel(), UpdateVisitDelegate by updateVisitDelegate,
    JobsListDelegate by jobListDelegate, ReqsPhotosDelegate by checklistPhotosDelegate {

    val nmiResponseState = SingleLiveEvent<FetchState>()

    fun getJobDetail(jobItem: JobsListResponse): JobDetailResponse {
        val jobDetails = JobDetails(
            companyName = jobItem.companyName.safeUnwrap(),
            id = jobItem.id.safeUnwrap(),
            visitStartDate = jobItem.visitStartDate.safeUnwrap(),
            visitEndDate = jobItem.visitEndDate.safeUnwrap(),
            jobTypeId = jobItem.jobTypeId.safeUnwrap(),
            jobID = jobItem.jobId,
            jobNumber = jobItem.jobNumber.safeUnwrap(),
            refNumber = jobItem.refNumber.safeUnwrap(),
            resellerID = jobItem.resellerID.safeUnwrap(),
            solarCompanyID = jobItem.solarCompanyID.safeUnwrap(),
            title = jobItem.title.safeUnwrap(),
            jobVisitId = jobItem.jobVisitId,
            visitStatusId = jobItem.visitStatusId,
            jobTypeName = jobItem.jobTypeName.safeUnwrap()
        )
        val jobOwnerAddress = JobOwnerAddress(
            jobOwnerId = jobItem.jobOwnerId.safeUnwrap(),
            postCode = jobItem.postCodeInstallation,
            state = jobItem.stateOwner,
            streetName = jobItem.streetNameOwner,
            streetNumber = jobItem.streetNumberOwner,
            streetTypeId = jobItem.streetTypeIdOwner.safeUnwrap(),
            town = jobItem.townOwner,
            completeAddressInstallation = jobItem.completeAddressInstallation,
            postalDeliveryTypeNameOwner = jobItem.postalDeliveryTypeNameOwner,
            postalDeliveryNumberOwner = jobItem.postalDeliveryNumberOwner,
        )

        val jobOwnerDetails = JobOwnerDetails(
            companyAbn = jobItem.companyAbn.safeUnwrap(),
            email = jobItem.email.safeUnwrap(),
            jobId = jobItem.jobId,
            jobOwnerTypeId = jobItem.jobOwnerTypeId.safeUnwrap(),
            mobile = jobItem.mobile.safeUnwrap(),
            organizationName = jobItem.organizationName.safeUnwrap(),
            phone = jobItem.phone.safeUnwrap(),
            fullName = jobItem.fullName.safeUnwrap(),
            nmi = jobItem.nmi.safeUnwrap()
        )

        val jobPanel = jobItem.jobPanel
        val jobInverter = jobItem.jobInverter
        val jobBattery = jobItem.jobBattery
        val jobSystemBrand = jobItem.jobSystemBrand

        return JobDetailResponse(
            jobDetails = jobDetails,
            jobOwnerAddress = jobOwnerAddress,
            jobOwnerDetails = jobOwnerDetails,
            jobPanel = jobPanel,
            jobBattery = jobBattery,
            jobInverter = jobInverter,
            systemBrand = jobSystemBrand
        )

    }

    fun updateNmi(jobId: Int, nmi: String) {
        ioJob {
            doNetworkCallAsync {
                jobDetailsRepository.updateNmi(jobId = jobId, nmiRequest = NmiRequest(nmi = nmi))
            }.awaitForResult().onSuccessResult { response ->
                if (response.isSucceeded && response.statusCode == 200) {
                    nmiResponseState.postValue(FetchState.Success(response))
                    jobDetailsRepository.updateNmiLocally(jobId = jobId, nmi = nmi)
                } else {
                    nmiResponseState.postValue(
                        FetchState.Failure(
                            ErrorResponse(
                                data = response, statusCode = 400
                            )
                        )
                    )
                }
            }.onFailureResult { errorResponse ->
                nmiResponseState.postValue(
                    FetchState.Failure(errorResponse)
                )
            }

        }

    }


}