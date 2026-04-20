/*
 * Copyright (c) 2023 Qasim Abbasi
 */

package com.au.formpanda.feature.signature.ui

import android.graphics.Color
import android.view.View
import androidx.fragment.app.viewModels
import com.au.formpanda.R
import com.au.formpanda.base.BaseDialogFragment
import com.au.formpanda.databinding.FragmentSignatureDialogBinding
import com.au.formpanda.extensions.gone
import com.au.formpanda.extensions.navigate
import com.au.formpanda.extensions.safeToInt
import com.au.formpanda.extensions.visible
import com.au.formpanda.feature.signature.presentation.SignatureViewModel
import com.au.formpanda.interfaces.OnClickListener
import dagger.hilt.android.AndroidEntryPoint
import androidx.core.graphics.drawable.toDrawable

@AndroidEntryPoint
class SignatureDialogFragment :
    BaseDialogFragment<FragmentSignatureDialogBinding>(R.layout.fragment_signature_dialog),
    OnClickListener {
    private val signatureViewModel: SignatureViewModel by viewModels()
    private var signature = ""

    override fun init() {
        signature = signatureViewModel.getProfileSignature()
    }

    override fun onBind() {
        binding?.clickListener = this
        binding?.signature = signature
        if (signatureViewModel.isProfileVerified() || signatureViewModel.isProfilePending()) {
            binding?.btnRetake?.gone()
        } else {
            binding?.btnRetake?.visible()
        }
    }

    override fun setupObservers() {
    }

    override fun onStart() {
        super.onStart()
        val width = (resources.displayMetrics.widthPixels * 0.96).safeToInt()
        val height = (resources.displayMetrics.heightPixels * 0.35).safeToInt()
        dialog?.window?.setLayout(width, height)
        dialog?.window?.setBackgroundDrawable(Color.TRANSPARENT.toDrawable())
    }

    override fun onPause() {
        super.onPause()
        dialog?.dismiss()
    }

    override fun onClick(view: View) {
        when (view.id) {
            R.id.btn_retake -> {
                navigate(
                    SignatureDialogFragmentDirections.actionSignatureDialogFragmentToSignatureFragment(
                        isProfile = true, mobileNumber = ""
                    )
                )
            }

            R.id.close -> dismiss()
        }
    }
}