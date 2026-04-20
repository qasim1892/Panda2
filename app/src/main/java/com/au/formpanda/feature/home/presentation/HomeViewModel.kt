/*
 * Copyright (c) 2023 Qasim Abbasi
 */

package com.au.formpanda.feature.home.presentation

import androidx.lifecycle.viewModelScope
import com.au.formpanda.base.BaseViewModel
import com.au.formpanda.common.FetchState
import com.au.formpanda.common.SingleLiveEvent
import com.au.formpanda.extensions.awaitForResult
import com.au.formpanda.extensions.doNetworkCallAsync
import com.au.formpanda.extensions.ioJob
import com.au.formpanda.extensions.onFailureResult
import com.au.formpanda.extensions.onSuccessResult
import com.au.formpanda.extensions.safeCast
import com.au.formpanda.feature.home.data.HomeRepository
import com.au.formpanda.feature.home.data.JobsListDelegate
import com.au.formpanda.feature.home.presentation.model.OverallProgressResponse
import com.au.formpanda.feature.home.presentation.model.WrittenStatementResponse
import com.au.formpanda.feature.login.data.LogoutDelegate
import com.au.formpanda.feature.notification.data.NotificationDelegate
import com.au.formpanda.feature.requirements.data.ReqsPhotosDelegate
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.async
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class HomeViewModel @Inject constructor(
    private val homeRepository: HomeRepository,
    private val notificationDelegate: NotificationDelegate,
    private val jobsListDelegate: JobsListDelegate,
    private val logoutDelegate: LogoutDelegate,
    private val reqsDelegate: ReqsPhotosDelegate
) : BaseViewModel(), NotificationDelegate by notificationDelegate, LogoutDelegate by logoutDelegate,
    JobsListDelegate by jobsListDelegate, ReqsPhotosDelegate by reqsDelegate {

    val overallProgressState = SingleLiveEvent<FetchState>()

    fun getOverallProgress(isRefresh: Boolean) {
        ioJob {
            if (isRefresh) {
                homeRepository.deletePieChartData()
            }
            val overallProgressResponse = homeRepository.getOverallProgressLocally()
            if (overallProgressResponse?.openJobPercentage?.takeIf { it != 0.0 } != null || overallProgressResponse?.completedJobPercentage?.takeIf { it != 0.0 } != null) {
                overallProgressState.postValue(FetchState.Success(overallProgressResponse))
                return@ioJob
            }
            doNetworkCallAsync {
                homeRepository.getOverallProgress()
            }.awaitForResult().onSuccessResult { progressResponse ->
                if (progressResponse.isSucceeded) {
                    val overallProgressResult =
                        progressResponse.data.safeCast<OverallProgressResponse>()
                    overallProgressState.postValue(FetchState.Success(overallProgressResult))
                    overallProgressResult?.let {
                        homeRepository.saveOverallProgress(
                            overallProgressResponse = it
                        )
                    }
                }
            }.onFailureResult { errorResponse ->
                overallProgressState.postValue(
                    FetchState.Failure(errorResponse)
                )
            }
        }
    }

    fun getWrittenStatement(isRefresh: Boolean) {
        ioJob {
            if (isRefresh) {
                homeRepository.deleteWrittenStatement()
            }
            val writtenStatement = homeRepository.checkStatementTableCount()
            if (writtenStatement.isEmpty()) {
                doNetworkCallAsync {
                    homeRepository.getWrittenStatement()
                }.awaitForResult().onSuccessResult { wrtStatement ->
                    if (wrtStatement.isSucceeded) {
                        val writtenStatementResult =
                            wrtStatement.data.safeCast<WrittenStatementResponse>()
                        ioJob {
                            homeRepository.saveWrittenStatement(writtenStatementResponse = writtenStatementResult!!)
                        }
                    }
                }
            }
        }
    }

    fun areTablesNotEmpty(onResult: (Boolean) -> Unit) {
        viewModelScope.launch(coroutineContextProvider.io) {
            val reqsCountDeferred = async { homeRepository.getReqsCount() }
            val jobsCountDeferred = async { homeRepository.getJobsCount() }
            val isNotEmpty = reqsCountDeferred.await() > 0 && jobsCountDeferred.await() > 0
            onResult(isNotEmpty)
        }
    }
}