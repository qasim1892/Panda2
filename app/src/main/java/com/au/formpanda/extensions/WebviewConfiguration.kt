/*
 * Copyright (c) 2024 Qasim Abbasi
 */

package com.au.formpanda.extensions

import android.annotation.SuppressLint
import android.content.ActivityNotFoundException
import android.content.Context
import android.content.Intent
import android.graphics.Bitmap
import android.webkit.WebChromeClient
import android.webkit.WebResourceRequest
import android.webkit.WebSettings
import android.webkit.WebView
import android.webkit.WebViewClient
import android.widget.ProgressBar
import androidx.core.net.toUri
import com.au.formpanda.R


@SuppressLint("SetJavaScriptEnabled")
fun WebView.configureWebView(
    progressBar: ProgressBar,
    url: String,
    onPageStarted: (() -> Unit)? = null,
    onPageFinished: (() -> Unit)? = null
) {
    val webSettings: WebSettings = settings
    webSettings.apply {
        javaScriptEnabled = true
        useWideViewPort = true
        displayZoomControls = false
        builtInZoomControls = true
        domStorageEnabled = true
        loadWithOverviewMode = true
        cacheMode = WebSettings.LOAD_CACHE_ELSE_NETWORK
        setInitialScale(1)
        setSupportZoom(true)
        defaultTextEncodingName = context.getString(R.string.utf_8)
        userAgentString = userAgentString.replace("Mobile", "eliboM").replace("Android", "diordnA")

    }

    webChromeClient = object : WebChromeClient() {
        override fun onProgressChanged(view: WebView?, newProgress: Int) {
            super.onProgressChanged(view, newProgress)
            if (newProgress == 100) {
                progressBar.gone()
            } else {
                progressBar.visible()
                progressBar.progress = newProgress
            }
        }


    }
    webViewClient = object : WebViewClient() {
        override fun onPageStarted(view: WebView?, url: String?, favicon: Bitmap?) {
            super.onPageStarted(view, url, favicon)
            progressBar.visible()
            onPageStarted?.invoke()
        }

        override fun onPageFinished(view: WebView?, url: String?) {
            super.onPageFinished(view, url)
            progressBar.gone()
            onPageFinished?.invoke()
        }

        override fun onLoadResource(view: WebView?, url: String?) {
            super.onLoadResource(view, url)/* if (Utils.isTablet(context).not()) {
                 view?.evaluateJavascript(
                     "document.querySelector('meta[name=\"viewport\"]').setAttribute('content', 'width=600px, initial-scale=' + (document.documentElement.clientWidth / 1024));",
                     null
                 )
             }*/
        }

        override fun shouldOverrideUrlLoading(
            view: WebView?, request: WebResourceRequest?
        ): Boolean {
            val url = request?.url.toString()

            return when {
                url.startsWith("mailto:") -> {
                    handleMailTo(url, view?.context)
                    true
                }

                else -> false
            }
        }

    }

    loadUrl(url)
}

fun handleMailTo(mailUrl: String, context: Context?) {
    context?.let {
        val emailIntent = Intent(Intent.ACTION_SENDTO).apply {
            data = mailUrl.toUri()
        }
        try {
            it.startActivity(emailIntent)
        } catch (ex: ActivityNotFoundException) {
            logCrashlytics(
                throwable = ex,
                tag = "handleMailTo",
                message = "handleMailTo failed"
            )
        }
    }
}

