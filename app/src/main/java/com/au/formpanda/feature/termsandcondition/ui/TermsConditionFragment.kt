/*
 * Copyright (c) 2023 Qasim Abbasi
 */

package com.au.formpanda.feature.termsandcondition.ui

import android.view.View
import androidx.activity.OnBackPressedCallback
import androidx.fragment.app.viewModels
import androidx.lifecycle.lifecycleScope
import androidx.navigation.fragment.findNavController
import com.au.formpanda.R
import com.au.formpanda.base.BaseFragment
import com.au.formpanda.common.FetchState
import com.au.formpanda.databinding.FragmentTermsAndConditionBinding
import com.au.formpanda.extensions.cast
import com.au.formpanda.extensions.gone
import com.au.formpanda.extensions.isClickAllowed
import com.au.formpanda.extensions.observe
import com.au.formpanda.extensions.safeCast
import com.au.formpanda.extensions.safeUnwrap
import com.au.formpanda.extensions.setSafeText
import com.au.formpanda.extensions.setupOnBackPressedCallback
import com.au.formpanda.extensions.visible
import com.au.formpanda.feature.termsandcondition.data.model.TermsConditionRequestModel
import com.au.formpanda.feature.termsandcondition.presentation.TermsConditionViewModel
import com.au.formpanda.feature.termsandcondition.presentation.model.TermsConditionResponse
import com.au.formpanda.interfaces.OnClickListener
import com.au.formpanda.network.response.SuccessResponse
import com.au.formpanda.utils.Keys
import com.au.formpanda.utils.Utils
import dagger.hilt.android.AndroidEntryPoint
import kotlinx.coroutines.launch

@AndroidEntryPoint
class TermsConditionFragment :
    BaseFragment<FragmentTermsAndConditionBinding>(R.layout.fragment_terms_and_condition),
    OnClickListener {
    private var isAccepted: Boolean = false
    var onBackPressedCallback: OnBackPressedCallback? = null
    private var performedById = 0
    private val termsConditionViewModel: TermsConditionViewModel by viewModels()
    override fun init() {
        isAccepted = requireArguments().getBoolean(Keys.IS_ACCEPTED)
        fetchData()
        lifecycleScope.launch(termsConditionViewModel.coroutineContextProvider.io) {
            performedById = termsConditionViewModel.getUserId()
        }
        backPress()
    }

    private fun fetchData() {
        if (Utils.isConnectionOn(context = requireContext())) {
            termsConditionViewModel.getTermsCondition(isRefresh = true)
        } else {
            termsConditionViewModel.getTermsCondition(isRefresh = false)

        }
    }

    override fun onBind() {
        initViews()
        startShimmer()
    }

    private fun initViews() {
        accepted(accepted = isAccepted)
        binding?.apply {
            clickListener = this@TermsConditionFragment
            customHeader.clickListener = this@TermsConditionFragment
            customHeader.tvWelcome.setSafeText(getString(R.string.terms_condition))
        }
    }

    override fun setupObservers() {
        observe(termsConditionViewModel.termsConditionResponseState, ::getTermsCondition)
        observe(termsConditionViewModel.acceptTermsConditionState, ::acceptTermsCondition)
    }

    private fun acceptTermsCondition(fetchState: FetchState) {
        when (fetchState) {
            is FetchState.Loading -> Unit
            is FetchState.Success<*> -> {
                hideProgressBar()
                fetchState.data?.cast<SuccessResponse<Any>> { response ->
                    if (response.isSucceeded) {
                        onBackPressedCallback?.handleOnBackPressed()
                        accepted(accepted = true)
                    }
                }
            }

            is FetchState.Failure -> {
                hideProgressBar()
            }
        }
    }

    private fun getTermsCondition(fetchState: FetchState) {
        when (fetchState) {
            is FetchState.Loading -> Unit
            is FetchState.Success<*> -> {
                stopShimmer()
                binding?.termsConditionResponse = fetchState.data.safeCast<TermsConditionResponse>()
            }

            is FetchState.Failure -> {
                stopShimmer()
                alertDialog(
                    title = getString(R.string.error),
                    message = fetchState.error.message.safeUnwrap()
                ) {}
            }

        }
    }

    override fun onClick(view: View) {
        if (!isClickAllowed()) return
        when (view.id) {
            R.id.btn_accept -> {
                showProgressBar()
                sendServerRequest()
            }

            R.id.btn_cancel -> {
                onBackPressedCallback?.handleOnBackPressed()
            }

            R.id.img_back -> {
                onBackPressedCallback?.handleOnBackPressed()
            }
        }
    }

    private fun backPress() {
        onBackPressedCallback = setupOnBackPressedCallback {
            findNavController().popBackStack()
        }
    }

    private fun sendServerRequest() {
        termsConditionViewModel.acceptTermsConditionRequest(
            termsConditionRequestModel = TermsConditionRequestModel(
                userID = performedById,
                termsID = binding?.termsConditionResponse?.id.safeUnwrap(),
                createdBy = 1,
                isActive = true
            )
        )
    }

    private fun accepted(accepted: Boolean) {
        if (accepted) {
            binding?.apply {
                btnCancel.gone()
                btnAccept.gone()
            }
        } else {
            binding?.apply {
                btnCancel.visible()
                btnAccept.visible()
            }
        }
    }

    private fun startShimmer() {
        binding?.apply {
            shimmerLayout.shimmerEffect.visible()
            shimmerLayout.shimmerEffect.startShimmer()
            imgIcon.gone()
            tvDesc.gone()
            tvHeading.gone()
        }
    }

    private fun stopShimmer() {
        binding?.apply {
            shimmerLayout.shimmerEffect.gone()
            tvDesc.visible()
            tvHeading.visible()
            shimmerLayout.shimmerEffect.stopShimmer()
            imgIcon.gone()
        }
    }
}