/*
 * Copyright (c) 2024 Qasim Abbasi
 */

package com.au.formpanda.feature.reqsphotos.ui.adapter

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.databinding.DataBindingUtil
import androidx.recyclerview.widget.RecyclerView
import com.au.formpanda.R
import com.au.formpanda.common.BaseViewHolder
import com.au.formpanda.databinding.LayoutItemReqsPhotosBinding
import com.au.formpanda.extensions.diffList
import com.au.formpanda.extensions.safeUnwrap
import com.au.formpanda.feature.requirements.presentation.model.CheckListPhoto
import com.au.formpanda.interfaces.ChecklistItemCheckListener
import com.au.formpanda.interfaces.ChecklistPhotoClickListener

class ReqsPhotosAdapter(
    private var checklistItemCheckListener: ChecklistItemCheckListener? = null,
    private var checklistPhotoClickListener: ChecklistPhotoClickListener? = null
) : RecyclerView.Adapter<ReqsPhotosAdapter.CheckListViewHolder>() {
    private var checkListPhoto: List<CheckListPhoto> = listOf()

    inner class CheckListViewHolder(val binding: LayoutItemReqsPhotosBinding) :
        BaseViewHolder<CheckListPhoto>(binding) {
        override fun bind(item: CheckListPhoto) {
            binding.model = item
            binding.selectCheckbox.buttonTintList = null
            binding.selectCheckbox.isChecked = item.isSelected
            binding.selectCheckbox.setOnClickListener {
                item.isSelected = !item.isSelected
                checklistItemCheckListener?.onItemCheck(
                    position = bindingAdapterPosition, isChecked = item.isSelected
                )
            }
            binding.root.setOnClickListener {
                checklistPhotoClickListener?.onItemClick(item.displayImageData.safeUnwrap())
            }
        }
    }

    fun clearListeners() {
        checklistItemCheckListener = null
        checklistPhotoClickListener = null
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): CheckListViewHolder {
        val binding: LayoutItemReqsPhotosBinding = DataBindingUtil.inflate(
            LayoutInflater.from(parent.context), R.layout.layout_item_reqs_photos, parent, false
        )
        return CheckListViewHolder(binding)
    }

    override fun onBindViewHolder(holder: CheckListViewHolder, position: Int) {
        holder.bind(checkListPhoto[position])
    }

    fun setItems(photosList: ArrayList<CheckListPhoto>) {
        val diffResult =
            diffList(checkListPhoto, photosList) { a, b -> a.identifier != b.identifier }
        checkListPhoto = photosList
        diffResult.dispatchUpdatesTo(this)
    }

    override fun getItemCount() = checkListPhoto.size

    fun selectAll(isAllSelected: Boolean) {
        checkListPhoto.forEach { it.isSelected = isAllSelected }
        notifyItemRangeChanged(0, checkListPhoto.size)
    }
}