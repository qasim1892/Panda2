/*
 * Copyright (c) 2024 Qasim Abbasi
 */

package com.au.formpanda.feature.requirements.data.model

data class DownloadZipRequest(
    val downloadByJobChecklistItemID: Boolean=false,
    val downloadByPhotoID: Boolean,
    val downloadCompleteVisitPhotos: Boolean=false,
    val isResourcesPhoto: Boolean=false,
    val jobChecklistItemIds: List<Int> = emptyList(),
    val jobID: Int,
    val jobVisitID: Int,
    val performedById: Int,
    val photoIDs: List<Int>,
    val referencePhotoIds: List<Int> = emptyList()
)