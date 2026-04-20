/*
 * Copyright (c) 2024 Qasim Abbasi
 */

package com.au.formpanda.interfaces

fun interface AddReferenceClickListener {
    fun onAddReferenceClicked(
        photo: String,
        title: String,
        description: String,
    )
}