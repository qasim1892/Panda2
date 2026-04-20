package com.au.formpanda.di

import android.content.Context
import androidx.work.ListenableWorker
import androidx.work.WorkerFactory
import androidx.work.WorkerParameters
import com.au.formpanda.feature.home.data.HomeRepository
import com.au.formpanda.service.JobProcessingWorker
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent

@Module
@InstallIn(SingletonComponent::class)
object WorkerModule {

    @Provides
    fun provideWorkerFactory(
        homeRepository: HomeRepository
    ): WorkerFactory {
        return object : WorkerFactory() {
            override fun createWorker(
                appContext: Context,
                workerClassName: String,
                workerParameters: WorkerParameters
            ): ListenableWorker? {
                return when (workerClassName) {
                    JobProcessingWorker::class.java.name ->
                        JobProcessingWorker(
                            appContext,
                            workerParameters,
                            homeRepository
                        )
                    else -> null
                }
            }
        }
    }
}