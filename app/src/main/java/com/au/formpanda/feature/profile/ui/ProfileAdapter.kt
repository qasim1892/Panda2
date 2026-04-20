package com.au.formpanda.feature.profile.ui

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.databinding.DataBindingUtil
import androidx.recyclerview.widget.RecyclerView
import com.au.formpanda.R
import com.au.formpanda.databinding.LayoutItemProfileBinding
import com.au.formpanda.extensions.diffList
import com.au.formpanda.feature.profile.presentation.model.ProfileModel

class ProfileAdapter(private var onItemClick: ((position: Int) -> Unit)?) :
    RecyclerView.Adapter<ProfileAdapter.ProfileViewHolder>() {
    private var profileModelList: List<ProfileModel> = listOf()

    inner class ProfileViewHolder(val binding: LayoutItemProfileBinding) :
        RecyclerView.ViewHolder(binding.root) {
        init {
            binding.root.setOnClickListener {
                onItemClick?.invoke(bindingAdapterPosition)
            }
        }

        fun bind(data: ProfileModel) {
            binding.profileModel = data
        }
    }
    fun clearListener() {
        onItemClick = null
    }
    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ProfileViewHolder {
        val binding: LayoutItemProfileBinding = DataBindingUtil.inflate(
            LayoutInflater.from(parent.context), R.layout.layout_item_profile, parent, false
        )
        return ProfileViewHolder(binding)
    }

    override fun onBindViewHolder(holder: ProfileViewHolder, position: Int) {
        holder.bind(profileModelList[position])
    }

    fun setItems(newProfileList: ArrayList<ProfileModel>) {
        val diffResult =
            diffList(profileModelList, newProfileList) { a, b -> a.profileKeys != b.profileKeys }
        profileModelList = newProfileList
        diffResult.dispatchUpdatesTo(this)
    }

    override fun getItemCount(): Int {
        return profileModelList.size
    }

    override fun getItemId(position: Int): Long {
        return position.toLong()
    }

    override fun getItemViewType(position: Int): Int {
        return position
    }
}