/*
 * Copyright (c) 2023 Qasim Abbasi
 */

package com.au.formpanda.feature.profileselfie.presentation

import com.au.formpanda.base.BaseViewModel
import com.au.formpanda.feature.profile.data.ProfileDelegate
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject

@HiltViewModel
class SelfieViewModel @Inject constructor(
    profileDelegate: ProfileDelegate
) : BaseViewModel(), ProfileDelegate by profileDelegate