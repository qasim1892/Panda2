package com.au.formpanda.feature.webview.ui

import android.view.View
import androidx.activity.OnBackPressedCallback
import androidx.navigation.fragment.findNavController
import androidx.navigation.fragment.navArgs
import com.au.formpanda.R
import com.au.formpanda.base.BaseFragment
import com.au.formpanda.databinding.FragmentWebviewBinding
import com.au.formpanda.extensions.configureWebView
import com.au.formpanda.extensions.safeUnwrap
import com.au.formpanda.extensions.setupOnBackPressedCallback
import com.au.formpanda.interfaces.OnClickListener
import dagger.hilt.android.AndroidEntryPoint


@AndroidEntryPoint
class WebViewFormFragment : BaseFragment<FragmentWebviewBinding>(R.layout.fragment_webview),
    OnClickListener {

    private var mUrl: String = ""
    private var onBackPressedCallback: OnBackPressedCallback? = null
    private val args: WebViewFormFragmentArgs by navArgs()

    override fun init() {
        getArgument()
        backPress()
    }

    private fun getArgument() {
        mUrl = args.url.safeUnwrap()
    }

    override fun onBind() {
        hideProgressBar()
        setWebView()
    }

    private fun setWebView() {
        binding?.apply {
            mWebView.configureWebView(progressBar = progressBar,
                url = mUrl,
                onPageStarted = {},
                onPageFinished = {})
            layoutHeader.clickListener = this@WebViewFormFragment
        }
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
            findNavController().popBackStack()
        }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        binding?.mWebView?.destroy()
        if (binding != null) {
            binding = null
        }
    }

}