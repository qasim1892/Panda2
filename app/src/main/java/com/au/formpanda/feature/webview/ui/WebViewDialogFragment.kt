package com.au.formpanda.feature.webview.ui

import android.os.Bundle
import android.view.View
import androidx.activity.OnBackPressedCallback
import androidx.core.graphics.drawable.toDrawable
import androidx.navigation.fragment.findNavController
import androidx.navigation.fragment.navArgs
import com.au.formpanda.R
import com.au.formpanda.base.BaseDialogFragment
import com.au.formpanda.databinding.FragmentWebviewBinding
import com.au.formpanda.extensions.configureWebView
import com.au.formpanda.extensions.gone
import com.au.formpanda.extensions.privacyRegex
import com.au.formpanda.extensions.safeToInt
import com.au.formpanda.extensions.safeUnwrap
import com.au.formpanda.extensions.setSafeText
import com.au.formpanda.extensions.setupOnBackPressedCallback
import com.au.formpanda.extensions.termsRegex
import com.au.formpanda.interfaces.OnClickListener
import dagger.hilt.android.AndroidEntryPoint

@AndroidEntryPoint
class WebViewDialogFragment : BaseDialogFragment<FragmentWebviewBinding>(R.layout.fragment_webview),
    OnClickListener {

    private var mUrl: String = ""
    private var onBackPressedCallback: OnBackPressedCallback? = null
    private val args: WebViewFormFragmentArgs by navArgs()

    override fun init() {
        getArgument()
    }

    private fun getArgument() {
        mUrl = args.url.safeUnwrap()
    }

    override fun onBind() {
        setWebView()
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        backPress()
    }

    private fun setWebView() {
        setTitle()
        binding?.apply {
            mWebView.configureWebView(
                progressBar = progressBar,
                url = mUrl,
                onPageStarted = {},
                onPageFinished = {})
        }
    }

    private fun setTitle() {
        val listener = this
        binding?.layoutHeader?.apply {
            clickListener = listener
            tabs.gone()
            val titleTxt = when {
                privacyRegex.containsMatchIn(mUrl) -> getString(R.string.privacy_policy)
                termsRegex.containsMatchIn(mUrl) -> getString(R.string.terms_and_conditions)
                else -> ""
            }
            tvWelcome.setSafeText(titleTxt)
        }
    }

    override fun onStart() {
        super.onStart()
        val width = (resources.displayMetrics.widthPixels * 1.0).safeToInt()
        val height = (resources.displayMetrics.heightPixels * 1.0).safeToInt()
        dialog?.window?.setLayout(width, height)
        dialog?.window?.setBackgroundDrawable(R.color.white_light_dark.toDrawable())
    }

    override fun setupObservers() = Unit
    override fun onClick(view: View) {
        when (view.id) {
            R.id.img_back -> {
                onBackPressedCallback?.handleOnBackPressed()
            }
        }
    }

    private fun backPress() {
        onBackPressedCallback = setupOnBackPressedCallback {
            binding?.mWebView?.apply {
                if (canGoBack()) {
                    goBack()
                } else {
                    findNavController().popBackStack()
                }
            }
        }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        binding?.mWebView?.destroy()
        onBackPressedCallback?.remove()
        if (binding != null) {
            binding = null
        }
    }

}