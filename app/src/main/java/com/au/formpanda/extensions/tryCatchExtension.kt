/*
 * Copyright (c) 2024 Qasim Abbasi
 */

package com.au.formpanda.extensions

suspend fun <T> tryAndCatch(block: suspend () -> T): T {
    try {
        return block()
    } catch (ex: Exception) {
        logCrashlytics(
            throwable = ex,
            tag = "tryAndCatch",
            message = "tryAndCatch failed"
        )
        throw ex
    }
}