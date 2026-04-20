/*
 * Copyright (c) 2023 Qasim Abbasi
 */

package com.au.formpanda.feature.job.ui

import android.os.Bundle
import android.view.MenuItem
import androidx.activity.OnBackPressedCallback
import androidx.fragment.app.Fragment
import androidx.navigation.fragment.findNavController
import androidx.navigation.fragment.navArgs
import androidx.navigation.ui.NavigationUI
import com.au.formpanda.R
import com.au.formpanda.base.BaseFragment
import com.au.formpanda.databinding.FragmentJobBinding
import com.au.formpanda.extensions.gone
import com.au.formpanda.extensions.isClickAllowed
import com.au.formpanda.extensions.replaceFragment
import com.au.formpanda.extensions.setupOnBackPressedCallback
import com.au.formpanda.extensions.visible
import com.au.formpanda.feature.joboverview.ui.JobDetailFragment
import com.au.formpanda.feature.requirements.ui.ReqsFragment
import com.au.formpanda.feature.resources.ui.ResourceFragment
import com.au.formpanda.utils.Keys
import com.google.android.material.navigation.NavigationBarView


class JobsFragment : BaseFragment<FragmentJobBinding>(R.layout.fragment_job),
    NavigationBarView.OnItemSelectedListener {
    private var jobId = 0
    private var jobTypeId = 0
    private var jobVisitId = 0
    private var jobVisitStatusId = 0
    private var onBackPressedCallback: OnBackPressedCallback? = null
    private val args: JobsFragmentArgs by navArgs()

    override fun init() {
        getArgument()
    }

    override fun onBind() {
        binding?.apply {
            NavigationUI.setupWithNavController(bottomNavigation, findNavController())
            bottomNavigation.setOnItemSelectedListener(this@JobsFragment)
        }
        selectionBottomViewHandling()
        backPress()
    }

    private fun getArgument() {
        jobId = args.jobId
        jobTypeId = args.jobTypeId
        jobVisitId = args.jobVisitId
        jobVisitStatusId = args.jobVisitStatusId
    }

    override fun setupObservers() = Unit
    override fun onNavigationItemSelected(item: MenuItem): Boolean {
        hideProgressBar()
        when (item.itemId) {
            R.id.navigation_reqs -> navigateToFragment(
                ReqsFragment(), fragmentIdentifier = getString(R.string.isRequirements)
            )

            R.id.navigation_overview -> navigateToFragment(
                JobDetailFragment(), fragmentIdentifier = getString(R.string.isOverview)
            )

            R.id.navigation_ref -> navigateToFragment(
                ResourceFragment(), fragmentIdentifier = getString(R.string.isResources)
            )
        }
        return true
    }

    private fun navigateToFragment(fragment: Fragment, fragmentIdentifier: String) {
        Keys.IS_FRAGMENT = fragmentIdentifier
        val args = mapOf(
            Keys.JOB_ID to jobId,
            Keys.JOB_TYPE_ID to jobTypeId,
            Keys.JOB_VISIT_ID to jobVisitId,
            Keys.JOB_VISIT_STATUS_ID to jobVisitStatusId,)
        replaceFragment(
            fragment = fragment, args = args, addToBackStack = true, backStackName = "JobFragment"
        )
    }

    private fun selectionBottomViewHandling() {
        when (Keys.IS_FRAGMENT) {

            getString(R.string.isOverview) -> {
                binding?.bottomNavigation?.selectedItemId = R.id.navigation_overview
            }

            getString(R.string.isRequirements) -> {
                binding?.bottomNavigation?.selectedItemId = R.id.navigation_reqs
            }

            getString(R.string.isResources) -> {
                binding?.bottomNavigation?.selectedItemId = R.id.navigation_ref
            }

            else -> {
                binding?.bottomNavigation?.selectedItemId = R.id.navigation_overview
            }
        }
    }

    fun hideBottomNavigation() {
        binding?.bottomNavigation?.gone()
    }

    fun showBottomNavigation() {
        binding?.bottomNavigation?.visible()
    }

    private fun backPress() {
        onBackPressedCallback = setupOnBackPressedCallback {
            findNavController().navigateUp()
        }
    }

    private fun replaceFragment(
        fragment: Fragment,
        containerId: Int = R.id.fragmentContainer,
        args: Map<String, Any?> = emptyMap(),
        addToBackStack: Boolean = false,
        backStackName: String? = null
    ) {
        val bundle = Bundle().apply {
            args.forEach { (key, value) ->
                when (value) {
                    is Int -> putInt(key, value)
                    is String -> putString(key, value)
                    is Boolean -> putBoolean(key, value)
                    is Float -> putFloat(key, value)
                    is Double -> putDouble(key, value)
                    else -> throw IllegalArgumentException("Unsupported data type for key: $key")
                }
            }
        }

        childFragmentManager.replaceFragment(
            containerId = containerId,
            fragment = fragment,
            bundle = if (args.isNotEmpty()) bundle else null,
            addToBackStack = addToBackStack,
            backStackName = backStackName
        )
    }


    override fun onDestroy() {
        super.onDestroy()
            onBackPressedCallback?.remove()
        }
    }