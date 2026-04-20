package com.au.formpanda.extensions

import androidx.lifecycle.viewModelScope
import com.au.formpanda.base.BaseViewModel
import com.au.formpanda.common.events.NoConnectionEvent
import com.au.formpanda.common.events.UnauthorizedEvent
import com.au.formpanda.network.interceptors.NoConnectionInterceptor
import com.au.formpanda.network.interceptors.SslValidationInterceptor
import com.au.formpanda.network.response.ApiResult
import com.au.formpanda.network.response.ErrorResponse
import com.au.formpanda.service.SyncCallback
import com.google.gson.Gson
import kotlinx.coroutines.CoroutineExceptionHandler
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Deferred
import kotlinx.coroutines.Job
import kotlinx.coroutines.async
import kotlinx.coroutines.cancel
import kotlinx.coroutines.launch
import org.greenrobot.eventbus.EventBus
import retrofit2.Response
import java.io.IOException
import java.net.ConnectException
import java.net.SocketTimeoutException
import java.net.UnknownHostException
import kotlin.coroutines.cancellation.CancellationException

fun <R> BaseViewModel.doNetworkCallAsync(block: suspend () -> Response<R>): Deferred<Response<R>> {
    return viewModelScope.async(coroutineContextProvider.io) { block.invoke() }
}

suspend fun <R> Deferred<Response<R>>.awaitForResult(
    callback: SyncCallback? = null

): ApiResult<R> {

    val result = ApiResult<R>()

    try {
        val response = await()

        when (response.code()) {
            401 -> {
                EventBus.getDefault().post(UnauthorizedEvent(forceToLogin = true))

                if (!stopSyncSafely(callback = callback)) cancel("unauthorized")
                return result
            }

            else -> {
                result.response = response
                result.data = response.body()
            }
        }

    } catch (ex: NoConnectionInterceptor.NoConnectivityException) {
        result.exception = ex
        if (!stopSyncSafely(callback)) cancel("noInternet")

    } catch (ex: SocketTimeoutException) {
        result.exception = ex
        if (!stopSyncSafely(callback)) cancel("timeOut")

    } catch (ex: UnknownHostException) {
        result.exception = ex
        if (!stopSyncSafely(callback)) cancel("UnknownHostException")

    } catch (ex: SslValidationInterceptor.SslValidationException) {
        result.exception = ex
        if (!stopSyncSafely(callback)) cancel("chainValidation")

    } catch (ex: CancellationException) {
        throw ex

    } catch (ex: ConnectException) {
        result.exception = ex
        if (!stopSyncSafely(callback)) cancel("serverUnreachable")

    } catch (ex: IOException) {
        result.exception = ex
        if (!stopSyncSafely(callback)) cancel("ioException")

    } catch (ex: Exception) {
        result.exception = ex
        if (!stopSyncSafely(callback)) cancel("unknownException")
    }

    return result
}

private fun stopSyncSafely(callback: SyncCallback?): Boolean {
    return if (callback != null) {
        callback.onSyncFailed()
        true
    } else {
        false
    }
}

fun <T> Response<T>.errorResponse(): ErrorResponse? {
    val stringError = errorBody()?.string()
    if (stringError.isNullOrEmpty()) return null
    return try {
        val errorResult = Gson().fromJson(stringError, ErrorResponse::class.java)
        errorResult.let {
            ErrorResponse(
                isSucceeded = it.isSucceeded.safeUnwrap(),
                statusCode = it.statusCode,
                message = it.message.safeUnwrap(),
                data = it.data,
                errors = it.errors.safeUnwrap()
            )
        }
    } catch (exception: Exception) {
        ErrorResponse(
            isSucceeded = false,
            statusCode = code(),
            message = exception.message.safeUnwrap(),
            data = null,
            errors = emptyList()
        )
    }
}

fun <R> ApiResult<R>.onSuccessResult(block: (R) -> Unit): ApiResult<R> {
    if (this.isSuccess) {
        response?.body()?.notNull { block(it) }
    }
    return this
}

fun <R> ApiResult<R>.onFailureResult(block: (ErrorResponse) -> Unit) {
    if (!this.isSuccess) {
        if (exception is CancellationException) return
        exception.notNull {
            if (exception is UnknownHostException) {
                val errorMessage = "An error occurred"
                val errorCode = response?.code() ?: 0
                block(ErrorResponse(statusCode = errorCode, message = errorMessage))
            } else {
                val errorMessage = it.localizedMessage ?: "Error found"
                val errorCode = response?.code() ?: 0
                block(ErrorResponse(statusCode = errorCode, message = errorMessage))
            }
        }
    } else {
        response?.errorResponse().notNull {
            block(it)
        }
    }
}

fun BaseViewModel.ioJob(block: suspend CoroutineScope.() -> Unit): Job {
    return viewModelScope.launch(coroutineContextProvider.io) {
        block()
    }
}

fun exceptionHandler(isEventCall: Boolean = false): CoroutineExceptionHandler {
    return CoroutineExceptionHandler { _, _ ->
        if (isEventCall) {
            EventBus.getDefault().post(NoConnectionEvent(isConnected = true))
        }
    }
}
