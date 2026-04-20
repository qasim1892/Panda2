/*
 * Copyright (c) Qasim Abbasi 2023.
 */

package com.au.formpanda.feature.chat.ui

import android.view.View
import androidx.fragment.app.viewModels
import androidx.navigation.fragment.findNavController
import com.au.formpanda.R
import com.au.formpanda.base.BaseFragment
import com.au.formpanda.databinding.FragmentChatBinding
import com.au.formpanda.feature.home.presentation.HomeViewModel
import com.au.formpanda.interfaces.OnClickListener
import dagger.hilt.android.AndroidEntryPoint

class ChatFragment : BaseFragment<FragmentChatBinding>(R.layout.fragment_chat),OnClickListener {

    private lateinit var chatAdapter: ChatAdapter
    override fun init() {
        chatAdapter = ChatAdapter(
            requireContext()
        )
    }

    override fun onBind() {

        with(binding!!) {
            adapter = chatAdapter
        }
        binding?.clickListener=this@ChatFragment
    }

    override fun setupObservers() {
    }

    override fun onDestroyView() {
        super.onDestroyView()
        binding = null
    }

    override fun onClick(view: View) {
        when(view.id){
            R.id.imgBack-> {
                findNavController().popBackStack(R.id.homeFragment, false)
            }
        }
    }
}