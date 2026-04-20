package com.au.formpanda.network.response

import retrofit2.Response

data class ApiResult<R>(
    var data: R? = null,val header:R?=null, var response: Response<R>? = null, var exception: Exception? = null
) {
    val isSuccess: Boolean
        get() = exception == null
}