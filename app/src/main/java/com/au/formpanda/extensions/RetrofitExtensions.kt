/*
 * Copyright (c) 2024 Qasim Abbasi
 */

package com.au.formpanda.extensions

import retrofit2.Retrofit

inline fun <reified T> createService(retrofit: Retrofit): T {
    return retrofit.create(T::class.java)
}