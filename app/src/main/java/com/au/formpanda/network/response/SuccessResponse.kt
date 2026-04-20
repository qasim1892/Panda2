/*
 * Copyright (c) 2023 Qasim Abbasi
 */

package com.au.formpanda.network.response

import com.google.gson.Gson
import com.au.formpanda.extensions.safeUnwrap

data class SuccessResponse<T>(
    val `data`: T?,
    val errors: List<Error>?,
    val isSucceeded: Boolean,
    val message: String,
    val statusCode: Int
) {
    fun getMessage(): Error =
        try {
            Gson().fromJson(Gson().toJson(message), Error::class.java)
        } catch (_: Exception) {
            Error("", message.safeUnwrap())
        }

    data class Error(
        val errorMessage: String,
        val propertyName: String
    )
}