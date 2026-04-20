package com.au.formpanda.network.interceptors

import com.au.formpanda.data.UserPreferences
import com.posthog.PostHog
import okhttp3.Interceptor
import okhttp3.Request
import okhttp3.Response

class PostHogApiInterceptor(private val userPreferences: UserPreferences) : Interceptor {

    override fun intercept(chain: Interceptor.Chain): Response {
        val request = chain.request()
        val userId = userPreferences.getUserIdSync()
        return try {
            val response = chain.proceed(request)
            logApi(
                request = request, response = response, id = userId, error = null
            )

            response

        } catch (e: Exception) {
            logApi(
                request = request, response = null, id = userId, error = e,
            )

            throw e
        }
    }

    private fun logApi(
        request: Request, response: Response?, error: Exception?, id: Int?
    ) {

        val url = request.url

        val properties: MutableMap<String, Any> = mutableMapOf(
            "host" to url.host,
            "\npath" to url.encodedPath,
            "\nmethod" to request.method,
        )

        response?.let {

            properties["\nstatus_code"] = it.code
            properties["\nis_success"] = it.isSuccessful
            properties["\nresponse_message"] = it.message

            when {
                it.code in 200..299 -> properties["result"] = "success"
                it.code in 400..499 -> properties["result"] = "client_error"
                it.code >= 500 -> properties["result"] = "server_error"
            }
        }

        error?.let {

            properties["result"] = "network_error"
            properties["\nerror_type"] = it.javaClass.simpleName
            properties["\nerror_message"] = it.message.orEmpty()
        }

        PostHog.capture(
            "api_call_$id", properties.toString()
        )
    }
}