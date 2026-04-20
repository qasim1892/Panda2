package com.au.formpanda.feature.scanner.presentation

import com.au.formpanda.base.BaseViewModel
import com.au.formpanda.extensions.ioJob
import com.au.formpanda.feature.requirements.data.ReqsPhotosDelegate
import com.au.formpanda.feature.requirements.presentation.model.CheckListPhoto
import com.au.formpanda.feature.scanner.data.ScannerRepository
import com.au.formpanda.feature.starter.data.StarterDelegate
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import javax.inject.Inject

@HiltViewModel
class ScannerViewModel @Inject constructor(
    private val checklistPhotosDelegate: ReqsPhotosDelegate,
    private val scannerRepository: ScannerRepository,private val starterDelegate: StarterDelegate
) : BaseViewModel(), ReqsPhotosDelegate by checklistPhotosDelegate,StarterDelegate by starterDelegate {

    fun getBarkoderKey(): String {
        return runBlocking(Dispatchers.IO) {
            preferences.getBarkoderKey().first() ?: ""
        }

    }

    fun saveBarcodePhotoToLocal(photo: CheckListPhoto) {
        ioJob {
            scannerRepository.saveBarcodePhotoToLocal(photo = photo)
        }
    }

    fun getBarcodeRegex(): String {
        return runBlocking(Dispatchers.IO) {
            preferences.getBarcodeRegex().first() ?: ""
        }
    }

    suspend fun getBarcodePhotos(jobId: Int, templateId: Int): List<CheckListPhoto> {
        return scannerRepository.getBarcodePhotos(jobId = jobId, templateItemId = templateId)
    }
}