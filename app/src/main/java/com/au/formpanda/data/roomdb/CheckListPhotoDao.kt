package com.au.formpanda.data.roomdb

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import com.au.formpanda.feature.requirements.presentation.model.CheckListPhoto

@Dao
interface CheckListPhotoDao {
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertCheckListPhoto(photo: CheckListPhoto)

    @Insert(onConflict = OnConflictStrategy.IGNORE)
    fun insertCheckListPhotos(photos: List<CheckListPhoto>)

    @Query("SELECT * FROM req_photos WHERE jobID = :jobId AND jobChecklistTemplateItemID = :templateId AND isDeleted = 0")
    suspend fun getPhotosByJobIdAndTemplateId(jobId: Int, templateId: Int): List<CheckListPhoto>

    @Query("SELECT identifier,fileExtension,scannedCode,isDeleted,id,createdByID,checklistClassTypeID,isSelected,jobChecklistTemplateItemID,isSync,photoCaptureTime FROM req_photos WHERE jobID = :jobId AND jobChecklistTemplateItemID = :templateId AND isDeleted = 0")
    suspend fun getBarcodePhotos(jobId: Int, templateId: Int): List<CheckListPhoto>

    @Query("SELECT * FROM req_photos WHERE jobID = :jobId AND jobChecklistTemplateItemID = :templateId AND isDeleted = 1")
    suspend fun getLocallayDeletedPhotosByJobIdAndTemplateId(
        jobId: Int, templateId: Int
    ): List<CheckListPhoto>

    @Query("SELECT id FROM req_photos WHERE jobID = :jobId AND jobChecklistTemplateItemID = :templateId AND isDeleted = 0")
    suspend fun getPhotosCount(jobId: Int, templateId: Int): List<Int>

    @Query("SELECT * FROM req_photos WHERE jobID = :jobId AND jobChecklistTemplateItemID = :templateId AND isDeleted = 0 AND identifier !=:identifier")
    fun getActivePhotos(jobId: Int, templateId: Int, identifier: String): List<CheckListPhoto>

    @Query("DELETE FROM req_photos WHERE scannedCode = :scannedCode AND isSync = 0")
    suspend fun deleteCheckListPhotoScannedCode(scannedCode: String)

    @Query("SELECT * FROM req_photos WHERE jobID = :jobId AND jobChecklistTemplateItemID = :templateId AND isSync = 0")
    fun getOfflinePhotosList(jobId: Int, templateId: Int): List<CheckListPhoto>

    @Query("UPDATE req_photos SET isDeleted = 1 , isSync = 0 WHERE identifier = :identifier AND jobChecklistTemplateItemID = :templateId ")
   suspend fun updateIsDeletedStatusByIdentifier(identifier: String, templateId: Int)

    @Query("SELECT id FROM req_photos WHERE jobID = :jobId AND jobChecklistTemplateItemID = :templateId AND isDeleted = 0")
    fun getPhotoCountLocally(jobId: Int, templateId: Int): List<Int>

    @Query("SELECT id FROM req_photos WHERE jobID = :jobId AND jobChecklistTemplateItemID = :templateId AND isSync = 0 AND isDeleted = 0 ")
    fun getUnsyncedPhotoCountLocally(jobId: Int, templateId: Int): List<Int>

    @Query(
        value = """
     SELECT * FROM req_photos WHERE isSync = 0 AND (photoURL LIKE '/9j/%' OR photoBase64 LIKE '/9j/%' OR photoURL IS NULL)"""
    )
    suspend fun getAllOfflinePhotosList(): List<CheckListPhoto>

    @Query("SELECT * FROM req_photos WHERE isDeleted = 1 AND isSync = 0 ")
    suspend fun getAllOfflineDeletedPhotosList(): List<CheckListPhoto>

    @Query(
        """
    UPDATE req_photos 
    SET 
        id = :id, 
        createdByID = :createdByID, 
        photoURL = :photoURL, 
        scannedCode = :scannedCode, 
        jobID = :jobID, 
        checklistClassTypeID = :checklistClassTypeID, 
        jobChecklistTemplateItemID = :jobChecklistTemplateItemID, 
        createdOn = :createdOn, 
        isSync = 1, 
        latitude = :latitude, 
        longitude = :longitude, 
        isDeleted = :isDeleted, 
        photoCaptureTime = :photoCaptureTime, 
        timestamp = :timestamp, 
        identifier = :identifier, 
        source = :source 
    WHERE identifier = :identifier
"""
    )
    suspend fun updateIsSyncStatusByIdentifier(
        id: Int,
        createdByID: Int,
        photoURL: String,
        scannedCode: String,
        jobID: Int,
        checklistClassTypeID: Int,
        jobChecklistTemplateItemID: Int,
        createdOn: String,
        latitude: String,
        longitude: String,
        isDeleted: Boolean,
        photoCaptureTime: String,
        timestamp: Int,
        identifier: String,
        source: String
    )

    @Query("SELECT * FROM req_photos WHERE identifier = :identifier and photoBase64 !=NULL")
    fun getPhotoByIdentifier(identifier: String?): CheckListPhoto?

    @Query("UPDATE req_photos SET isSync = 1, isDeleted = 1 WHERE id IN (:ids)")
    suspend fun updateIsSyncAndIsDeletedStatusByIds(ids: List<Int>?)

    @Query("DELETE FROM req_photos where identifier!=:identifier and jobChecklistTemplateItemID=:jobChecklistTemplateItemID and jobID=:jobId and isSync=1")
    fun deleteSyncedPhoto(identifier: String?,jobId: Int,jobChecklistTemplateItemID: Int)
}
