/*
 * Copyright (c) 2024 Qasim Abbasi
 */

package com.au.formpanda.feature.linkeddevices.ui

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.databinding.DataBindingUtil
import androidx.recyclerview.widget.AsyncListDiffer
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.RecyclerView
import com.au.formpanda.R
import com.au.formpanda.databinding.LayoutItemActiveDevicesBinding
import com.au.formpanda.extensions.safeUnwrap
import com.au.formpanda.feature.linkeddevices.presentation.model.ActiveDeviceResponse
import com.au.formpanda.interfaces.OnDialogClickListener
import com.au.formpanda.utils.Keys


class ActiveDevicesAdapter(private val listeners: OnDialogClickListener) :
    RecyclerView.Adapter<ActiveDevicesAdapter.ActiveDevicesViewHolder>() {

    inner class ActiveDevicesViewHolder(val binding: LayoutItemActiveDevicesBinding) :
        RecyclerView.ViewHolder(binding.root) {

        fun bind(data: ActiveDeviceResponse) {
            binding.deviceModel = data
            if (data.platform.contains(Keys.PLATFORM_ANDROID).safeUnwrap()) {
                binding.imgDevice.setImageResource(R.drawable.ic_android)
            } else {
                binding.imgDevice.setImageResource(R.drawable.ic_apple)
            }

            binding.root.setOnClickListener {
                listeners.onDialogClick(data.deviceId.safeUnwrap())
            }
        }
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ActiveDevicesViewHolder {
        val binding: LayoutItemActiveDevicesBinding = DataBindingUtil.inflate(
            LayoutInflater.from(parent.context), R.layout.layout_item_active_devices, parent, false
        )
        return ActiveDevicesViewHolder(binding)
    }

    override fun onBindViewHolder(holder: ActiveDevicesViewHolder, position: Int) {
        holder.bind(differ.currentList[position])
    }

    private val differCallback = object : DiffUtil.ItemCallback<ActiveDeviceResponse>() {
        override fun areItemsTheSame(oldItem: ActiveDeviceResponse, newItem: ActiveDeviceResponse) =
            oldItem.id == newItem.id

        override fun areContentsTheSame(
            oldItem: ActiveDeviceResponse, newItem: ActiveDeviceResponse
        ) = oldItem == newItem
    }
    val differ = AsyncListDiffer(this, differCallback)

    override fun getItemCount(): Int {
        return differ.currentList.size
    }

}