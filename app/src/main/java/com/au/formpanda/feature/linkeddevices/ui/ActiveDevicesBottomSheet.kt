/*
 * Copyright (c) 2024 Qasim Abbasi
 */

package com.au.formpanda.feature.linkeddevices.ui

import android.view.View
import androidx.fragment.app.viewModels
import com.au.formpanda.R
import com.au.formpanda.base.BaseBottomSheetFragment
import com.au.formpanda.common.FetchState
import com.au.formpanda.databinding.DialogActiveDevicesBinding
import com.au.formpanda.extensions.cast
import com.au.formpanda.extensions.gone
import com.au.formpanda.extensions.observe
import com.au.formpanda.extensions.safeUnwrap
import com.au.formpanda.extensions.screenPixels
import com.au.formpanda.extensions.setSafeText
import com.au.formpanda.extensions.toStringOrEmpty
import com.au.formpanda.extensions.visible
import com.au.formpanda.feature.linkeddevices.presentation.ActiveDevicesViewModel
import com.au.formpanda.feature.linkeddevices.presentation.model.ActiveDeviceResponse
import com.au.formpanda.interfaces.OnClickListener
import com.au.formpanda.interfaces.OnDialogClickListener
import com.au.formpanda.utils.Utils
import dagger.hilt.android.AndroidEntryPoint

@AndroidEntryPoint
class ActiveDevicesBottomSheet :
    BaseBottomSheetFragment<DialogActiveDevicesBinding>(R.layout.dialog_active_devices),
    OnDialogClickListener, OnClickListener {

    private lateinit var activeDevicesAdapter: ActiveDevicesAdapter
    private var dialogClickListener: OnDialogClickListener? = null
    private val viewModel: ActiveDevicesViewModel by viewModels()

    override fun init() {
        activeDevicesAdapter = ActiveDevicesAdapter(this)
        if (Utils.isConnectionOn(context = requireContext())) {
            viewModel.getDevicesList(isRefresh = true)
        } else {
            viewModel.getDevicesList(isRefresh = false)
        }
    }

    override fun onBind() {
        binding?.adapter = activeDevicesAdapter
        binding?.clickListener = this
    }

    override fun onStart() {
        super.onStart()
        context?.let { dialog?.screenPixels(1.0F, 1.0F, it) }
    }

    fun setClickListener(listener: OnDialogClickListener?) {
        if (listener != null) {
            dialogClickListener = listener
        }
    }

    private fun viewState(isShow: Boolean, stateValue: String = getString(R.string.loading)) {
        binding?.apply {
            if (isShow) {
                tvLoad.gone()
                recyclerviewDevices.visible()
                tvConnectedDevices.visible()
                tvToAccess.visible()
            } else {
                tvLoad.visible()
                tvLoad.setSafeText(text = stateValue)
                recyclerviewDevices.gone()
                tvConnectedDevices.gone()
                tvToAccess.gone()
            }
        }
    }

    override fun setupObservers() {
        observe(viewModel.devicesResponseState, ::activeDevicesResponse)
    }

    private fun activeDevicesResponse(fetchState: FetchState) {
        when (fetchState) {
            is FetchState.Loading -> Unit
            is FetchState.Success<*> -> {
                hideProgressBar()
                fetchState.data?.cast<List<ActiveDeviceResponse>> { response ->
                    if (response.size.safeUnwrap() > 0) {
                        viewState(isShow = true)
                        activeDevicesAdapter.differ.submitList(response)
                        if (response.size.safeUnwrap() == 1) {
                            binding?.tvConnectedDevices?.setSafeText(
                                getString(
                                    R.string.device_is_connected,
                                    response.size.toStringOrEmpty()
                                )
                            )
                        } else {
                            binding?.tvConnectedDevices?.setSafeText(
                                getString(
                                    R.string.devices_are_connected,
                                    response.size.toStringOrEmpty()
                                )
                            )
                        }
                    } else {
                        viewState(
                            isShow = false, stateValue = getString(R.string.no_device_found)
                        )
                    }
                }
            }

            is FetchState.Failure -> {
                hideProgressBar()
                viewState(
                    isShow = false, stateValue = getString(R.string.no_device_found)
                )
            }
        }
    }

    override fun onDialogClick(deviceId: String) {
        viewModel.deleteDevices(device = deviceId)
        dialogClickListener?.onDialogClick(deviceId = deviceId)
        dialog?.dismiss()
    }

    override fun onClick(view: View) {
        when (view.id) {
            R.id.close -> {
                dismiss()
            }
        }
    }

}
