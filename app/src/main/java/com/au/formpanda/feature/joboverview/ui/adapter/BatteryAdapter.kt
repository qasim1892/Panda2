/*
 * Copyright (c) 2023 Qasim Abbasi
 */

package com.au.formpanda.feature.joboverview.ui.adapter

import android.content.Context
import android.os.Build
import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.annotation.RequiresApi
import androidx.databinding.DataBindingUtil
import androidx.recyclerview.widget.RecyclerView
import com.au.formpanda.R
import com.au.formpanda.common.BaseViewHolder
import com.au.formpanda.databinding.LayoutItemBatteryBinding
import com.au.formpanda.extensions.diffList
import com.au.formpanda.extensions.getScreenWidth
import com.au.formpanda.extensions.setCustomWidthPercentage
import com.au.formpanda.feature.joboverview.presentation.model.JobBattery

class BatteryAdapter(private val context: Context?) :
    RecyclerView.Adapter<BatteryAdapter.InverterViewHolder>() {
    private var screenWidth = 0
    private var jobBatteries: List<JobBattery> = arrayListOf()

    inner class InverterViewHolder(val binding: LayoutItemBatteryBinding) :
        BaseViewHolder<JobBattery>(binding) {

        override fun bind(item: JobBattery) {
            binding.batteryModel = item
        }
    }

    @RequiresApi(Build.VERSION_CODES.R)
    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): InverterViewHolder {

        screenWidth = context.getScreenWidth()

        val binding: LayoutItemBatteryBinding = DataBindingUtil.inflate(
            LayoutInflater.from(parent.context), R.layout.layout_item_battery, parent, false
        )
        return InverterViewHolder(binding = binding)
    }

    @RequiresApi(Build.VERSION_CODES.R)
    override fun onBindViewHolder(holder: InverterViewHolder, position: Int) {
        val items = jobBatteries[position]
        if (jobBatteries.size > 1) {
            holder.binding.root.setCustomWidthPercentage(screenWidth = screenWidth, percentage = 1.22)
        }
        holder.bind(item = items)
    }

    override fun getItemCount(): Int {
        return jobBatteries.size
    }

    fun setItems(updatedJobInverterList: List<JobBattery>) {
        val diffResult = diffList(jobBatteries, updatedJobInverterList) { a, b -> a.id != b.id }
        jobBatteries = updatedJobInverterList
        diffResult.dispatchUpdatesTo(this)
    }
}