/*
 * Copyright (c) 2023 Qasim Abbasi
 */

package com.au.formpanda.network.apiservice

import com.au.formpanda.feature.writtenstatements.presentaion.model.WrittenStatementResponse
import retrofit2.Response
import retrofit2.http.GET
import retrofit2.http.Path

fun interface WrittenStatementApiService {
    @GET("/api/job/{jobId}/written-statements/type/{statementType}/get")
    suspend fun getWrittenStatement(
        @Path("jobId") jobId: Int,
        @Path("statementType") statementType: Int,
    ): Response<WrittenStatementResponse>
}