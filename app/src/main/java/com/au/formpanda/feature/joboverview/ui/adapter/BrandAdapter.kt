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
import com.au.formpanda.databinding.LayoutItemSystemBrandBinding
import com.au.formpanda.extensions.diffList
import com.au.formpanda.extensions.getScreenWidth
import com.au.formpanda.extensions.setCustomWidthPercentage
import com.au.formpanda.feature.joboverview.presentation.model.JobSystemBrand

class BrandAdapter(private val context: Context?) :
    RecyclerView.Adapter<BrandAdapter.BrandViewHolder>() {
    private var jobBrandList: List<JobSystemBrand> = arrayListOf()
    private var screenWidth = 0
    inner class BrandViewHolder(val binding: LayoutItemSystemBrandBinding) :
        BaseViewHolder<JobSystemBrand>(binding) {
        override fun bind(item: JobSystemBrand) {
            binding.brandModel = item
        }
    }

    @RequiresApi(Build.VERSION_CODES.R)
    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): BrandViewHolder {
        screenWidth = context.getScreenWidth()
        val binding: LayoutItemSystemBrandBinding = DataBindingUtil.inflate(
            LayoutInflater.from(parent.context), R.layout.layout_item_system_brand, parent, false
        )
        return BrandViewHolder(binding = binding)
    }

    @RequiresApi(Build.VERSION_CODES.R)
    override fun onBindViewHolder(holder: BrandViewHolder, position: Int) {
        val items = jobBrandList[position]
        if (jobBrandList.size > 1) {
            holder.binding.root.setCustomWidthPercentage(screenWidth = screenWidth, percentage = 1.22)
        }
        holder.bind(item = items)
    }


    override fun getItemCount(): Int {
        return jobBrandList.size
    }

    fun setItems(newJobBrandList: List<JobSystemBrand>) {
        val diffResult = diffList(jobBrandList, newJobBrandList) { a, b -> a.id != b.id }
        jobBrandList = newJobBrandList
        diffResult.dispatchUpdatesTo(this)
    }

}