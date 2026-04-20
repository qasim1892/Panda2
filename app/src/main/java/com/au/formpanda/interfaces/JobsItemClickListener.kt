/*
 * Copyright (c) Qasim Abbasi 2023.
 */

package com.au.formpanda.interfaces

import android.view.View

fun interface JobsItemClickListener {
    fun onItemClick(
        view: View,
        jobId: Int?,
        name: String?,
        address: String?,
        jobTypeId: Int?,
        systemSize: String?,
        jobVisitId:Int?,
        jobVisitStatusId:Int?,
        jobTypeName: String?,
    )
}