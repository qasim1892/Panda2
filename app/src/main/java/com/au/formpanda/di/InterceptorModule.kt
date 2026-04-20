/*
 * Copyright (c) 2023 Qasim Abbasi
 */

package com.au.formpanda.di

import android.content.Context
import com.au.formpanda.data.UserPreferences
import com.au.formpanda.network.interceptors.AuthorizationInterceptor
import com.au.formpanda.network.interceptors.FirebaseLoggingInterceptor
import com.au.formpanda.network.interceptors.NoConnectionInterceptor
import com.au.formpanda.network.interceptors.PostHogApiInterceptor
import com.au.formpanda.network.interceptors.SslValidationInterceptor
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import okhttp3.Interceptor
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
object InterceptorModule {
    @AuthorizationInterceptorQualifier
    @Provides
    @Singleton
    fun provideAuthorizationInterceptor(
        preferences: UserPreferences
    ): Interceptor {
        return AuthorizationInterceptor(userPreferences = preferences)
    }

    @NoConnectionInterceptorQualifier
    @Provides
    @Singleton
    fun provideNoConnectionInterceptorInterceptor(
        @ApplicationContext context: Context
    ): Interceptor {
        return NoConnectionInterceptor(context = context)
    }

    @SslValidationInterceptorQualifier
    @Provides
    @Singleton
    fun provideSslValidationInterceptor(
        @ApplicationContext context: Context
    ): Interceptor {
        return SslValidationInterceptor(context = context)
    }

    @FirebaseLoggingInterceptorQualifier
    @Provides
    @Singleton
    fun provideFirebaseLoggingInterceptor(
        preferences: UserPreferences
    ): Interceptor {
        return FirebaseLoggingInterceptor(userPreferences = preferences)
    }

    @PostHogApInterceptorQualifier
    @Provides
    @Singleton
    fun providePostHogInterceptor(
        preferences: UserPreferences
    ): Interceptor {
        return PostHogApiInterceptor(userPreferences = preferences)
    }

}
