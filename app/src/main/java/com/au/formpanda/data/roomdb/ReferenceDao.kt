package com.au.formpanda.data.roomdb

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import com.au.formpanda.feature.resources.presentation.model.ResourceResponse

@Dao
interface ReferenceDao {
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    fun insert(referenceResponse: List<ResourceResponse>)

    @Query("SELECT * FROM resource where jobID=:jobId")
    suspend fun getLocalReferenceByJobId(jobId: Int): List<ResourceResponse>?

    @Query("DELETE FROM resource")
    fun deleteReferencesTable()
}
