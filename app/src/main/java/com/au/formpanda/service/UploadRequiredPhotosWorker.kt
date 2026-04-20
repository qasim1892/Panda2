package com.au.formpanda.service

import android.content.Context
import androidx.hilt.work.HiltWorker
import androidx.work.WorkerParameters
import com.au.formpanda.common.BaseForegroundWorker
import com.au.formpanda.extensions.exceptionHandler
import com.au.formpanda.extensions.logCrashlytics
import com.au.formpanda.feature.starter.data.StarterDelegate
import com.au.formpanda.feature.starter.presentation.model.GetIdentifierResponse
import com.au.formpanda.utils.Keys.IDENTIFIER_LIST
import com.au.formpanda.utils.Utils.isConnectionOn
import com.google.common.reflect.TypeToken
import com.google.gson.Gson
import dagger.assisted.Assisted
import dagger.assisted.AssistedInject
import kotlinx.coroutines.CompletableDeferred
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Job
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.launch
import java.util.concurrent.CancellationException

@HiltWorker
class UploadRequiredPhotosWorker @AssistedInject constructor(
    @Assisted appContext: Context,
    @Assisted workerParams: WorkerParameters,
    private val starterDelegate: StarterDelegate
) : BaseForegroundWorker(appContext, workerParams), SyncCallback {

    private val jobResult = CompletableDeferred<Result>()
    private lateinit var workerScope: CoroutineScope
    override var userId = 0
    private var fetchAllRequiredPhotosJob: Job? = null

    override val context: Context
        get() = applicationContext

    override suspend fun executeWork(): Result = coroutineScope {
        try {
            workerScope = this
            if (isConnectionOn(context = context)) {
                val json = inputData.getString(key = IDENTIFIER_LIST)
                if (json.isNullOrEmpty()) return@coroutineScope Result.failure()
                val type = object : TypeToken<List<GetIdentifierResponse>>() {}.type
                val identifierList: ArrayList<GetIdentifierResponse> = Gson().fromJson(json, type)
                Result.success()
                fetchRequiredPhotos(identifierList = identifierList)
            }
            jobResult.await()
        } catch (ex: Exception) {
            if (ex is CancellationException) {
                throw ex
            }
            Result.retry()
        }
    }

    override fun onSyncFinished() {
        jobResult.complete(Result.success())
    }

    override fun onSyncFailed(error: String?) {
        jobResult.complete(Result.failure())
    }

    private fun fetchRequiredPhotos(identifierList: ArrayList<GetIdentifierResponse>) {
        if (fetchAllRequiredPhotosJob?.isActive == true) {
            return
        }
        fetchAllRequiredPhotosJob = workerScope.launch(exceptionHandler()) {
            try {
                starterDelegate.uploadRequiredImage(
                    coroutineScope = workerScope,
                    identifier = identifierList,
                    callback = this@UploadRequiredPhotosWorker
                )
            } finally {
                fetchAllRequiredPhotosJob = null
            }
        }
    }

    override fun getNotificationTitle(): String {
        return "Syncing..."
    }

    override fun getChannelId(): String {
        return "upload_required_photos_channel"
    }

    override fun getChannelName(): String {
        return "uploaded Required Photos Processing"
    }
}
