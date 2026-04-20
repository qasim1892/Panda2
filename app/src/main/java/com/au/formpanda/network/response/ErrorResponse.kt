package com.au.formpanda.network.response

import com.au.formpanda.extensions.safeUnwrap
import com.google.gson.Gson

data class ErrorResponse(
    val data: Any? = null,
    val errors: List<Error>? = emptyList(),
    val isSucceeded: Boolean = false,
    val message: String? = "",
    val statusCode: Int
) {
    fun getMessage(): Error =
        try {
            Gson().fromJson(Gson().toJson(message), Error::class.java)
        } catch (e: Exception) {
            Error("", message.safeUnwrap())
        }

    data class Error(
        val errorMessage: String,
        val propertyName: String
    )
}