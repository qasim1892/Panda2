package com.au.formpanda.network.interceptors

import android.content.Context
import com.au.formpanda.utils.Utils
import okhttp3.Interceptor
import okhttp3.Response
import java.io.IOException

class NoConnectionInterceptor(
    private val context: Context
) : Interceptor {
    @Throws(IOException::class)
    override fun intercept(chain: Interceptor.Chain): Response {
        if (!Utils.isConnectionOn(context = context)) {
            throw NoConnectivityException(context = context)
        }
        return chain.proceed(chain.request())
    }

    class NoConnectivityException(val context: Context) : IOException() {
        override val message: String
            get() = "Please check your internet or try again later."
    }
}

