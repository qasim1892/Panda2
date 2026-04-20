package com.au.formpanda.utils

import com.google.firebase.crashlytics.FirebaseCrashlytics

object FirebaseApiLogger {
    fun logApi(
        apiName: String,
        method: String,
        responseCode: Int,
        userId: Int,
        message: String? = null,
        throwable: Throwable? = null
    ) {

        val crashlytics = FirebaseCrashlytics.getInstance()
        val isFailure = responseCode !in 200..299 || throwable != null

        val status = if (isFailure) "FAILURE" else "SUCCESS"
        if (isFailure) {
            // Attach structured metadata
            crashlytics.setCustomKey("api_name", apiName.take(80))
            crashlytics.setCustomKey("method", method)
            crashlytics.setCustomKey("response_code", responseCode)
            crashlytics.setCustomKey("user_id", userId)
            crashlytics.setCustomKey("status", status)
            userId.let {
                crashlytics.log("user_id: $it")
            }
            apiName.let {
                crashlytics.log("api_url: ${it.take(400)}")
            }
            message?.let {
                crashlytics.log("message: ${it.take(100)}")
            }
            responseCode.let {
                crashlytics.log("status_code: $it")
            }
            method.let {
                crashlytics.log("method: $it")
            }

            // Record as non-fatal
            crashlytics.recordException(
                throwable ?: Exception(
                    "API_FAILURE: $apiName | UserId: $userId | code=$responseCode | Message=$message"
                )
            )
        }
    }
}
