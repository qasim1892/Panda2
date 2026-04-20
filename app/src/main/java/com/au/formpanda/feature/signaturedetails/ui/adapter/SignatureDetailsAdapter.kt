/*
 * Copyright (c) 2024 Qasim Abbasi
 */

package com.au.formpanda.feature.signaturedetails.ui.adapter

import android.annotation.SuppressLint
import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.databinding.DataBindingUtil
import androidx.recyclerview.widget.RecyclerView
import com.au.formpanda.R
import com.au.formpanda.common.BaseViewHolder
import com.au.formpanda.databinding.LayoutSignatureDetailsBinding
import com.au.formpanda.extensions.diffList
import com.au.formpanda.extensions.safeUnwrap
import com.au.formpanda.feature.signaturedetails.presentation.model.Signature
import com.au.formpanda.interfaces.IGetSignatureListener

class SignatureDetailsAdapter(
    val signatureItemClick: (signatureTypeUserID: Int, signatureTypeId: Int, mobileNumber: String?, label: String?) -> Unit,
    val getSignatureListener: IGetSignatureListener
) : RecyclerView.Adapter<SignatureDetailsAdapter.SignatureDetailsViewHolder>() {

    private var signatureDetailsList: List<Signature> = arrayListOf()

    inner class SignatureDetailsViewHolder(val binding: LayoutSignatureDetailsBinding) :
        BaseViewHolder<Signature>(binding) {
        override fun bind(item: Signature) {
            binding.imgSignature.imgSign.setImageDrawable(null)
            binding.executePendingBindings()
            binding.signatureModel = item
            binding.imgSignature.mainConstraint.setOnClickListener {
                signatureItemClick.invoke(
                    item.signatureTypeUserID, item.signatureTypeID, item.mobileNo, item.label
                )
            }
            binding.tvGetSign.setOnClickListener {
                getSignatureListener.getSignature(
                    signatureTypeId = item.signatureTypeID,
                    jobId = item.jobID,
                    name = item.fullName,
                    mobileNumber = item.mobileNo.safeUnwrap(),
                    email = item.email.safeUnwrap(),
                    label = item.label.safeUnwrap().trim().substringBefore(" ")
                )
            }
        }
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): SignatureDetailsViewHolder {
        val binding: LayoutSignatureDetailsBinding = DataBindingUtil.inflate(
            LayoutInflater.from(parent.context), R.layout.layout_signature_details, parent, false
        )
        return SignatureDetailsViewHolder(binding)
    }

    override fun getItemCount(): Int {
        return signatureDetailsList.size
    }

    fun setItems(signatureList: List<Signature>) {
        val diffResult = diffList(signatureDetailsList, signatureList) { a, b -> a.id != b.id }
        signatureDetailsList = signatureList
        diffResult.dispatchUpdatesTo(this)
    }

    override fun onBindViewHolder(holder: SignatureDetailsViewHolder, position: Int) {
        holder.bind(signatureDetailsList[position])
    }
}