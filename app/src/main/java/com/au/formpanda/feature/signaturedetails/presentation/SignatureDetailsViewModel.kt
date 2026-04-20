/*
 * Copyright (c) 2023 Qasim Abbasi
 */

package com.au.formpanda.feature.signaturedetails.presentation

import com.au.formpanda.base.BaseViewModel
import com.au.formpanda.common.FetchState
import com.au.formpanda.common.SingleLiveEvent
import com.au.formpanda.extensions.awaitForResult
import com.au.formpanda.extensions.doNetworkCallAsync
import com.au.formpanda.extensions.ioJob
import com.au.formpanda.extensions.onFailureResult
import com.au.formpanda.extensions.onSuccessResult
import com.au.formpanda.feature.home.data.JobsListDelegate
import com.au.formpanda.feature.requirements.data.ReqsPhotosDelegate
import com.au.formpanda.feature.signaturedetails.data.SignatureDetailsRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.delay
import javax.inject.Inject

@HiltViewModel
class SignatureDetailsViewModel @Inject constructor(
    private val signatureDetailsRepository: SignatureDetailsRepository,
    private val checklistPhotosDelegate: ReqsPhotosDelegate,
    private val jobsDelegate: JobsListDelegate
) : BaseViewModel(), ReqsPhotosDelegate by checklistPhotosDelegate,
    JobsListDelegate by jobsDelegate {

    val signatureDetailsResponseState = SingleLiveEvent<FetchState>()
    val sendSignatureResponseState = SingleLiveEvent<FetchState>()

    fun getSignatureDetailsRequest(
        jobId: Int, jobVisitId: Int, jobCheckListTemplateId: Int, isRefresh: Boolean
    ) {
        ioJob {
            val localSignatures = signatureDetailsRepository.getLocalSignaturesByJobId(
                jobId = jobId, jobCheckListTemplateItemId = jobCheckListTemplateId
            )
            if (!isRefresh && localSignatures.isNotEmpty()) {
                signatureDetailsResponseState.postValue(FetchState.Success(localSignatures))
                return@ioJob
            } else {
                doNetworkCallAsync {
                    signatureDetailsRepository.getSignatureDetails(
                        jobId = jobId,
                        jobVisitId = jobVisitId,
                        jobCheckListTemplateId = jobCheckListTemplateId
                    )
                }.awaitForResult().onSuccessResult { signatureResponse ->
                    val checkListSignaturesResponse = signatureResponse.data
                    if (checkListSignaturesResponse != null) {
                        val onlineSignatures = checkListSignaturesResponse.signatures
                        signatureDetailsRepository.saveSignaturesToLocal(
                            jobId = jobId,
                            jobChecklistTemplateItemId = jobCheckListTemplateId,
                            signatures = onlineSignatures
                        )
                        ioJob {
                            delay(1000)
                            val localSignatures =
                                signatureDetailsRepository.getLocalSignaturesByJobId(
                                    jobId = jobId,
                                    jobCheckListTemplateItemId = jobCheckListTemplateId
                                )
                            signatureDetailsResponseState.postValue(
                                FetchState.Success(
                                    localSignatures
                                )
                            )
                        }
                    }

                }.onFailureResult { errorResponse ->
                    signatureDetailsResponseState.postValue(
                        FetchState.Failure(errorResponse)
                    )
                }
            }
        }

    }

    fun sendSignatureRequest(
        jobId: Int, signatureTypeId: Int, sendType: Int
    ) {
        ioJob {
            doNetworkCallAsync {
                signatureDetailsRepository.sendSignature(
                    jobId = jobId, signatureTypeId = signatureTypeId, sendType = sendType
                )
            }.awaitForResult().onSuccessResult { signatureResponse ->
                sendSignatureResponseState.postValue(FetchState.Success(data = signatureResponse))

            }.onFailureResult { errorResponse ->
                sendSignatureResponseState.postValue(
                    FetchState.Failure(error = errorResponse)
                )
            }

        }
    }
}