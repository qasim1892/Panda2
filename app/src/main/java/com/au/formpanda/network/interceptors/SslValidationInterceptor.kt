package com.au.formpanda.network.interceptors

import android.content.Context
import com.au.formpanda.extensions.logCrashlytics
import okhttp3.Interceptor
import okhttp3.Response
import java.io.IOException
import javax.net.ssl.SSLHandshakeException

class SslValidationInterceptor(
    private val context: Context
) : Interceptor {
    @Throws(IOException::class)
    override fun intercept(chain: Interceptor.Chain): Response {
        return try {
            chain.proceed(chain.request())
        } catch (ex: SSLHandshakeException) {
            if (ex.message?.contains("Chain validation failed", ignoreCase = true) == true) {
                logCrashlytics(
                    throwable = ex,
                    tag = "Chain validation failed",
                    message = "Chain validation failed in SslValidationInterceptor ${ex.localizedMessage}"
                )
                throw SslValidationException(context = context)
            }
            throw ex
        }
    }

    class SslValidationException(val context: Context) : IOException() {
        override val message: String
            get() = "We couldn't verify the connection securely. Please check your internet or try again later."
    }
}
