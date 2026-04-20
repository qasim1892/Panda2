/*
 * Copyright (c) Qasim Abbasi 2023.
 */

package com.au.formpanda.feature.notification.ui

import android.view.View
import android.view.ViewGroup
import com.au.formpanda.R
import com.au.formpanda.base.BaseBottomSheetFragment
import com.au.formpanda.databinding.FragmentNotificationDetailsBinding
import com.au.formpanda.extensions.parcelable
import com.au.formpanda.extensions.screenPixels
import com.au.formpanda.feature.notification.presentation.model.Notification
import com.au.formpanda.interfaces.OnClickListener
import com.au.formpanda.utils.Keys.NOTIFICATION_DETAILS
import dagger.hilt.android.AndroidEntryPoint

@AndroidEntryPoint
class NotificationDetailFragment :
    BaseBottomSheetFragment<FragmentNotificationDetailsBinding>(R.layout.fragment_notification_details),
    OnClickListener {
    override fun init()=Unit

    override fun onBind() {
        binding?.itemClick = this
        val notification = requireArguments().parcelable<Notification>(NOTIFICATION_DETAILS)
        binding?.notificationModel = notification
    }

    override fun setupObservers()=Unit

    override fun onStart() {
        super.onStart()
        val sheetContainer = requireView().parent as? ViewGroup ?: return
        sheetContainer.layoutParams.height = ViewGroup.LayoutParams.MATCH_PARENT
        context?.let { dialog?.screenPixels(0.7F, 1.0F, it) }
    }

    override fun onClick(view: View) {
        when (view.id) {
            R.id.close -> {
                dismiss()
            }
        }
    }
}