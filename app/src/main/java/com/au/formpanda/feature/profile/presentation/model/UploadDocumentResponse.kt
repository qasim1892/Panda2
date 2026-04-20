/*
 * Copyright (c) 2024 Qasim Abbasi
 */

package com.au.formpanda.feature.profile.presentation.model

data class UploadDocumentResponse(
    val documentTypeId: Int,
    val documents: List<Document>,
    val expiryDate: String,
    val issueDate: String,
    val userId: Int
)

data class Document(
    val documentTypeId: Int,
    val documentURL: String,
    val id: Int
)