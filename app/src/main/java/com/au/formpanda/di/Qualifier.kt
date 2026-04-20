/*
 * Copyright (c) 2023 Qasim Abbasi
 */

package com.au.formpanda.di

import javax.inject.Qualifier

@Qualifier
@Retention(AnnotationRetention.BINARY)
annotation class AuthorizationInterceptorQualifier
@Qualifier
@Retention(AnnotationRetention.BINARY)
annotation class FirebaseLoggingInterceptorQualifier

@Qualifier
@Retention(AnnotationRetention.BINARY)
annotation class NoConnectionInterceptorQualifier

@Qualifier
@Retention(AnnotationRetention.BINARY)
annotation class SslValidationInterceptorQualifier

@Qualifier
@Retention(AnnotationRetention.BINARY)
annotation class PostHogApInterceptorQualifier


@Qualifier
@Retention(AnnotationRetention.BINARY)
annotation class RetrofitLogin

@Qualifier
@Retention(AnnotationRetention.BINARY)
annotation class RetrofitSTC

@Qualifier
@Retention(AnnotationRetention.BINARY)
annotation class RetrofitGoogleTimeZone





