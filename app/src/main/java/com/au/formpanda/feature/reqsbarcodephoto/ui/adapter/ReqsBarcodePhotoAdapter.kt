/*
 * Copyright (c) 2024 Qasim Abbasi
 */

package com.au.formpanda.feature.reqsbarcodephoto.ui.adapter

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.databinding.DataBindingUtil
import androidx.recyclerview.widget.RecyclerView
import com.au.formpanda.R
import com.au.formpanda.common.BaseViewHolder
import com.au.formpanda.databinding.LayoutVisitPhotoBinding
import com.au.formpanda.extensions.diffList
import com.au.formpanda.extensions.safeUnwrap
import com.au.formpanda.feature.requirements.presentation.model.CheckListPhoto
import com.au.formpanda.interfaces.ChecklistItemCheckListener
import com.au.formpanda.interfaces.ChecklistPhotoClickListener


class ReqsBarcodePhotoAdapter(private val checklistItemCheckListener: ChecklistItemCheckListener, private val checklistPhotoClickListener: ChecklistPhotoClickListener) : RecyclerView.Adapter<ReqsBarcodePhotoAdapter.VisitPhotoViewHolder>() {
    private var checkListPhoto: List<CheckListPhoto> = arrayListOf()

    inner class VisitPhotoViewHolder(val binding: LayoutVisitPhotoBinding) :
        BaseViewHolder<CheckListPhoto>(binding) {
        override fun bind(item: CheckListPhoto) {
            binding.model = item
            binding.selectCheckbox.isChecked = item.isSelected
            binding.selectCheckbox.setOnClickListener {
                item.isSelected = !item.isSelected
                checklistItemCheckListener.onItemCheck(
                    position = bindingAdapterPosition, isChecked = item.isSelected
                )
            }
            binding.root.setOnClickListener {
                checklistPhotoClickListener.onItemClick(item.displayImageData.safeUnwrap())
            }
        }
    }

    fun setItems(photosList: ArrayList<CheckListPhoto>) {
        val diffResult = diffList(checkListPhoto, photosList) { a, b -> a.identifier != b.identifier }
        checkListPhoto = photosList
        diffResult.dispatchUpdatesTo(this)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): VisitPhotoViewHolder {
        val binding: LayoutVisitPhotoBinding = DataBindingUtil.inflate(
            LayoutInflater.from(parent.context), R.layout.layout_visit_photo, parent, false
        )
        binding.selectCheckbox.buttonTintList = null

        return VisitPhotoViewHolder(binding)
    }

    override fun getItemCount() = checkListPhoto.size

    override fun onBindViewHolder(holder: VisitPhotoViewHolder, position: Int) {
        holder.bind(checkListPhoto[position])
    }

    fun selectAll(isAllSelected: Boolean) {
        checkListPhoto.forEach { it.isSelected = isAllSelected }
        notifyItemRangeChanged(0, checkListPhoto.size)
    }
}