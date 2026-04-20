/*
 * Copyright (c) 2024 Qasim Abbasi
 */

package com.au.formpanda.feature.requirements.presentation.model

import android.os.Parcelable
import kotlinx.parcelize.Parcelize

@Parcelize
data class UploadPhotoResponse(
    val uploadResponse: ArrayList<CheckListPhoto>? = arrayListOf()
) : Parcelable
