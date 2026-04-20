/*
 * Copyright (c) 2023 Qasim Abbasi
 */

package com.au.formpanda.feature.home.ui.adapter

import android.content.Context
import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.core.content.ContextCompat
import androidx.databinding.DataBindingUtil
import androidx.recyclerview.widget.RecyclerView
import com.au.formpanda.R
import com.au.formpanda.common.BaseViewHolder
import com.au.formpanda.databinding.LayoutItemSidebarBinding
import com.au.formpanda.extensions.gone
import com.au.formpanda.extensions.setTypefaceStyle
import com.au.formpanda.extensions.visible
import com.au.formpanda.feature.home.data.model.NavigationItemModel
import com.au.formpanda.utils.enums.SidebarMenuKeys

class NavigationMenuAdapter(
    private var items: ArrayList<NavigationItemModel>,
    private var currentPos: Int,
) : RecyclerView.Adapter<NavigationMenuAdapter.NavigationItemViewHolder>() {

    class NavigationItemViewHolder(val binding: LayoutItemSidebarBinding) :
        BaseViewHolder<NavigationItemModel>(binding) {

        override fun bind(item: NavigationItemModel) {
            binding.items = item
        }
    }


    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): NavigationItemViewHolder {
        val binding: LayoutItemSidebarBinding = DataBindingUtil.inflate(
            LayoutInflater.from(parent.context), R.layout.layout_item_sidebar, parent, false
        )
        return NavigationItemViewHolder(binding)
    }

    override fun onBindViewHolder(holder: NavigationItemViewHolder, position: Int) {
        holder.bind(items[position])
        setSelectedBg(position, holder)
        setVersion(position, holder)
    }

    private fun setVersion(position: Int, holder: NavigationItemViewHolder) {
        when (position) {
            SidebarMenuKeys.APP_VERSION.intValue -> {
                holder.binding.tvVersion.visible()
            }

            else -> {
                holder.binding.tvVersion.gone()
            }
        }
    }

    private fun setSelectedBg(position: Int, holder: NavigationItemViewHolder) {
        if (position == currentPos) {
            updateBackground(holder, R.drawable.sidebar_selected_bg, true)
        } else {
            updateBackground(holder, null, false)
        }
    }

    private fun updateBackground(
        holder: NavigationItemViewHolder, backgroundResId: Int?, isBold: Boolean
    ) {
        holder.itemView.background = backgroundResId?.let { ContextCompat.getDrawable(holder.context, it) }
        holder.binding.navigationTitle.setTypefaceStyle(isBold = isBold)
    }

    override fun getItemCount(): Int = items.size
}