/*
 * Copyright (c) 2023 Qasim Abbasi
 */

package com.au.formpanda.feature.notification.presentation

import com.au.formpanda.base.BaseViewModel
import com.au.formpanda.feature.notification.data.NotificationDelegate
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject

@HiltViewModel
class NotificationViewModel @Inject constructor(
    private val notificationDelegate: NotificationDelegate
) : BaseViewModel(), NotificationDelegate by notificationDelegate