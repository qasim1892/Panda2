package com.au.formpanda.network.interceptors

import com.au.formpanda.data.UserPreferences
import com.au.formpanda.extensions.safeUnwrap
import com.au.formpanda.utils.FirebaseApiLogger
import okhttp3.Interceptor
import okhttp3.Response

class FirebaseLoggingInterceptor(private val userPreferences: UserPreferences) : Interceptor {
    override fun intercept(chain: Interceptor.Chain): Response {
        val request = chain.request()
        val startTime = System.currentTimeMillis()
        val apiName = request.url.encodedPath.safeUnwrap()
        val userId = userPreferences.getUserIdSync()

        return try {
            val response = chain.proceed(request)
            val duration = System.currentTimeMillis() - startTime

            FirebaseApiLogger.logApi(
                apiName = apiName,
                method = request.method.safeUnwrap(),
                responseCode = response.code.safeUnwrap(),
                userId = userId,
                message = response.message,
                throwable = null
            )

            response

        } catch (e: Exception) {
            FirebaseApiLogger.logApi(
                apiName = apiName,
                method = request.method,
                responseCode = -1,
                userId =userId,
                message = e.localizedMessage,
                throwable = e
            )

            throw e
        }
    }
}
