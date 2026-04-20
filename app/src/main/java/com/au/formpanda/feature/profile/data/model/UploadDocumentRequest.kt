/*
 * Copyright (c) 2024 Qasim Abbasi
 */

package com.au.formpanda.feature.profile.data.model

data class UploadDocumentRequest(
    val documentBase64List: List<DocumentBase64> = emptyList(),
    val documentTypeID: Int?=0,
    val expiryDate: String?,
    val issueDate: String?,
    val performedById: Int?,
    val userId: Int?
)

data class DocumentBase64(
    val documentTypeID: Int,
    val imageBase64: String?=null
)
