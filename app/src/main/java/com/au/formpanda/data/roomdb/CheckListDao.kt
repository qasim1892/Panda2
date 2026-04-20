package com.au.formpanda.data.roomdb

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Transaction
import com.au.formpanda.feature.joboverview.data.model.PhotoCountResult
import com.au.formpanda.feature.requirements.presentation.model.ClassTypeIdAndTemplateItemId
import com.au.formpanda.feature.requirements.presentation.model.ReqResponse

@Dao
interface CheckListDao {

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    fun saveChecklistToLocal(checklist: List<ReqResponse>)

    @Query("SELECT * FROM reqs_table WHERE jobID = :jobId ")
    suspend fun getChecklistFromLocal(jobId: Int): List<ReqResponse>

    @Query("DELETE FROM reqs_table")
    fun clearReqsTable()

    @Query("DELETE FROM reqs_table where jobID= :jobId")
    fun clearReqItems(jobId: Int)

    @Query("UPDATE reqs_table SET firstSelfieTime = CASE WHEN :selfieTypeId = 1 THEN :selfieTime else firstSelfieTime end, secondSelfieTime = CASE WHEN :selfieTypeId = 2 THEN :selfieTime else secondSelfieTime end WHERE jobId = :jobId")
    suspend fun updateSelfieTime(
        jobId: Int, selfieTime: String?, selfieTypeId: Int
    )
    @Query("""
    SELECT 
        CASE 
            WHEN :selfieTypeId = 1 THEN firstSelfieTime 
            WHEN :selfieTypeId = 2 THEN secondSelfieTime 
            ELSE NULL 
        END 
    FROM reqs_table 
    WHERE jobId = :jobId AND jobChecklistTemplateItemID = :templateId 
    LIMIT 1
""")
    suspend fun getLocalSelfieTime(
        jobId: Int,
        templateId: Int,
        selfieTypeId: Int
    ): String?

    @Query("UPDATE reqs_table SET isChecked = :isChecked WHERE jobId = :jobId AND jobChecklistTemplateItemID=:jobChecklistTemplateItemID")
    suspend fun updateIsChecked(
        jobId: Int, jobChecklistTemplateItemID: Int, isChecked: Boolean
    )

    @Query("UPDATE reqs_table SET uploadedPhotoCount = :uploadedCount WHERE jobId = :jobId AND jobChecklistTemplateItemID=:jobChecklistTemplateItemID")
    suspend fun updateUploadedCount(
        jobId: Int, jobChecklistTemplateItemID: Int, uploadedCount: Int
    )

    @Query("SELECT COUNT(*) FROM reqs_table")
    suspend fun getReqsCount(): Int
    @Query("""
    SELECT uploadedPhotoCount, requiredUploadCount 
    FROM reqs_table 
    WHERE jobID = :jobId AND isDeleted = 0
""")
    fun getItemsCount(jobId: Int): List<PhotoCountResult>
}