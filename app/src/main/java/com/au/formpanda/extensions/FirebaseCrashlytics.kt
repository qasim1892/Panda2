package com.au.formpanda.extensions

import com.au.formpanda.BuildConfig
import com.google.firebase.crashlytics.FirebaseCrashlytics

fun logCrashlytics(
    throwable: Throwable,
    tag: String? = null,
    message: String? = null,
    extras: Map<String, String>? = null
) {
    val crashlytics = FirebaseCrashlytics.getInstance()

    crashlytics.setCustomKey("source", tag ?: "unknown")

    message?.let {
        crashlytics.log(it)
    }

    extras?.forEach { (key, value) ->
        crashlytics.setCustomKey(key, value)
    }

    crashlytics.recordException(throwable)

    if (BuildConfig.DEBUG) {
        crashlytics.sendUnsentReports()
    }
}
