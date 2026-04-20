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
import com.au.formpanda.databinding.LayoutItemSolarPanelBinding
import com.au.formpanda.extensions.diffList
import com.au.formpanda.extensions.getScreenWidth
import com.au.formpanda.extensions.setCustomWidthPercentage
import com.au.formpanda.feature.joboverview.presentation.model.JobPanel

class SolarAdapter(private val context: Context?) :
    RecyclerView.Adapter<SolarAdapter.SolarViewHolder>() {
    private var jobPanelList: List<JobPanel> = arrayListOf()
    private var screenWidth = 0

    inner class SolarViewHolder(val binding: LayoutItemSolarPanelBinding) :
        BaseViewHolder<JobPanel>(binding) {
        override fun bind(item: JobPanel) {
            binding.pannelModel = item
        }
    }

    @RequiresApi(Build.VERSION_CODES.R)
    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): SolarViewHolder {
        screenWidth = context.getScreenWidth()
        val binding: LayoutItemSolarPanelBinding = DataBindingUtil.inflate(
            LayoutInflater.from(parent.context), R.layout.layout_item_solar_panel, parent, false
        )
        return SolarViewHolder(binding = binding)
    }

    @RequiresApi(Build.VERSION_CODES.R)
    override fun onBindViewHolder(holder: SolarViewHolder, position: Int) {
        val items = jobPanelList[position]
        if (jobPanelList.size > 1) {
            holder.binding.root.setCustomWidthPercentage(
                screenWidth = screenWidth, percentage = 1.22
            )
        }
        holder.bind(item = items)
    }

    override fun getItemCount(): Int {
        return jobPanelList.size
    }

    fun setItems(newJobPanelList: List<JobPanel>) {
        val diffResult = diffList(jobPanelList, newJobPanelList) { a, b -> a.id != b.id }
        jobPanelList = newJobPanelList
        diffResult.dispatchUpdatesTo(this)
    }

}