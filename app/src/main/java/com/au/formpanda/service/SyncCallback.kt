package com.au.formpanda.service

import android.content.Context


interface SyncCallback {
    fun onSyncFinished()
    fun onSyncFailed(error: String? = null)
    val context: Context
    val userId: Int
}
