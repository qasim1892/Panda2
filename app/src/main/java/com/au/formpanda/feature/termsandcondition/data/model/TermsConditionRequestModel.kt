/*
 * Copyright (c) 2023 Qasim Abbasi
 */

package com.au.formpanda.feature.termsandcondition.data.model

data class TermsConditionRequestModel(
    val userID: Int, val termsID: Int, val createdBy: Int, val isActive: Boolean
)
