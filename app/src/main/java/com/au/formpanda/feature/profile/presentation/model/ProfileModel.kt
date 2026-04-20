/*
 * Copyright (c) 2024 Qasim Abbasi
 */

package com.au.formpanda.feature.profile.presentation.model

import com.au.formpanda.utils.enums.ProfileKeys

data class ProfileModel(
    val title: String,
    val desc: String,
    val icon: Int,
    val bgColor:Int,
    val profileKeys: ProfileKeys
)
