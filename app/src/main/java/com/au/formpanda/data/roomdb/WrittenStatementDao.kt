package com.au.formpanda.data.roomdb

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import com.au.formpanda.feature.home.presentation.model.StatementModel

@Dao
interface WrittenStatementDao {
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    fun insertStatements(statements: List<StatementModel>)

    @Query("SELECT * FROM written_statements WHERE writtenStatementId = :writtenStatementId And jobTypeId = :jobTypeId")
    fun getStatements(writtenStatementId: Int, jobTypeId : Int): List<StatementModel>

    @Query("DELETE FROM written_statements")
    fun clearStatementsTable()

    @Query("SELECT * FROM written_statements")
    fun checkStatementTableCount() : List<StatementModel>
}
