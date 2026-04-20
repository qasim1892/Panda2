/*
 * Copyright (c) 2024 Qasim Abbasi
 */

package com.au.formpanda.feature.reqsbarcode.ui.adapter

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.databinding.DataBindingUtil
import androidx.recyclerview.widget.RecyclerView
import com.au.formpanda.R
import com.au.formpanda.common.BaseViewHolder
import com.au.formpanda.databinding.LayoutReqsBarcodeBinding
import com.au.formpanda.extensions.diffList
import com.au.formpanda.feature.requirements.presentation.model.CheckListPhoto
import com.au.formpanda.interfaces.ChecklistItemCheckListener

class ReqsBarcodeAdapter(private val checklistItemCheckListener: ChecklistItemCheckListener) :
    RecyclerView.Adapter<ReqsBarcodeAdapter.VisitBarcodesViewHolder>() {
    private var checkListPhoto: List<CheckListPhoto> = arrayListOf()

    inner class VisitBarcodesViewHolder(val binding: LayoutReqsBarcodeBinding) :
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
        }
    }

    fun setItems(photosList: List<CheckListPhoto>) {
        val diffResult = diffList(checkListPhoto, photosList) { a, b -> a.id != b.id }
        checkListPhoto = photosList
        diffResult.dispatchUpdatesTo(this)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): VisitBarcodesViewHolder {
        val binding: LayoutReqsBarcodeBinding = DataBindingUtil.inflate(
            LayoutInflater.from(parent.context), R.layout.layout_reqs_barcode, parent, false
        )
        binding.selectCheckbox.buttonTintList = null

        return VisitBarcodesViewHolder(binding)
    }

    override fun getItemCount() = checkListPhoto.size

    override fun onBindViewHolder(holder: VisitBarcodesViewHolder, position: Int) {
        holder.bind(checkListPhoto[position])
    }

    override fun getItemId(position: Int): Long {
        return position.toLong()
    }

    override fun getItemViewType(position: Int): Int {
        return position
    }

    fun selectAll(isAllSelected: Boolean) {
        checkListPhoto.forEach { it.isSelected = isAllSelected }
        notifyItemRangeChanged(0, checkListPhoto.size)
    }
}