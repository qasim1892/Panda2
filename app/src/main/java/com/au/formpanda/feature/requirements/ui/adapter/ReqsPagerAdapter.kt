/*
 * Copyright (c) 2024 Qasim Abbasi
 */

package com.au.formpanda.feature.requirements.ui.adapter

import android.os.Bundle
import androidx.fragment.app.Fragment
import androidx.fragment.app.FragmentManager
import androidx.lifecycle.Lifecycle
import androidx.viewpager2.adapter.FragmentStateAdapter
import com.au.formpanda.feature.requirements.ui.CurrentReqsFragment
import com.au.formpanda.utils.Keys

class ReqsPagerAdapter(
    fragmentManager: FragmentManager,
    lifecycle: Lifecycle,
    private val jobId: Int,
    private val jobTypeId: Int,
    private val jobVisitId: Int,
    private val jobVisitStatusId: Int,
) : FragmentStateAdapter(fragmentManager, lifecycle) {
    override fun getItemCount(): Int = 2

    override fun createFragment(position: Int): Fragment {
        val bundle = Bundle().apply {
            putInt(Keys.JOB_ID, jobId)
            putInt(Keys.JOB_TYPE_ID, jobTypeId)
            putInt(Keys.JOB_VISIT_ID, jobVisitId)
            putInt(Keys.JOB_VISIT_STATUS_ID, jobVisitStatusId)
            putInt(Keys.JOB_VISIT_STATUS_ID, jobVisitStatusId)
        }
        return when (position) {
            0 -> {
                bundle.putBoolean(Keys.IS_DELETED_REQ, false)
                val currentFragment = CurrentReqsFragment()
                currentFragment.arguments = bundle
                currentFragment
            }

            1 -> {
                bundle.putBoolean(Keys.IS_DELETED_REQ, true)
                val deletedFragment = CurrentReqsFragment()
                deletedFragment.arguments = bundle
                deletedFragment
            }

            else -> throw IllegalArgumentException("Invalid tab position")
        }
    }
}