/*
 * Copyright (c) 2024 Qasim Abbasi
 */

package com.au.formpanda.feature.home.ui.filter

import android.widget.Filter
import android.widget.TextView
import com.au.formpanda.R
import com.au.formpanda.extensions.gone
import com.au.formpanda.extensions.ignoreCase
import com.au.formpanda.extensions.safeCast
import com.au.formpanda.extensions.safeToString
import com.au.formpanda.extensions.safeUnwrap
import com.au.formpanda.extensions.setSafeText
import com.au.formpanda.extensions.toStringOrEmpty
import com.au.formpanda.extensions.visible
import com.au.formpanda.feature.home.presentation.model.JobsListResponse
import com.au.formpanda.feature.home.ui.adapter.JobsAdapter
import com.au.formpanda.interfaces.SearchCallback

class JobFilter(
    private val adapter: JobsAdapter,
    private val originalList: List<JobsListResponse>,
    private val noDataTextView: TextView,
    private val searchCallback: SearchCallback
) : Filter() {
    override fun performFiltering(constraint: CharSequence?): FilterResults {
        val filteredList = originalList.filter { item ->
            val constraintLowerCase = constraint.safeToString().ignoreCase()
            val jobIDMatches =
                item.jobId.toStringOrEmpty().ignoreCase().contains(constraintLowerCase)
            val companyAbnMatches = item.companyAbn?.ignoreCase()?.contains(constraintLowerCase)
            val jobTypeNameMatches = item.jobTypeName?.ignoreCase()?.contains(constraintLowerCase)
            val jobTypeNameAndJobId =
                "${item.jobTypeName}_${item.jobId}".ignoreCase().contains(constraintLowerCase)
            val nameMatches = item.fullName?.ignoreCase()?.contains(constraintLowerCase)
            val organisationMatches =
                item.organizationName?.ignoreCase()?.contains(constraintLowerCase)
            val companyNameMatches = item.companyName?.ignoreCase()?.contains(constraintLowerCase)
            val addressMatches = item.location.ignoreCase().contains(constraintLowerCase)
            val visitStatusMatches = item.jobVisitStatus.ignoreCase().contains(constraintLowerCase)
            val visitIdMatches = item.jobVisitId.safeUnwrap().toStringOrEmpty().ignoreCase()
                .contains(constraintLowerCase)
            nameMatches.safeUnwrap() || jobIDMatches || jobTypeNameAndJobId || jobTypeNameMatches.safeUnwrap() || organisationMatches.safeUnwrap() || companyAbnMatches.safeUnwrap() || companyNameMatches.safeUnwrap() || addressMatches || visitIdMatches || visitStatusMatches

        }
        val results = FilterResults()
        results.values = filteredList
        results.count = filteredList.size
        return results
    }

    override fun publishResults(constraint: CharSequence?, results: FilterResults?) {
        val filteredList = (results?.values.safeCast<List<JobsListResponse>>() ?: emptyList())
        if (filteredList.isEmpty()) {
            adapter.setItems(emptyList())
            noDataTextView.visible()
            noDataTextView.setSafeText(noDataTextView.context.getString(R.string.no_job_found))
        } else {
            noDataTextView.gone()
            noDataTextView.setSafeText(noDataTextView.context.getString(R.string.loading))
            adapter.setItems(filteredList)
        }
        searchCallback.onSearchResult(
            isEmpty = filteredList.isEmpty(), searchCount = filteredList.size
        )

    }
}
