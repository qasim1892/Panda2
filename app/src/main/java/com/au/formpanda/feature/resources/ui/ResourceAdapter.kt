package com.au.formpanda.feature.resources.ui

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.databinding.DataBindingUtil
import androidx.recyclerview.widget.RecyclerView
import com.au.formpanda.R
import com.au.formpanda.custemviews.makeTextViewResizable
import com.au.formpanda.databinding.LayoutItemResourceBinding
import com.au.formpanda.extensions.diffList
import com.au.formpanda.extensions.safeUnwrap
import com.au.formpanda.feature.resources.presentation.model.ResourceResponse
import com.au.formpanda.interfaces.RefPhotoClickListener


class ResourceAdapter(
    private var refPhotoClickListener: RefPhotoClickListener? = null
) : RecyclerView.Adapter<ResourceAdapter.RefViewHolder>() {
    private var listItems: ArrayList<ResourceResponse> = arrayListOf()

    inner class RefViewHolder(val binding: LayoutItemResourceBinding) :
        RecyclerView.ViewHolder(binding.root) {
        fun bind(data: ResourceResponse) {
            binding.model = data
            binding.tvDetails.makeTextViewResizable(
                maxLines = 5,
                collapseTextColorRes = R.color.blue_317,
                expandTextColorRes = R.color.blue_317
            )
            binding.imgItem.setOnClickListener {
                refPhotoClickListener?.onItemClick(data.photoURL.safeUnwrap())
            }
        }
    }

    fun clearListeners() {
        refPhotoClickListener = null
    }

    fun setItems(newRefList: List<ResourceResponse>) {
        val diffResult = diffList(listItems, newRefList) { a, b -> a.id != b.id }
        listItems.clear()
        listItems.addAll(newRefList)
        diffResult.dispatchUpdatesTo(this)

    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): RefViewHolder {
        val binding: LayoutItemResourceBinding = DataBindingUtil.inflate(
            LayoutInflater.from(parent.context), R.layout.layout_item_resource, parent, false
        )
        return RefViewHolder(binding)
    }

    override fun onBindViewHolder(holder: RefViewHolder, position: Int) {
        holder.bind(listItems[position])
    }

    override fun getItemCount() = listItems.size
    override fun getItemId(position: Int): Long {
        return position.toLong()
    }

    override fun getItemViewType(position: Int): Int {
        return position
    }
}