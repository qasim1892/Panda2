/*
 * Copyright (c) 2024 Qasim Abbasi
 */

package com.au.formpanda.feature.main.data

import com.au.formpanda.common.CoroutineContextProvider
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.launch
import javax.inject.Inject

class LocalDBDelegateImpl @Inject constructor(
    private val mainRepository: MainRepository,
    private val contextProvider: CoroutineContextProvider,
) : LocalDBDelegate {

    override fun clearLocalTables(viewModelScope: CoroutineScope) {
        viewModelScope.launch(contextProvider.io) {
            mainRepository.clearLocalDbTables()
        }
    }
}
