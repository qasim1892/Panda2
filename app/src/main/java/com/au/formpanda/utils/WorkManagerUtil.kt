package com.au.formpanda.utils

import android.content.Context
import androidx.work.BackoffPolicy
import androidx.work.Constraints
import androidx.work.Data
import androidx.work.ExistingWorkPolicy
import androidx.work.ListenableWorker
import androidx.work.OneTimeWorkRequest
import androidx.work.OutOfQuotaPolicy
import androidx.work.WorkManager
import java.util.concurrent.TimeUnit

object WorkManagerUtil {

    fun <T : ListenableWorker> enqueueOneTimeWork(
        context: Context,
        workerClass: Class<T>,
        uniqueWorkName: String,
        inputData: Data? = null,
        constraints: Constraints? = null,
        existingWorkPolicy: ExistingWorkPolicy = ExistingWorkPolicy.KEEP,
        isExpedited: Boolean = false,
        backoffPolicy: BackoffPolicy = BackoffPolicy.LINEAR,
        backoffDelay: Long = 10,
        backoffTimeUnit: TimeUnit = TimeUnit.SECONDS
    ) {

        val builder = OneTimeWorkRequest.Builder(workerClass)

        inputData?.let { builder.setInputData(it) }

        constraints?.let { builder.setConstraints(it) }

        if (isExpedited) {
            builder.setExpedited(
                OutOfQuotaPolicy.RUN_AS_NON_EXPEDITED_WORK_REQUEST
            )
        }

        builder.setBackoffCriteria(
            backoffPolicy, backoffDelay, backoffTimeUnit
        )

        val workRequest = builder.build()

        WorkManager.getInstance(context.applicationContext).enqueueUniqueWork(
            uniqueWorkName, existingWorkPolicy, workRequest
        )
    }
}