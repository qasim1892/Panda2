package com.au.formpanda.data.roomdb

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import com.au.formpanda.feature.home.presentation.model.OverallProgressResponse

@Dao
interface PieChartDao {
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    fun insertIntoPieChart(overallProgressResponse: OverallProgressResponse)

    @Query("SELECT * FROM pie_chart")
    suspend fun getPieChartData(): OverallProgressResponse?

    @Query("DELETE FROM pie_chart")
    fun clearPieChartTable()
}
