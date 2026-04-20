/*
 * Copyright (c) 2024 Qasim Abbasi
 */

package com.au.formpanda.feature.resources.presentation.model

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity("resource")
data class ResourceResponse(
    @PrimaryKey val id: Int?,
    val jobID: Int?,
    val description: String? = "",
    val photoURL: String? = "",
    val title: String? = "",
)