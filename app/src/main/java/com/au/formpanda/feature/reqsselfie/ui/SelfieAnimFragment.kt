package com.au.formpanda.feature.reqsselfie.ui

import android.graphics.Color
import android.graphics.drawable.ColorDrawable
import android.view.View
import androidx.activity.OnBackPressedCallback
import androidx.navigation.fragment.findNavController
import com.au.formpanda.R
import com.au.formpanda.base.BaseDialogFragment
import com.au.formpanda.databinding.FragmentSelfieAnimBinding
import com.au.formpanda.extensions.safeToInt
import com.au.formpanda.extensions.setupOnBackPressedCallback
import com.au.formpanda.interfaces.OnClickListener
import androidx.core.graphics.drawable.toDrawable

class SelfieAnimFragment :
    BaseDialogFragment<FragmentSelfieAnimBinding>(R.layout.fragment_selfie_anim), OnClickListener {

    private var onBackPressedCallback: OnBackPressedCallback? = null

    override fun init() {
        backPress()
    }

    override fun onBind() {
        binding?.apply {
            selfieGif = R.drawable.starter_gif
            clickListener = this@SelfieAnimFragment
        }
    }

    override fun onStart() {
        super.onStart()
        val width = (resources.displayMetrics.widthPixels * 1.0).safeToInt()
        val height = (resources.displayMetrics.heightPixels * 1.0).safeToInt()
        dialog?.window?.setLayout(width, height)
        dialog?.window?.setBackgroundDrawable(Color.WHITE.toDrawable())
    }

    override fun setupObservers() = Unit
    override fun onClick(view: View) {
        when (view.id) {
            R.id.imgBackButton -> {
                onBackPressedCallback?.handleOnBackPressed()
            }

            R.id.btn_ok -> {
                dismiss()
            }
        }
    }

    private fun backPress() {
        onBackPressedCallback = setupOnBackPressedCallback {
            findNavController().popBackStack()
        }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        if (binding != null) {
            binding = null
        }
    }

}