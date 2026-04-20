/*
 * Copyright (c) 2024 Qasim Abbasi
 */

package com.au.formpanda.feature.starter.ui

import android.view.View
import com.au.formpanda.R
import com.au.formpanda.base.BaseFragment
import com.au.formpanda.databinding.FragmentStarterBinding
import com.au.formpanda.extensions.isClickAllowed
import com.au.formpanda.extensions.navigate
import com.au.formpanda.feature.main.MainActivity
import com.au.formpanda.interfaces.OnClickListener

class StarterFragment : BaseFragment<FragmentStarterBinding>(R.layout.fragment_starter),
    OnClickListener {
    override fun init() {
        (activity as MainActivity).unregisterEventBus(context = requireContext())
    }

    override fun onBind() {
        binding?.apply {
            clickListener = this@StarterFragment
            starterGif = R.drawable.starter_gif
        }

    }

    override fun setupObservers() = Unit
    override fun onDestroyView() {
        super.onDestroyView()
        binding = null
    }

    override fun onResume() {
        super.onResume()
        if (!isAutoTimeEnabled(context = requireContext())) {
            showAutoTimeAlert()
        }
    }
    override fun onClick(view: View) {
        if (!isClickAllowed()) return
        when (view.id) {
            R.id.btn_sign_in -> {
                navigate(StarterFragmentDirections.actionStarterFragmentToLoginFragment())
            }

            R.id.btn_register -> {
                navigate(StarterFragmentDirections.actionStarterFragmentToSignupFragment(isSocialSignup = false, isSignup = true, email = ""))
            }
        }
    }
}


