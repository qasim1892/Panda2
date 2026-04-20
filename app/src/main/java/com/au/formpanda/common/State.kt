package com.au.formpanda.common

import com.au.formpanda.network.response.ErrorResponse


sealed class FetchState {
    data class Success<T>(val data: T?) : FetchState()
    data class Failure(val error: ErrorResponse) : FetchState()
    data class Loading(val show: Boolean = true) : FetchState()
}
