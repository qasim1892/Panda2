/*
 * Copyright (c) 2023 Qasim Abbasi
 */

package com.au.formpanda.feature.requirements.ui.adapter

import android.annotation.SuppressLint
import android.os.CountDownTimer
import android.util.Log
import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.appcompat.widget.AppCompatImageView
import androidx.databinding.DataBindingUtil
import androidx.recyclerview.widget.RecyclerView
import com.au.formpanda.R
import com.au.formpanda.common.BaseViewHolder
import com.au.formpanda.databinding.LayoutChecklistItemBinding
import com.au.formpanda.extensions.diffList
import com.au.formpanda.extensions.gone
import com.au.formpanda.extensions.invisible
import com.au.formpanda.extensions.safeUnwrap
import com.au.formpanda.extensions.setSafeText
import com.au.formpanda.extensions.toMilliseconds
import com.au.formpanda.extensions.visible
import com.au.formpanda.feature.requirements.presentation.model.ReqResponse
import com.au.formpanda.feature.requirements.presentation.model.ReqsItems
import com.au.formpanda.interfaces.IDisableInfoClickListener
import com.au.formpanda.interfaces.OnSelfieTimeUpdateListener
import com.au.formpanda.utils.enums.ChecklistKeys
import com.au.formpanda.utils.enums.ReqSelfieKeys

class ReqsAdapter(
    private val itemClickListener: (ReqsItems) -> Unit,
    private val onSelfieTimeUpdateListener: OnSelfieTimeUpdateListener,
    private val iItemDisableInfoClickListener: IDisableInfoClickListener
) : RecyclerView.Adapter<ReqsAdapter.CheckListViewHolder>() {

    private var reqList: List<ReqResponse>? = arrayListOf()
    private var startSelfieTime: Long = 0L
    private var midSelfieTime: Long = 0L
    private var enableThirdSelfie = false
    private var enableFirstSelfie = true
    private var enableSecondSelfie = false
    private var firstSelfieCount = 0
    private var secondSelfieCount = 0
    private var thirdSelfieCount = 0
    private var firstSelfieCheckListTemplateId = 0
    private var secondSelfieCheckListTemplateId = 0
    private var timerDurationInMillis: Long? = 0L
    private var isPvJob: Boolean? = false

    inner class CheckListViewHolder(val binding: LayoutChecklistItemBinding) :
        BaseViewHolder<ReqResponse>(binding) {
        override fun bind(item: ReqResponse) {
            binding.checkListModel = item

            fun setItemEnabledState(isEnabled: Boolean) {
                binding.root.isEnabled = isEnabled
                binding.isItemEnabled = isEnabled
                setDisableItemInfo(
                    btnInfo = binding.btnInfo,
                    btnNext = binding.btnNext,
                    itemName = item.itemName,
                    isEnabled = isEnabled
                )
            }
            if (isPvJob.safeUnwrap()) {
                when (item.selfieTypeId) {
                    ReqSelfieKeys.INITIAL_SELFIE.intValue -> {
                        binding.root.isEnabled = true
                        binding.isItemEnabled = true
                    }

                    ReqSelfieKeys.MID_SELFIE.intValue -> {
                        val isMidSelfieEnabled = isMidSelfieEnabled() || firstSelfieCount > 0
                        setItemEnabledState(isMidSelfieEnabled)
                        startTimerIfNeeded(item, binding)
                    }

                    ReqSelfieKeys.FINAL_SELFIE.intValue -> {
                        val isFinalSelfieEnabled = isFinalSelfieEnabled() || secondSelfieCount > 0
                        setItemEnabledState(isFinalSelfieEnabled)
                        startTimerIfNeeded(item, binding)
                    }

                    else -> {
                        val isEnabledOtherItems = isOtherItemsEnabled() || firstSelfieCount > 0
                        setItemEnabledState(isEnabledOtherItems)
                    }
                }
                if (item.checkListClassTypeID == ChecklistKeys.SIGNATURE_CLASS_TYPE.value) {
                    val isSignEnabled = when (item.selfieTypeId) {
                        0 -> true
                        ReqSelfieKeys.INITIAL_SELFIE.intValue -> firstSelfieCount > 0
                        ReqSelfieKeys.MID_SELFIE.intValue -> secondSelfieCount > 0
                        ReqSelfieKeys.FINAL_SELFIE.intValue -> thirdSelfieCount > 0
                        else -> false
                    }
                    setItemEnabledState(isSignEnabled)
                }
            } else {
                setItemEnabledState(isEnabled = true)
            }
            itemView.setOnClickListener {
                itemClickListener.invoke(
                    ReqsItems(
                        checkListClassTypeID = item.checkListClassTypeID.safeUnwrap(),
                        itemName = item.itemName.safeUnwrap(),
                        isAllowFromGallery = item.isAllowUploadPhotoFromGallery.safeUnwrap(),
                        templateId = item.jobChecklistTemplateItemID,
                        selfieTypeId = item.selfieTypeId.safeUnwrap(),
                        itemCount = item.uploadedPhotoCount.safeUnwrap(),
                        timeIntervals = item.intervalMinutes.toMilliseconds(),
                        requiredUploadCount = item.requiredUploadCount.safeUnwrap(),
                        resolution = item.resolution.safeUnwrap()
                    )
                )
            }
        }
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): CheckListViewHolder {
        val binding: LayoutChecklistItemBinding = DataBindingUtil.inflate(
            LayoutInflater.from(parent.context), R.layout.layout_checklist_item, parent, false
        )
        return CheckListViewHolder(binding)
    }

    override fun onBindViewHolder(holder: CheckListViewHolder, position: Int) {
        val item = reqList?.get(position)
        item?.isSeparatorViewShown = position != itemCount - 1
        holder.bind(item = item!!)
    }

    fun setItems(newReqList: List<ReqResponse>, isPvJob: Boolean?) {
        val diffResult = diffList(
            oldList = reqList.safeUnwrap(), newList = newReqList
        ) { a, b -> a.jobChecklistTemplateItemID != b.jobChecklistTemplateItemID }
        reqList = newReqList
        this.isPvJob = isPvJob
        diffResult.dispatchUpdatesTo(this)
        collectSelfieCounts()
        if (isPvJob.safeUnwrap() && reqList?.isNotEmpty() == true) {
            val firstItem = reqList!!.first()
            timerDurationInMillis = firstItem.intervalMinutes.toMilliseconds()
            onSelfieTimeUpdateListener.onSelfieTimeUpdated(
                firstSelfieTime = firstItem.firstSelfieTime,
                secondSelfieTime = firstItem.secondSelfieTime,
                firstSelfieChecklistTemplateId = firstSelfieCheckListTemplateId,
                secondSelfieChecklistTemplateId = secondSelfieCheckListTemplateId
            )
        }
    }

    private fun collectSelfieCounts() {
        reqList?.forEach { item ->
            if ((item.checkListClassTypeID != ChecklistKeys.SIGNATURE_CLASS_TYPE.value) && isPvJob.safeUnwrap()) {
                when (item.selfieTypeId) {
                    ReqSelfieKeys.INITIAL_SELFIE.intValue -> {
                        firstSelfieCount = item.uploadedPhotoCount.safeUnwrap()
                        firstSelfieCheckListTemplateId =
                            item.jobChecklistTemplateItemID.safeUnwrap()
                    }

                    ReqSelfieKeys.MID_SELFIE.intValue -> {
                        secondSelfieCount = item.uploadedPhotoCount.safeUnwrap()
                        secondSelfieCheckListTemplateId =
                            item.jobChecklistTemplateItemID.safeUnwrap()
                    }

                    ReqSelfieKeys.FINAL_SELFIE.intValue -> {
                        thirdSelfieCount = item.uploadedPhotoCount.safeUnwrap()
                    }
                }
            }
        }
    }

    @SuppressLint("NotifyDataSetChanged")
    fun setSelfieStatus(
        enableFirstSelfie: Boolean, enableSecondSelfie: Boolean, enableThirdSelfie: Boolean
    ) {
        this.enableFirstSelfie = enableFirstSelfie
        this.enableSecondSelfie = enableSecondSelfie
        this.enableThirdSelfie = enableThirdSelfie
        notifyDataSetChanged()
    }


    private fun startCountdownTimer(binding: LayoutChecklistItemBinding, timeRemaining: Long) {
        binding.apply {
            root.isEnabled = false
            isItemEnabled = false
            tvTimer.visible()
            tvTitleTimer.visible()
            object : CountDownTimer(timeRemaining, 1000) {
                override fun onTick(millisUntilFinished: Long) {
                    val hours = (millisUntilFinished / 3600000).toInt()
                    val minutes = ((millisUntilFinished % 3600000) / 60000).toInt() // Fix here
                    val seconds = ((millisUntilFinished % 60000) / 1000).toInt()

                    val txtTime = if (hours > 0) {
                        "$hours:${if (minutes < 10) "0" else ""}$minutes:${if (seconds < 10) "0" else ""}$seconds"
                    } else {
                        "$minutes:${if (seconds < 10) "0" else ""}$seconds"
                    }
                    tvTimer.setSafeText(txtTime)
                }

                override fun onFinish() {
                    root.isEnabled = true
                    isItemEnabled = true
                    tvTimer.gone()
                    btnNext.visible()
                    btnInfo.gone()
                    tvTitleTimer.gone()
                }
            }.start()
        }
    }

    private fun startTimerIfNeeded(item: ReqResponse, binding: LayoutChecklistItemBinding) {
        if (item.checkListClassTypeID != ChecklistKeys.SIGNATURE_CLASS_TYPE.value) {
            when (item.selfieTypeId) {
                ReqSelfieKeys.MID_SELFIE.intValue -> {
                    val currentTime = System.currentTimeMillis()
                    val timePassed = currentTime - startSelfieTime

                    if (timePassed < timerDurationInMillis.safeUnwrap()) {
                        val remainingTime = timerDurationInMillis.safeUnwrap() - timePassed
                        startCountdownTimer(binding = binding, timeRemaining = remainingTime)
                        setDisableItemInfo(
                            btnInfo = binding.btnInfo,
                            btnNext = binding.btnNext,
                            itemName = item.itemName,
                            isEnabled = false
                        )
                    } else {
                        binding.tvTitleTimer.gone()
                        binding.tvTimer.invisible()
                    }
                }

                ReqSelfieKeys.FINAL_SELFIE.intValue -> {
                    val currentTime = System.currentTimeMillis()
                    val timePassed = currentTime - midSelfieTime
                    if (timePassed < timerDurationInMillis.safeUnwrap()) {
                        val remainingTime = timerDurationInMillis.safeUnwrap() - timePassed
                        startCountdownTimer(binding = binding, timeRemaining = remainingTime)
                        setDisableItemInfo(
                            btnInfo = binding.btnInfo,
                            btnNext = binding.btnNext,
                            itemName = item.itemName,
                            isEnabled = false
                        )
                    } else {
                        binding.tvTitleTimer.gone()
                        binding.tvTimer.invisible()
                    }
                }
            }
        }
    }

    private fun setDisableItemInfo(
        btnInfo: AppCompatImageView,
        itemName: String?,
        isEnabled: Boolean,
        btnNext: AppCompatImageView
    ) {
        if (isEnabled) {
            btnInfo.gone()
            btnNext.visible()
        } else {
            btnInfo.visible()
            btnNext.gone()
            btnInfo.setOnClickListener {
                iItemDisableInfoClickListener.onDisabledItemClick(itemTypeName = itemName.safeUnwrap())
            }
        }
    }

    @SuppressLint("NotifyDataSetChanged")
    fun setTimer(initialSelfieTime: Long, midSelfieTime: Long) {
        this.startSelfieTime = initialSelfieTime
        this.midSelfieTime = midSelfieTime
        notifyDataSetChanged()
    }

    private fun isMidSelfieEnabled(): Boolean {
        return enableSecondSelfie
    }

    private fun isOtherItemsEnabled(): Boolean {
        return startSelfieTime != 0L

    }

    private fun isFinalSelfieEnabled(): Boolean {
        return enableThirdSelfie
    }

    override fun getItemCount(): Int {
        return reqList?.size.safeUnwrap()
    }

    override fun getItemId(position: Int): Long {
        return position.toLong()
    }

    override fun getItemViewType(position: Int): Int {
        return position
    }
}

