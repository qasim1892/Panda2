package com.au.formpanda.data.roomdb

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Transaction
import com.au.formpanda.feature.home.presentation.model.JobsListResponse
import com.au.formpanda.feature.requirements.presentation.model.ReqResponse
import com.au.formpanda.feature.signaturedetails.presentation.model.Signature


@Dao
interface JobsListDao {

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    fun insertJobs(jobs: List<JobsListResponse>)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    fun insertChecklistItems(checklistItems: List<ReqResponse>)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    fun insertSignatures(signatures: List<Signature>)

    @Query("SELECT * FROM signature_table WHERE jobID = :jobID AND signatureTypeID = :signatureTypeID AND jobChecklistTemplateItemID = :jobChecklistTemplateItemID")
    fun getSignature(jobID: Int, signatureTypeID: Int, jobChecklistTemplateItemID: Int): Signature?

    @Transaction
    fun insertJobWithDetails(job: JobsListResponse) {
        insertJobs(jobs = listOf(job))

        job.requirementItems?.let {
            if (it.isNotEmpty()) insertChecklistItems(it)
        }

        job.signaturesList?.let { signatures ->
            if (signatures.isNotEmpty()) {
                val updatedSignatures = signatures.map { newSignature ->
                    val existingSignature = getSignature(
                        newSignature.jobID,
                        newSignature.signatureTypeID,
                        newSignature.jobChecklistTemplateItemID
                    )
                    if (existingSignature != null) {
                        if (!existingSignature.isSync) {
                            existingSignature
                        } else {
                            newSignature.copy(isSync = true)
                        }
                    } else {
                        newSignature.copy(isSync = true)
                    }
                }
                insertSignatures(signatures = updatedSignatures)
            }
        }
    }

    @Query("SELECT * FROM jobs_list WHERE jobId = :jobId AND jobVisitId = :jobVisitId AND jobTypeId = :jobTypeId")
    fun getJobsByDetails(jobId: Int, jobVisitId: Int, jobTypeId: Int): List<JobsListResponse>

    @Query("SELECT * FROM jobs_list WHERE jobId = :jobId")
    fun getJobsByJobId(jobId: Int): JobsListResponse?

    @Query("SELECT * FROM jobs_list WHERE userId = :userId")
    fun getJobsForUser(userId: Int): List<JobsListResponse>

    @Query("SELECT * FROM jobs_list WHERE substr(visitStartDate, 1, 10) BETWEEN :startDate AND :endDate AND userId = :userId AND visitStatusId = 1 ORDER BY jobId DESC")
    fun getOpenJobsByDate(startDate: String, endDate: String, userId: Int): List<JobsListResponse>

    @Query("""
    SELECT * FROM jobs_list 
    WHERE substr(visitStartDate, 1, 10) BETWEEN :startDate AND :endDate 
    AND (0 IN (:jobTypeIds) OR jobTypeId IN (:jobTypeIds)) 
    AND (0 IN (:jobStatusIds) OR visitStatusId IN (:jobStatusIds)) 
    AND (:userId = 0 OR userId = :userId) 
    ORDER BY jobId DESC
""")

    fun getJobsByType(
        startDate: String,
        endDate: String,
        jobTypeIds: List<Int>?,
        jobStatusIds: List<Int>?,
        userId: Int
    ): List<JobsListResponse>

    @Query("SELECT * FROM jobs_list WHERE  substr(visitStartDate, 1, 10) BETWEEN :startDate AND :endDate AND  visitStatusId = :jobStatusId ORDER BY jobId DESC")
    fun getJobsByStatus(
        startDate: String,
        endDate: String,
        jobStatusId: Int
    ): List<JobsListResponse>

    @Query("SELECT * FROM jobs_list WHERE visitStatusId = 1 AND userId = :userId")
    fun getOpenJobs(userId: Int): List<JobsListResponse>

    @Query("SELECT jobSubmissionStageId FROM jobs_list where jobId = :jobId")
    fun getJobStage(jobId: Int): Int

    @Query("SELECT * FROM jobs_list WHERE visitStatusId = 2")
    fun getCompletedJobs(): List<JobsListResponse>

    @Query("SELECT * FROM jobs_list WHERE userId = :userId")
    fun getAllJobs(userId: Int): List<JobsListResponse>

    @Query("SELECT COUNT(*) FROM jobs_list")
    fun getJobsCount(): Int

    @Query("DELETE FROM jobs_list WHERE isSync = 1")
    fun clearJobsTable()

    // to update job status in room db offline
    @Query("UPDATE jobs_list SET visitStatus = :visitStatus, visitStatusId = :visitStatusId WHERE jobId = :jobId")
    fun updateJobVisitStatus(jobId: Int, visitStatus: String, visitStatusId: Int)

    @Query("UPDATE jobs_list SET isSync = :isSync WHERE jobId = :jobId")
    fun updateJobVisitStatusToDataInQueue(jobId: Int, isSync: Boolean)

     @Query("UPDATE jobs_list SET nmi = :nmi WHERE jobId = :jobId")
    fun updateJobNmi(jobId: Int, nmi: String)

    @Query("SELECT * FROM jobs_list WHERE isSync = 0")
    fun getAllLocallyFinalizedJobs(): List<JobsListResponse>

    @Query("SELECT * FROM jobs_list WHERE isSync = 0 AND jobId = :jobId")
    fun getLocallyFinalizedJobById(jobId: Int?): JobsListResponse?

    @Query("DELETE FROM jobs_list where jobId in (:jobsIdList)")
    fun deleteJobs(jobsIdList: List<Int>)

    @Query(
        """
    SELECT * FROM jobs_list 
    WHERE userId = :userId AND (
        LOWER(jobId) LIKE '%' || LOWER(:searchQuery) || '%' OR
        LOWER(companyAbn) LIKE '%' || LOWER(:searchQuery) || '%' OR
        LOWER(fullName) LIKE '%' || LOWER(:searchQuery) || '%' OR
        LOWER(companyName) LIKE '%' || LOWER(:searchQuery) || '%' OR
        LOWER(completeAddressInstallation) LIKE '%' || LOWER(:searchQuery) || '%' OR
        LOWER(visitStatus) LIKE '%' || LOWER(:searchQuery) || '%' OR
        LOWER(organizationName) LIKE '%' || LOWER(:searchQuery) || '%' OR
        LOWER(jobVisitId) LIKE '%' || LOWER(:searchQuery) || '%' OR 
        LOWER('Data in Queue') LIKE '%' || LOWER(:searchQuery) || '%' OR
        LOWER(jobTypeName || '_' || jobId) LIKE '%' || LOWER(:searchQuery) || '%'
    ) 
    ORDER BY jobId DESC
    """
    )
    fun searchJobs(searchQuery: String, userId: Int): List<JobsListResponse>
}