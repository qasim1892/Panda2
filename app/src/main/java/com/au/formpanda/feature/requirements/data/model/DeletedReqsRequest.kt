/*
 * Copyright (c) 2024 Qasim Abbasi
 */

package com.au.formpanda.feature.requirements.data.model


data class DeleteRequest(
    val defaultVisitPhotos: List<DeleteRequestItem?>? = null
)

data class DeleteRequestItem(
    val jobId: Int? = null,
    val photoIds: List<Int?>? = null
)