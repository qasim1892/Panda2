/*
 * Copyright (c) 2024 Qasim Abbasi
 */

package com.au.formpanda.feature.writtenstatements.presentaion

import com.au.formpanda.base.BaseViewModel
import com.au.formpanda.common.FetchState
import com.au.formpanda.common.SingleLiveEvent
import com.au.formpanda.extensions.ioJob
import com.au.formpanda.feature.home.data.JobsListDelegate
import com.au.formpanda.feature.otp.data.OtpDelegate
import com.au.formpanda.feature.writtenstatements.data.WrittenStatementsRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject

@HiltViewModel
class WrittenStatementsViewmodel @Inject constructor(
    private val signatureTandCRepository: WrittenStatementsRepository,
    private val otpDelegate: OtpDelegate,
    private val jobListDelegate: JobsListDelegate
) : BaseViewModel(), OtpDelegate by otpDelegate, JobsListDelegate by jobListDelegate {
    val localWrittenStatementResponseState = SingleLiveEvent<FetchState>()

    fun getWrittenStatementLocally(writtenStatementId : Int , jobTypeId : Int) {
        ioJob {
            val localWrittenStatement = signatureTandCRepository.getWrittenStatementLocally(writtenStatementId = writtenStatementId, jobTypeId = jobTypeId )
            localWrittenStatementResponseState.postValue(FetchState.Success(localWrittenStatement))
        }
    }

}