/*
 * Copyright (c) 2023 Qasim Abbasi
 */

package com.au.formpanda.common.events

data class UnauthorizedEvent(val forceToLogin: Boolean = true)