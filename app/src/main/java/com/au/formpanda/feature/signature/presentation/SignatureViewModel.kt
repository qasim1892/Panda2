/*
 * Copyright (c) 2023 Qasim Abbasi
 */

package com.au.formpanda.feature.signature.presentation

import com.au.formpanda.base.BaseViewModel
import com.au.formpanda.feature.requirements.data.ReqsPhotosDelegate
import com.au.formpanda.feature.profile.data.ProfileDelegate
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject

@HiltViewModel
class SignatureViewModel @Inject constructor(
    private val checklistPhotosDelegate: ReqsPhotosDelegate,
    private val profileDelegate: ProfileDelegate,
    ) : BaseViewModel(), ReqsPhotosDelegate by checklistPhotosDelegate,
    ProfileDelegate by profileDelegate