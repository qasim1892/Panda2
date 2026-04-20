/*
 * Copyright (c) 2024 Qasim Abbasi
 */

package com.au.formpanda.feature.license.presentation.model

data class LicenseImageFunctions(
    val setFrontImage: (String) -> Unit,
    val setBackImage: (String) -> Unit,
    val getFrontImage: () -> String?,
    val getBackImage: () -> String?,
    val documentTypeId: Int,
    val documentTypeIdFront: Int,
    val documentTypeIdBack: Int,
    val setIssueDate: (String) -> Unit,
    val getIssueDate: () -> String,
    val setExpiryDate: (String) -> Unit,
    val getExpiryDate: () -> String,
)