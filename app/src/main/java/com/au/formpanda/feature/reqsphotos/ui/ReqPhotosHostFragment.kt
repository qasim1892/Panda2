package com.au.formpanda.feature.reqsphotos.ui

import android.os.Bundle
import android.view.View
import androidx.activity.OnBackPressedCallback
import androidx.navigation.fragment.findNavController
import com.au.formpanda.R
import com.au.formpanda.base.BaseFragment
import com.au.formpanda.databinding.FragmentReqPhotosHostBinding
import com.au.formpanda.extensions.safeUnwrap
import com.au.formpanda.extensions.setSafeText
import com.au.formpanda.extensions.setupOnBackPressedCallback
import com.au.formpanda.extensions.visible
import com.au.formpanda.feature.job.ui.JobsFragment
import com.au.formpanda.interfaces.OnClickListener
import com.au.formpanda.utils.Keys
import com.google.android.material.tabs.TabLayout
import dagger.hilt.android.AndroidEntryPoint

@AndroidEntryPoint
class ReqPhotosHostFragment :
    BaseFragment<FragmentReqPhotosHostBinding>(R.layout.fragment_req_photos_host), OnClickListener {

    private var jobId = 0
    private var jobTypeId = 0
    private var jobVisitId = 0
    private var jobVisitStatusId = 0
    private var isAllowFromGallery = false
    private var jobChecklistTemplateItemID = 0
    private var itemName = ""
    private var classTypeId = 0
    private var resolution = 0
    private var requiredUploadCount = 0
    private var onBackPressedCallback: OnBackPressedCallback? = null

    override fun init() {
        arguments?.apply {
            jobId = getInt(Keys.JOB_ID).safeUnwrap()
            jobTypeId = getInt(Keys.JOB_TYPE_ID).safeUnwrap()
            jobVisitId = getInt(Keys.JOB_VISIT_ID).safeUnwrap()
            jobVisitStatusId = getInt(Keys.JOB_VISIT_STATUS_ID).safeUnwrap()
            isAllowFromGallery = getBoolean(Keys.IS_ALLOW_GALLERY)
            jobChecklistTemplateItemID = getInt(Keys.TEMPLATE_ITEM_ID).safeUnwrap()
            itemName = getString(Keys.ITEM_NAME).safeUnwrap()
            classTypeId = getInt(Keys.CLASS_TYPE_ID).safeUnwrap()
            requiredUploadCount = getInt(Keys.REQUIRED_ITEM_COUNT)
            resolution = getInt(Keys.RESOLUTION).safeUnwrap()
        }
        backPress()
    }

    override fun onBind() {
        binding?.apply {
            setupTabs()
            layoutHeader.clickListener = this@ReqPhotosHostFragment
            layoutHeader.tabs.visible()
            layoutHeader.tvWelcome.setSafeText(itemName)
            layoutHeader.tvWelcome.visible()
            layoutHeader.apply {
                tvWelcome.setSafeText(itemName)
            }
        }

        JobsFragment().showBottomNavigation()

    }

    private fun setupTabs() {
        val tabLayout = binding?.layoutHeader?.tabs ?: return

        val tabTitles = listOf(
            getString(R.string.current), getString(R.string.deleted)
        )

        val baseArgs = Bundle().apply {
            putInt(Keys.JOB_ID, jobId)
            putInt(Keys.JOB_TYPE_ID, jobTypeId)
            putInt(Keys.JOB_VISIT_ID, jobVisitId)
            putInt(Keys.JOB_VISIT_STATUS_ID, jobVisitStatusId)
            putBoolean(Keys.IS_ALLOW_GALLERY, isAllowFromGallery)
            putInt(Keys.TEMPLATE_ITEM_ID, jobChecklistTemplateItemID)
            putString(Keys.ITEM_NAME, itemName)
            putInt(Keys.CLASS_TYPE_ID, classTypeId)
            putInt(Keys.REQUIRED_ITEM_COUNT, requiredUploadCount)
            putInt(Keys.RESOLUTION, resolution)
        }
        val navController =
            childFragmentManager.findFragmentById(R.id.tabContainer)?.findNavController() ?: return

        val navInflater = navController.navInflater
        val graph = navInflater.inflate(R.navigation.main_graph)
        graph.setStartDestination(R.id.checklistPhotosFragment)
        navController.setGraph(graph, baseArgs)
        navController.navigate(
            R.id.checklistPhotosFragment, baseArgs.apply { putBoolean(Keys.IS_DELETED_REQ, false) })
        tabTitles.forEach { title ->
            tabLayout.addTab(tabLayout.newTab().setText(title))
        }
        tabLayout.addOnTabSelectedListener(object : TabLayout.OnTabSelectedListener {
            override fun onTabSelected(tab: TabLayout.Tab?) {
                tab?.position?.let { position ->
                    val destination = when (position) {
                        0 -> R.id.checklistPhotosFragment
                        1 -> R.id.reqsDeletedPhotosFragment
                        else -> return
                    }

                    navController.navigate(
                        destination,
                        baseArgs.apply { putBoolean(Keys.IS_DELETED_REQ, position == 1) },
                        androidx.navigation.navOptions {
                            popUpTo(R.id.checklistPhotosFragment) {
                                inclusive = true
                                saveState = false
                            }
                            launchSingleTop = true
                            restoreState = false
                        })
                }
            }

            override fun onTabUnselected(tab: TabLayout.Tab?) {}
            override fun onTabReselected(tab: TabLayout.Tab?) {}
        })

        tabLayout.getTabAt(0)?.select()
    }

    private fun backPress() {
        onBackPressedCallback = setupOnBackPressedCallback {
            Keys.IS_FRAGMENT = getString(R.string.isRequirements)
            findNavController().navigateUp()
        }
    }

    override fun onClick(view: View) {
        when (view.id) {
            R.id.img_back -> findNavController().popBackStack()
        }
    }

    override fun setupObservers() = Unit

    override fun onDestroyView() {
        super.onDestroyView()
        onBackPressedCallback?.remove()
        binding = null
    }
}
