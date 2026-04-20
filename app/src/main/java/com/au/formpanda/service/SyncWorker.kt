package com.au.formpanda.service

import android.content.Context
import androidx.hilt.work.HiltWorker
import androidx.work.WorkerParameters
import com.au.formpanda.application.AppDatabase
import com.au.formpanda.common.BaseForegroundWorker
import com.au.formpanda.common.FetchState
import com.au.formpanda.data.roomdb.LoginUserDetailsDao
import com.au.formpanda.extensions.exceptionHandler
import com.au.formpanda.extensions.isHttpUrl
import com.au.formpanda.extensions.safeCast
import com.au.formpanda.extensions.safeUnwrap
import com.au.formpanda.feature.requirements.data.ReqsPhotosDelegate
import com.au.formpanda.feature.requirements.data.model.DeleteRequest
import com.au.formpanda.feature.requirements.data.model.DeleteRequestItem
import com.au.formpanda.feature.requirements.presentation.model.CheckListPhoto
import com.au.formpanda.network.response.SuccessResponse
import com.au.formpanda.utils.Utils.isConnectionOn
import dagger.assisted.Assisted
import dagger.assisted.AssistedInject
import kotlinx.coroutines.CompletableDeferred
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Job
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch

@HiltWorker
class SyncWorker @AssistedInject constructor(
    @Assisted appContext: Context,
    @Assisted workerParams: WorkerParameters,
    private val reqsPhotosDelegate: ReqsPhotosDelegate,
    private val appDatabase: AppDatabase,
    private val loginUserDetailsDao: LoginUserDetailsDao
) : BaseForegroundWorker(appContext, workerParams), SyncCallback {

    private val jobResult = CompletableDeferred<Result>()
    private lateinit var workerScope: CoroutineScope

    private val apiCallJobs: MutableList<Job> = mutableListOf()
    private var offlineDeletedPhotosList: ArrayList<CheckListPhoto> = arrayListOf()
    private var onlinePhotosToDeleteIds: MutableList<Int> = mutableListOf()
    override var userId = 0
    private var deleteRequestJob: Job? = null
    private var deleteResponseObserverJob: Job? = null
    private val deleteRequestChannel = Channel<DeleteRequest>(capacity = Channel.CONFLATED)
    private var fetchAllOfflinePhotosJob: Job? = null

    override val context: Context
        get() = applicationContext

    override suspend fun executeWork(): Result = coroutineScope {
        try {
            workerScope = this
            userId = loginUserDetailsDao.getLoggedInUserId() ?: 0
            if (userId == 0) {
                return@coroutineScope Result.failure()
            }

            clearAllLists()
            observeDeleteResponseFlow()
            processDeleteRequests()

            if (isConnectionOn(context)) {
                fetchOfflineDeletedPhotos()
            }
            jobResult.await()
        } catch (ex: Exception) {
            if (ex is java.util.concurrent.CancellationException) {
                throw ex
            }
            Result.retry()
        }
    }

    override fun onSyncFinished() {
        cleanup()
        jobResult.complete(Result.success())
    }

    override fun onSyncFailed(error: String?) {
        cleanup()
        // Determine if we should retry based on error
        jobResult.complete(Result.failure())
    }

    private fun cleanup() {
        apiCallJobs.forEach { it.cancel() }
        apiCallJobs.clear()

        deleteResponseObserverJob?.cancel()
        deleteRequestJob?.cancel()

        fetchAllOfflinePhotosJob?.cancel()
    }

    // --- Logic from SyncService ---

    private fun clearAllLists() {
        offlineDeletedPhotosList.clear()
        onlinePhotosToDeleteIds.clear()
    }

    private fun observeDeleteResponseFlow() {
        if (deleteResponseObserverJob?.isActive == true) {
            return
        }

        deleteResponseObserverJob = workerScope.launch(exceptionHandler()) {
            reqsPhotosDelegate.deleteCheckListPhotosResponseStateForSync.collect { fetchState ->
                when (fetchState) {
                    is FetchState.Success<*> -> {
                        val response = fetchState.data.safeCast<SuccessResponse<Any>>()
                        if (response?.isSucceeded == true) {
                            val syncedPhotoIds = (response.data.safeCast<List<Map<String, Any>>>()
                                ?: emptyList()).filter { it["isSynced"] == true }
                                .flatMap { it["photoIds"].safeCast<List<Int>>() ?: emptyList() }

                            appDatabase.checkListPhotoDao()
                                .updateIsSyncAndIsDeletedStatusByIds(ids = syncedPhotoIds)
                            fetchAllOfflinePhotos()
                        } else {
                            onSyncFailed()
                        }
                    }

                    is FetchState.Failure -> onSyncFailed()
                    is FetchState.Loading -> Unit
                }
            }
        }
    }

    private fun processDeleteRequests() {
        if (deleteRequestJob?.isActive == true) return

        deleteRequestJob = workerScope.launch {
            for (deleteRequest in deleteRequestChannel) {
                reqsPhotosDelegate.deleteCheckListPhotosForSync(
                    coroutineScope = workerScope,
                    callback = this@SyncWorker,
                    apiCallJobs = apiCallJobs,
                    deleteChecklistRequest = deleteRequest
                )

                reqsPhotosDelegate.deleteCheckListPhotosResponseStateForSync.first {
                    it is FetchState.Success<*> || it is FetchState.Failure
                }
            }
        }
    }

    private suspend fun fetchOfflineDeletedPhotos() {
        if (!isConnectionOn(context)) {
            onSyncFailed()
            return
        }

        onlinePhotosToDeleteIds.clear()
        val offlineDeletedPhotos = appDatabase.checkListPhotoDao().getAllOfflineDeletedPhotosList()
        offlineDeletedPhotosList =
            offlineDeletedPhotos.filter { !it.isSync }.safeCast<ArrayList<CheckListPhoto>>()
                ?: arrayListOf()

        if (offlineDeletedPhotosList.isEmpty()) {
            fetchAllOfflinePhotos()
            return
        }

        onlinePhotosToDeleteIds =
            offlineDeletedPhotosList.filter { it.photoURL?.isHttpUrl() == true }
                .map { it.id.safeUnwrap() }.safeCast<MutableList<Int>>() ?: mutableListOf()

        if (isConnectionOn(context)) {
            if (onlinePhotosToDeleteIds.isNotEmpty()) {
                val filteredOfflinePhotos = offlineDeletedPhotosList.filter { photo ->
                    onlinePhotosToDeleteIds.contains(photo.id)
                }.toCollection(ArrayList())

                val deleteRequest =
                    createDeleteRequest(offlineDeletedPhotosList = filteredOfflinePhotos)
                deleteRequestChannel.trySend(deleteRequest)
            } else {
                fetchAllOfflinePhotos()
            }
        } else {
            onSyncFailed()
        }
    }

    private fun createDeleteRequest(offlineDeletedPhotosList: ArrayList<CheckListPhoto>): DeleteRequest {
        val deleteRequestItems =
            offlineDeletedPhotosList.filter { it.isDeleted && it.jobID != null }
                .groupBy { it.jobID }.map { (jobId, photos) ->
                    DeleteRequestItem(
                        jobId = jobId!!, photoIds = photos.map { it.id }.toCollection(ArrayList())
                    )
                }

        return DeleteRequest(defaultVisitPhotos = deleteRequestItems)
    }

    private fun fetchAllOfflinePhotos() {
        if (fetchAllOfflinePhotosJob?.isActive == true) {
            return
        }
        fetchAllOfflinePhotosJob = workerScope.launch(exceptionHandler()) {
            try {
                reqsPhotosDelegate.getAllOfflinePhotos(
                    callback = this@SyncWorker, coroutineScope = workerScope
                )
            } finally {
                fetchAllOfflinePhotosJob = null
            }
        }
    }
    override fun getNotificationTitle(): String {
        return "Syncing..."
    }

    override fun getChannelId(): String {
        return "sync_processing_channel"
    }

    override fun getChannelName(): String {
        return "Sync Processing"
    }
}
