/*
 * Copyright (c) 2024 Qasim Abbasi
 */

package com.au.formpanda.feature.support.ui

import android.view.View
import androidx.navigation.fragment.findNavController
import com.au.formpanda.R
import com.au.formpanda.base.BaseFragment
import com.au.formpanda.databinding.FragmentSupportBinding
import com.au.formpanda.extensions.getStringValue
import com.au.formpanda.extensions.safeUnwrap
import com.au.formpanda.extensions.setEditTextValue
import com.au.formpanda.extensions.showBottomMessage
import com.au.formpanda.interfaces.OnClickListener

class SupportFragment :
    BaseFragment<FragmentSupportBinding>(R.layout.fragment_support),
    OnClickListener {

    private var title: String = ""
    private var description: String = ""
    override fun init()=Unit

    override fun onBind() {

        initViews()
    }

    private fun initViews() {
        binding?.apply {
            clicklistener=this@SupportFragment
            title = inputTitle.getStringValue()
            description = inputDescription.getStringValue()
            when {
                title.isEmpty() -> {
                    binding!!.inputTitle.setEditTextValue(
                        null,
                        getString(R.string.this_field_cannot_be_empty)
                    )
                }

                description.isEmpty() -> {
                    binding!!.inputDescription.setEditTextValue(
                        null,
                        getString(R.string.this_field_cannot_be_empty)
                    )

                }

            }
        }


    }

    override fun setupObservers()=Unit

    override fun onClick(view: View) {
        when (view.id) {
            R.id.imgBack -> findNavController().popBackStack(R.id.homeFragment, false)
            R.id.sendRequest -> {
                val title = binding?.inputTitle?.getStringValue().safeUnwrap()
                val description = binding?.inputDescription?.getStringValue().safeUnwrap()
                validationSendSupportRequest(title, description)
            }



        }

    }
    private fun validationSendSupportRequest(title: String, description: String) {
        if (title.isNotEmpty() && description.isNotEmpty()) {
            findNavController().popBackStack(R.id.homeFragment, false)
            view?.showBottomMessage(getString(R.string.your_support_request_has_been_sent_successfully))
        } else {
            view?.showBottomMessage(getString(R.string.please_fill_in_all_required_fields))
        }
    }

}