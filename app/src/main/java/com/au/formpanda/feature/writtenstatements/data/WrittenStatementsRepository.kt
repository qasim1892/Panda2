/*
 * Copyright (c) 2023 Qasim Abbasi
 */

package com.au.formpanda.feature.writtenstatements.data

import com.au.formpanda.feature.home.presentation.model.StatementModel
import com.au.formpanda.feature.writtenstatements.presentaion.model.WrittenStatementResponse
import retrofit2.Response

interface WrittenStatementsRepository {

    suspend fun getWrittenStatement(
        jobId: Int, statementType: Int,
    ): Response<WrittenStatementResponse>

    suspend fun getWrittenStatementLocally(writtenStatementId : Int, jobTypeId : Int): List<StatementModel>
}