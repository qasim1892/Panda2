/*
 * Copyright (c) 2024 Qasim Abbasi
 */

package com.au.formpanda.feature.home.data.model

data class JobsListRequest(
    val fromDate: String?=null,
    val installerId:Int?=null,
    val isDeleted: Boolean?=true,
    val jobStatus: List<Int>?= emptyList(),
    val jobType: List<Int>?= emptyList(),
    val pageNumber: Int?=0,
    val pageSize: String?="",
    val sortColumn: String="",
    val sortDirection: String="",
    val toDate: String?=null
)