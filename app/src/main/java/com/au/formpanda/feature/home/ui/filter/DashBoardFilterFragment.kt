package com.au.formpanda.feature.home.ui.filter

import android.os.Bundle
import android.view.View
import com.au.formpanda.R
import com.au.formpanda.base.BaseBottomSheetFragment
import com.au.formpanda.databinding.FragmentFilterDashboardBinding
import com.au.formpanda.extensions.clearTint
import com.au.formpanda.extensions.isClickAllowed
import com.au.formpanda.extensions.screenPixels
import com.au.formpanda.extensions.showBottomMessage
import com.au.formpanda.interfaces.OnClickListener
import com.au.formpanda.interfaces.SearchJobClickListener
import com.au.formpanda.utils.Utils.JOB_STATUS_LIST
import com.au.formpanda.utils.Utils.JOB_TYPE_LIST
import com.au.formpanda.utils.enums.JobStatusKeys
import com.au.formpanda.utils.enums.JobTypeKeys

class DashBoardFilterFragment :
    BaseBottomSheetFragment<FragmentFilterDashboardBinding>(R.layout.fragment_filter_dashboard),
    OnClickListener {
    private var searchJobClickListener: SearchJobClickListener? = null
    private val jobTypeList: ArrayList<Int> = arrayListOf(1, 2, 3)
    private val jobStatusList: ArrayList<Int> = arrayListOf(1)

    override fun init() = Unit

    override fun onBind() {
        initViews()
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        dialog!!.window!!.attributes.windowAnimations = R.style.BottomSheetDialogAnimation
    }

    private fun initViews() {
        with(binding!!) {
            listOf(
                pvdRadioButton,
                pvbRadioButton,
                swhRadioButton,
                completedCheckBox,
                openCheckBox,
                deleteCheckBox
            ).forEach { it.clearTint() }
            clickListener = this@DashBoardFilterFragment
            /**
             * Job Type Checkboxes
             */
            pvdRadioButton.setOnCheckedChangeListener { _, isChecked ->
                val pvdId = JobTypeKeys.PV.value
                if (isChecked) {
                    if (jobTypeList.contains(pvdId).not()) {
                        jobTypeList.add(pvdId)
                    }
                } else {
                    jobTypeList.remove(pvdId)
                }
            }
            pvbRadioButton.setOnCheckedChangeListener { _, isChecked ->
                val pvdId = JobTypeKeys.PVB.value
                if (isChecked) {
                    if (jobTypeList.contains(pvdId).not()) {
                        jobTypeList.add(pvdId)
                    }
                } else {
                    jobTypeList.remove(pvdId)
                }
            }

            swhRadioButton.setOnCheckedChangeListener { _, isChecked ->
                val swhId = JobTypeKeys.SWH.value
                if (isChecked) {
                    if (jobTypeList.contains(swhId).not()) {
                        jobTypeList.add(swhId)
                    }
                } else {
                    jobTypeList.remove(swhId)
                }
            }
            /***
             * Job statuses checkboxes
             */
            openCheckBox.setOnCheckedChangeListener { _, isChecked ->
                val openJobId = JobStatusKeys.NEW.value
                if (isChecked) {
                    if (jobStatusList.contains(openJobId).not()) {
                        jobStatusList.add(openJobId)
                    }
                } else {
                    jobStatusList.remove(openJobId)
                }
            }
            completedCheckBox.setOnCheckedChangeListener { _, isChecked ->
                val completedJobId = JobStatusKeys.FINALISED.value
                if (isChecked) {
                    if (jobStatusList.contains(completedJobId).not()) {
                        jobStatusList.add(completedJobId)
                    }
                } else {
                    jobStatusList.remove(completedJobId)
                }
            }

        }

    }

    override fun setupObservers() = Unit
    override fun onStart() {
        super.onStart()
        context?.let { dialog?.screenPixels(screenHeightFloat = 0.67F, screenWidthFloat = 1.0F, it) }
    }

    fun setClickListener(listener: SearchJobClickListener?) {
        if (listener != null) {
            searchJobClickListener = listener
        }
    }

    override fun onClick(view: View) {
        if (!isClickAllowed()) return
        when (view.id) {
            R.id.cancelFilter -> {
                dismiss()
            }

            R.id.applyFilter -> {
                if (jobTypeList.isNotEmpty() && jobStatusList.isNotEmpty()) {
                    JOB_STATUS_LIST = jobStatusList
                    JOB_TYPE_LIST = jobTypeList
                    searchJobClickListener?.onFilterApply(
                        jobStatusList = jobStatusList, jobTypeList = jobTypeList
                    )
                    dismiss()
                } else {
                    binding?.applyFilter?.showBottomMessage(getString(R.string.select_one_option_from_job_status))
                }
            }
        }
    }

    companion object {
        private var instance: DashBoardFilterFragment? = null

        fun getInstance(): DashBoardFilterFragment {
            if (instance == null) {
                instance = DashBoardFilterFragment()
            }
            return instance!!
        }
        fun resetInstance() {
            instance = null
        }
    }
}