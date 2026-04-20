/*
 * Copyright (c) 2024 Qasim Abbasi
 */

package com.au.formpanda.feature.requirements.presentation.model

data class ReqsItems(
    val checkListClassTypeID: Int,
    val itemName: String,
    val isAllowFromGallery: Boolean,
    val templateId: Int,
    val selfieTypeId: Int? = null,
    val itemCount: Int? = 0,
    val timeIntervals: Long? = 0L,
    val requiredUploadCount: Int? = 0,
    val resolution: Int? = 0
)
