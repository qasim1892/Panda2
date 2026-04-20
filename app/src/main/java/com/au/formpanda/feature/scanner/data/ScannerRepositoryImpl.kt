/*
 * Copyright (c) 2023 Qasim Abbasi
 */

package com.au.formpanda.feature.scanner.data

import com.au.formpanda.application.AppDatabase
import com.au.formpanda.feature.requirements.presentation.model.CheckListPhoto
import javax.inject.Inject

class ScannerRepositoryImpl @Inject constructor(
    private val appDatabase: AppDatabase,
) : ScannerRepository {
    private val checkListPhotoDao = appDatabase.checkListPhotoDao()

    override suspend fun saveBarcodePhotoToLocal(photo: CheckListPhoto) {
        checkListPhotoDao.insertCheckListPhoto(photo)
    }

    override suspend fun getBarcodePhotos(jobId: Int, templateItemId: Int): List<CheckListPhoto> {
        return checkListPhotoDao.getBarcodePhotos(jobId = jobId, templateId = templateItemId)
    }
}