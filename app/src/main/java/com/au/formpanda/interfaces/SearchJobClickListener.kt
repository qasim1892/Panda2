/*
 * Copyright (c) 2024 Qasim Abbasi
 */

package com.au.formpanda.interfaces

fun interface SearchJobClickListener {
    fun onFilterApply(jobTypeList: ArrayList<Int>, jobStatusList:ArrayList<Int>)
}