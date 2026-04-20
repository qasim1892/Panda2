/*
 * Copyright (c) Qasim Abbasi 2023.
 */

package com.au.formpanda.feature.notification.ui

import android.os.Bundle
import android.view.View
import androidx.activity.OnBackPressedCallback
import androidx.fragment.app.viewModels
import androidx.lifecycle.lifecycleScope
import androidx.lifecycle.viewModelScope
import androidx.navigation.fragment.findNavController
import androidx.navigation.fragment.navArgs
import com.au.formpanda.R
import com.au.formpanda.base.BaseFragment
import com.au.formpanda.databinding.FragmentNotificationBinding
import com.au.formpanda.extensions.gone
import com.au.formpanda.extensions.safeUnwrap
import com.au.formpanda.extensions.setSafeText
import com.au.formpanda.extensions.setupOnBackPressedCallback
import com.au.formpanda.extensions.showBottomSheetFragment
import com.au.formpanda.extensions.visible
import com.au.formpanda.feature.notification.data.model.NotificationRequestModel
import com.au.formpanda.feature.notification.presentation.NotificationViewModel
import com.au.formpanda.feature.notification.presentation.model.Notification
import com.au.formpanda.interfaces.NotificationClickListener
import com.au.formpanda.interfaces.OnClickListener
import com.au.formpanda.utils.Keys
import com.au.formpanda.utils.Utils
import com.au.formpanda.utils.enums.NotificationCategory
import dagger.hilt.android.AndroidEntryPoint
import kotlinx.coroutines.launch

@AndroidEntryPoint
class NotificationFragment :
    BaseFragment<FragmentNotificationBinding>(R.layout.fragment_notification),
    NotificationClickListener, OnClickListener {

    private lateinit var notificationAdapter: NotificationAdapter
    private val args: NotificationFragmentArgs by navArgs()
    private lateinit var notificationArray: List<Notification>
    private val notificationViewModel: NotificationViewModel by viewModels()
    private var onBackPressedCallback: OnBackPressedCallback? = null
    private var userId: Int = 0

    override fun init() {
        backPress()
    }

    override fun onBind() {
        notificationArray = args.notificationList.asList()
        setNotificationAdapter(notificationList = notificationArray)
        binding?.apply {
            topHeader.clickListener = this@NotificationFragment
            topHeader.tvWelcome.setSafeText(getString(R.string.notifications))
            adapter = notificationAdapter
        }
    }

    override fun setupObservers() = Unit
    private fun setNotificationAdapter(notificationList: List<Notification>?) {
        notificationAdapter = NotificationAdapter(this)
        if (notificationList?.size.safeUnwrap() > 0) {
            setViewsVisibility(isVisible = true)
            notificationAdapter.setItems(notificationList.safeUnwrap())
        } else {
            setViewsVisibility(isVisible = false)
        }
    }

    override fun onClick(view: View) {
        when (view.id) {
            R.id.img_back -> {
                onBackPressedCallback?.handleOnBackPressed()
            }
        }
    }

    private fun setViewsVisibility(isVisible: Boolean) {
        when (isVisible) {
            true -> {
                binding?.tvNoNotification?.gone()
                binding?.tvNoNotificationDetails?.gone()
                binding?.scrollView?.visible()
            }

            false -> {
                binding?.tvNoNotification?.visible()
                binding?.tvNoNotificationDetails?.visible()
                binding?.scrollView?.gone()
            }
        }
    }

    private fun getNotifications(id: Int) {
        lifecycleScope.launch(notificationViewModel.coroutineContextProvider.io) {
            userId = notificationViewModel.getUserId()
            notificationViewModel.getNotifications(
                viewModelScope = notificationViewModel.viewModelScope,
                apiCallJobs = notificationViewModel.apiCallJobs,
                isRefresh = true,
                notificationRequestModel = NotificationRequestModel(
                    category = NotificationCategory.NOTIFICATION.value,
                    id = id,
                    userId = userId,
                )
            )
        }

    }

    override fun onItemClick(id: Int, position: Int) {
        if (Utils.isConnectionOn(context = requireContext())) {
            getNotifications(id = id)
        }
        val bundle = Bundle()
        val notification = Notification(
            id = id,
            description = notificationArray[position].description,
            title = notificationArray[position].title,
            hasRead = true,
            startDate = notificationArray[position].startDate.safeUnwrap()
        )
        bundle.putParcelable(Keys.NOTIFICATION_DETAILS, notification)
        childFragmentManager.showBottomSheetFragment(bottomSheetFragment = NotificationDetailFragment(),
            tag = getString(R.string.notification_details),
            bundle = bundle,
            configureBottomSheet = {})
    }

    private fun backPress() {
        onBackPressedCallback = setupOnBackPressedCallback {
            findNavController().popBackStack()
        }
    }

    override fun onResume() {
        super.onResume()
        if (!isAutoTimeEnabled(context = requireContext())) {
            showAutoTimeAlert()
        }
    }
    override fun onDestroyView() {
        super.onDestroyView()
        binding = null
    }
}