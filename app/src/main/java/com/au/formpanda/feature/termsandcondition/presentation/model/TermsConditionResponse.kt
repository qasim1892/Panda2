/*
 * Copyright (c) 2023 Qasim Abbasi
 */

package com.au.formpanda.feature.termsandcondition.presentation.model

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "terms_&_conditions")
data class TermsConditionResponse(
    @PrimaryKey val id: Int?,
    val description: String?,
    val heading: String?,
    val createdBy: Int?,
    val isActive: Boolean?,
    val updatedBy: Int?
)

