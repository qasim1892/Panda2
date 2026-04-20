/*
 * Copyright (c) 2023 Qasim Abbasi
 */

package com.au.formpanda.feature.scanner.data

import com.au.formpanda.feature.requirements.presentation.model.CheckListPhoto

interface ScannerRepository {
    suspend fun saveBarcodePhotoToLocal(photo: CheckListPhoto)
    suspend fun getBarcodePhotos(jobId: Int, templateItemId: Int): List<CheckListPhoto>
}