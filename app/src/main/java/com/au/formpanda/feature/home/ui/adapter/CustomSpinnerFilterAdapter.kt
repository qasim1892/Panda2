package com.au.formpanda.feature.home.ui.adapter

import android.content.Context
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ArrayAdapter
import com.au.formpanda.R
import com.au.formpanda.databinding.CustomFilterspinnerItemBinding
import com.au.formpanda.feature.home.data.model.JobStatusSpinnerModel


class CustomSpinnerFilterAdapter(context: Context, customSpinnerList: List<JobStatusSpinnerModel>) :
    ArrayAdapter<JobStatusSpinnerModel>(context, 0, customSpinnerList) {

    override fun getView(position: Int, convertView: View?, parent: ViewGroup): View {
        return initView(position, parent)
    }

    override fun getDropDownView(position: Int, convertView: View?, parent: ViewGroup): View {
        return initView(position, parent)
    }

    private fun initView(position: Int, parent: ViewGroup): View {
        val item = getItem(position)
        val binding: CustomFilterspinnerItemBinding

        val view: View =LayoutInflater.from(context).inflate(
            R.layout.custom_filterspinner_item,
            parent,
            false
        )

        binding = CustomFilterspinnerItemBinding.bind(view)
        binding.itemSpinner = item

        return view
    }
}