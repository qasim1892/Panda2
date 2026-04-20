package com.au.formpanda.feature.reqsbarcodephoto.ui

import android.os.Bundle
import android.view.View
import androidx.activity.OnBackPressedCallback
import androidx.navigation.fragment.findNavController
import com.au.formpanda.R
import com.au.formpanda.base.BaseFragment
import com.au.formpanda.databinding.FragmentReqBarcodePhotosHostBinding
import com.au.formpanda.extensions.safeUnwrap
import com.au.formpanda.extensions.setSafeText
import com.au.formpanda.extensions.setupOnBackPressedCallback
import com.au.formpanda.extensions.visible
import com.au.formpanda.feature.job.ui.JobsFragment
import com.au.formpanda.interfaces.OnClickListener
import com.au.formpanda.utils.Keys
import com.google.android.material.tabs.TabLayout

class ReqBarcodePhotosHostFragment :
    BaseFragment<FragmentReqBarcodePhotosHostBinding>(R.layout.fragment_req_barcode_photos_host),
    OnClickListener {

    private var jobId = 0
    private var jobTypeId = 0
    private var jobVisitId = 0
    private var jobVisitStatusId = 0
    private var isAllowFromGallery = false
    private var jobChecklistTemplateItemID = 0
    private var itemName = ""
    private var classTypeId = 0
    private var requiredUploadCount = 0
    private var onBackPressedCallback: OnBackPressedCallback? = null
    private var resolution = 0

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
            resolution = getInt(Keys.RESOLUTION).safeUnwrap()
            requiredUploadCount = getInt(Keys.REQUIRED_ITEM_COUNT)
        }
        backPress()
    }

    override fun onBind() {
        binding?.apply {
            layoutHeader.clickListener = this@ReqBarcodePhotosHostFragment
            layoutHeader.tabs.visible()
            layoutHeader.tvWelcome.setSafeText(itemName)
            layoutHeader.tvWelcome.visible()
            setupTabs()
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
            putInt(Keys.RESOLUTION, resolution)
            putInt(Keys.REQUIRED_ITEM_COUNT, requiredUploadCount)
        }

        tabTitles.forEach { title ->
            tabLayout.addTab(tabLayout.newTab().setText(title))
        }
        val navController =
            childFragmentManager.findFragmentById(R.id.tabContainer)?.findNavController() ?: return

        val navInflater = navController.navInflater
        val graph = navInflater.inflate(R.navigation.main_graph)
        graph.setStartDestination(R.id.visitPhotoFragment)
        navController.setGraph(graph, baseArgs)
        navController.navigate(
            R.id.visitPhotoFragment, baseArgs.apply { putBoolean(Keys.IS_DELETED_REQ, false) })
        tabLayout.addOnTabSelectedListener(object : TabLayout.OnTabSelectedListener {
            override fun onTabSelected(tab: TabLayout.Tab?) {
                tab?.position?.let { position ->
                    val destination = when (position) {
                        0 -> R.id.visitPhotoFragment
                        1 -> R.id.reqsDeletedBarcodePhotosFragment
                        else -> return
                    }

                    navController.navigate(
                        destination,
                        baseArgs.apply { putBoolean(Keys.IS_DELETED_REQ, position == 1) },
                        androidx.navigation.navOptions {
                            popUpTo(R.id.visitPhotoFragment) {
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
