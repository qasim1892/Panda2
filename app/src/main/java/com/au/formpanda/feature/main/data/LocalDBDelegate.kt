/*
 * Copyright (c) 2024 Qasim Abbasi
 */

package com.au.formpanda.feature.main.data

import kotlinx.coroutines.CoroutineScope

interface LocalDBDelegate {
    fun clearLocalTables(viewModelScope: CoroutineScope)
}