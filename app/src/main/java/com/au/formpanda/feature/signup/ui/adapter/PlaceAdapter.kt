package com.au.formpanda.feature.signup.ui.adapter

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.databinding.DataBindingUtil
import androidx.recyclerview.widget.RecyclerView
import com.au.formpanda.R
import com.au.formpanda.databinding.LayoutSearchPlacesBinding
import com.au.formpanda.extensions.diffList
import com.au.formpanda.feature.signup.presentation.model.AddressDetails

class PlaceAdapter(private val itemClick: (addressDetail: AddressDetails) -> Unit) :
    RecyclerView.Adapter<PlaceAdapter.PlaceViewHolder>() {
    private var places: ArrayList<AddressDetails> = arrayListOf()

    class PlaceViewHolder(val binding: LayoutSearchPlacesBinding) :
        RecyclerView.ViewHolder(binding.root) {
        fun bind(data: AddressDetails) {
            binding.model = data
        }
    }

    fun setItems(newPlacesList: ArrayList<AddressDetails>) {
        val diffCallback = diffList(oldList = places, newList = newPlacesList) { a, b -> a.address == b.address }
        places.clear()
        places.addAll(newPlacesList)
        diffCallback.dispatchUpdatesTo(this)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): PlaceViewHolder {
        val binding: LayoutSearchPlacesBinding = DataBindingUtil.inflate(
            LayoutInflater.from(parent.context), R.layout.layout_search_places, parent, false
        )
        return PlaceViewHolder(binding)
    }

    override fun onBindViewHolder(holder: PlaceViewHolder, position: Int) {
        holder.bind(places[position])
        holder.binding.root.setOnClickListener {
            val pos = holder.bindingAdapterPosition
            if (pos != RecyclerView.NO_POSITION) {
                itemClick.invoke(places[pos])
            }
        }
    }

    override fun getItemCount() = places.size
}