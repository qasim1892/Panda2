/*
 * Copyright (c) 2024 Qasim Abbasi
 */

package com.au.formpanda.feature.writtenstatements.data

import com.au.formpanda.application.AppDatabase
import com.au.formpanda.feature.home.presentation.model.StatementModel
import com.au.formpanda.feature.writtenstatements.presentaion.model.WrittenStatementResponse
import com.au.formpanda.network.apiservice.WrittenStatementApiService
import retrofit2.Response
import javax.inject.Inject

class WrittenStatementsRepositoryImpl @Inject constructor(private val signatureApiService: WrittenStatementApiService, private val appDatabase: AppDatabase) :
    WrittenStatementsRepository {

    override suspend fun getWrittenStatement(
        jobId: Int,
        statementType: Int
    ): Response<WrittenStatementResponse> {
        return signatureApiService.getWrittenStatement(jobId = jobId, statementType = statementType)
    }

    override suspend fun getWrittenStatementLocally(writtenStatementId : Int, jobTypeId : Int): List<StatementModel> {
        return appDatabase.writtenStatementDao().getStatements(writtenStatementId = writtenStatementId, jobTypeId = jobTypeId )
    }
}