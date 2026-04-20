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
import com.au.formpanda.databinding.LayoutItemInverterBinding
import com.au.formpanda.extensions.diffList
import com.au.formpanda.extensions.getScreenWidth
import com.au.formpanda.extensions.setCustomWidthPercentage
import com.au.formpanda.feature.joboverview.presentation.model.JobInverter

class InverterAdapter(private val context: Context?) :
    RecyclerView.Adapter<InverterAdapter.InverterViewHolder>() {
    private var screenWidth = 0
    private var jobInverterList: List<JobInverter> = arrayListOf()

    inner class InverterViewHolder(val binding: LayoutItemInverterBinding) :
        BaseViewHolder<JobInverter>(binding) {
        override fun bind(item: JobInverter) {
            binding.inverterModel = item
        }
    }

    @RequiresApi(Build.VERSION_CODES.R)
    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): InverterViewHolder {
        // get screen width
        screenWidth = context.getScreenWidth()

        val binding: LayoutItemInverterBinding = DataBindingUtil.inflate(
            LayoutInflater.from(parent.context), R.layout.layout_item_inverter, parent, false
        )
        return InverterViewHolder(binding = binding)
    }

    @RequiresApi(Build.VERSION_CODES.R)
    override fun onBindViewHolder(holder: InverterViewHolder, position: Int) {
        val items =jobInverterList[position]
        if (jobInverterList.size > 1) {
            holder.binding.root.setCustomWidthPercentage(screenWidth = screenWidth, percentage = 1.22)
        }
        holder.bind(item = items)
    }

    override fun getItemCount(): Int {
        return jobInverterList.size
    }

    fun setItems(updatedJobInverterList: List<JobInverter>) {
        val diffResult = diffList(jobInverterList, updatedJobInverterList) { a, b -> a.id != b.id }
        jobInverterList = updatedJobInverterList
        diffResult.dispatchUpdatesTo(this)
    }
}