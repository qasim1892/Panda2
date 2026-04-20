/*
 * Copyright (c) 2023 Qasim Abbasi
 */

package com.au.formpanda.feature.home.ui.adapter

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.databinding.DataBindingUtil
import androidx.recyclerview.widget.RecyclerView
import com.au.formpanda.R
import com.au.formpanda.common.BaseViewHolder
import com.au.formpanda.databinding.LayoutItemJobsBinding
import com.au.formpanda.extensions.diffList
import com.au.formpanda.extensions.toDateOrNull
import com.au.formpanda.feature.home.presentation.model.JobsListResponse
import com.au.formpanda.interfaces.JobsItemClickListener

class JobsAdapter(
    private val itemsClickListener: JobsItemClickListener,
) : RecyclerView.Adapter<JobsAdapter.JobsViewHolder>() {
    private var jobsList: List<JobsListResponse> = arrayListOf()

    inner class JobsViewHolder(val binding: LayoutItemJobsBinding) :
        BaseViewHolder<JobsListResponse>(binding) {
        override fun bind(item: JobsListResponse) {
            binding.jobsListItem = item
        }
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): JobsViewHolder {
        val binding: LayoutItemJobsBinding = DataBindingUtil.inflate(
            LayoutInflater.from(parent.context), R.layout.layout_item_jobs, parent, false
        )
        return JobsViewHolder(binding)
    }

    override fun onBindViewHolder(holder: JobsViewHolder, position: Int) {
        holder.bind(jobsList[position])
        holder.binding.clickListener = itemsClickListener
    }

    override fun getItemCount(): Int {
        return jobsList.size
    }

    fun setItems(newJobsList: List<JobsListResponse>) {
        val sortedList = newJobsList.sortedBy {
            it.dateTime.toDateOrNull()
        }
        val diffResult = diffList(oldList = jobsList, newList = sortedList) { a, b -> a.id != b.id }
        jobsList = sortedList
        diffResult.dispatchUpdatesTo(this)
    }

    override fun getItemId(position: Int): Long {
        return position.toLong()
    }

    override fun getItemViewType(position: Int): Int {
        return position
    }
}