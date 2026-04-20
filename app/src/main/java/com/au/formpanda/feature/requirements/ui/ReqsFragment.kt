/*
 * Copyright (c) Qasim Abbasi 2023.
 */

package com.au.formpanda.feature.requirements.ui

import android.view.View
import androidx.navigation.fragment.findNavController
import com.au.formpanda.R
import com.au.formpanda.base.BaseFragment
import com.au.formpanda.databinding.FragmentReqsBinding
import com.au.formpanda.extensions.safeUnwrap
import com.au.formpanda.extensions.setSafeText
import com.au.formpanda.extensions.visible
import com.au.formpanda.feature.job.ui.JobsFragment
import com.au.formpanda.feature.requirements.ui.adapter.ReqsPagerAdapter
import com.au.formpanda.interfaces.OnClickListener
import com.au.formpanda.utils.Keys
import com.google.android.material.tabs.TabLayoutMediator
import dagger.hilt.android.AndroidEntryPoint

@AndroidEntryPoint
class ReqsFragment : BaseFragment<FragmentReqsBinding>(R.layout.fragment_reqs), OnClickListener {
    private var jobId = 0
    private var jobTypeId = 0
    private var jobVisitId = 0
    private var jobVisitStatusId = 0

    override fun init() {

        jobId = requireArguments().getInt(Keys.JOB_ID).safeUnwrap()
        jobTypeId = requireArguments().getInt(Keys.JOB_TYPE_ID).safeUnwrap()
        jobVisitId = requireArguments().getInt(Keys.JOB_VISIT_ID).safeUnwrap()
        jobVisitStatusId = requireArguments().getInt(Keys.JOB_VISIT_STATUS_ID).safeUnwrap()
    }

    override fun onBind() {
        setupViewPager()
        JobsFragment().showBottomNavigation()
    }

    override fun setupObservers() = Unit
    private fun setupViewPager() {
        binding?.apply {
            layoutHeader.tabs.visible()
            layoutHeader.tvWelcome.setSafeText(getString(R.string.requirements))
            layoutHeader.tvWelcome.visible()
            layoutHeader.clickListener = this@ReqsFragment
            val adapter = ReqsPagerAdapter(
                childFragmentManager,
                lifecycle,
                jobId = jobId,
                jobTypeId = jobTypeId,
                jobVisitId = jobVisitId,
                jobVisitStatusId = jobVisitStatusId
            )
            viewPager.adapter = adapter
            TabLayoutMediator(layoutHeader.tabs, viewPager) { tab, position ->
                tab.text = when (position) {
                    0 -> getString(R.string.current)
                    1 -> getString(R.string.deleted)
                    else -> throw IllegalArgumentException(getString(R.string.invalid_position))
                }
            }.attach()
        }
    }

    override fun onClick(view: View) {
        when (view.id) {
            R.id.img_back -> {
                findNavController().popBackStack()
            }
        }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        binding = null
    }

}