/*
 * Copyright (c) 2023 Qasim Abbasi
 */

package com.au.formpanda.network.interceptors

import com.au.formpanda.BuildConfig
import com.au.formpanda.data.UserPreferences
import okhttp3.Interceptor
import okhttp3.Response

class AuthorizationInterceptor(
    private val userPreferences: UserPreferences
) : Interceptor {
    override fun intercept(chain: Interceptor.Chain): Response {
        val accessToken = userPreferences.getAccessTokenSync()
        val request = chain.request()
        val requestBuilder = request.newBuilder()
        if (accessToken.isNotEmpty()) {
            requestBuilder.addHeader("Authorization", "Bearer $accessToken")

        }
        requestBuilder.addHeader("Secret-Key", BuildConfig.SECRET_KEY)
        return chain.proceed(requestBuilder.build())
    }
}