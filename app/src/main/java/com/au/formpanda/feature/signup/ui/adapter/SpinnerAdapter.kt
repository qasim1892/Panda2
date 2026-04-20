package com.au.formpanda.feature.signup.ui.adapter

import android.content.Context
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ArrayAdapter
import android.widget.TextView
import androidx.databinding.DataBindingUtil
import androidx.databinding.ViewDataBinding
import com.au.formpanda.R
import com.au.formpanda.databinding.SignupSpinnerItemBinding
import com.au.formpanda.feature.signup.presentation.model.Item

class SpinnerAdapter(
    context: Context, private val itemList: List<Item>
) : ArrayAdapter<Item>(context, 0, itemList) {
    override fun getView(position: Int, convertView: View?, parent: ViewGroup): View {
        return initView(position, parent)
    }

    override fun getDropDownView(position: Int, convertView: View?, parent: ViewGroup): View {
        return initView(position, parent)
    }

    private fun initView(position: Int, parent: ViewGroup): View {
        val item = itemList[position]
        val binding: ViewDataBinding?
        val view: View = LayoutInflater.from(context).inflate(
            R.layout.signup_spinner_item, parent, false
        )
        //val tvItem = view.findViewById<TextView>(R.id.CntName)
        binding = DataBindingUtil.bind(view)
       /* if (position == 0) {
            tvItem.setTextColor(context.getColor(R.color.grey_b5))
        } else {
            tvItem.setTextColor(context.getColor(R.color.primary))
        }*/
        val signupSpinnerItemBinding = binding as SignupSpinnerItemBinding
        signupSpinnerItemBinding.itemSpinner = item
        return view
    }

    override fun getCount(): Int {
        return itemList.size
    }
}