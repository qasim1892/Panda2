package com.au.formpanda.data.roomdb

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Transaction
import com.au.formpanda.feature.signaturedetails.presentation.model.Signature

@Dao
interface SignatureDao {

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    fun insertSignatures(signatures: List<Signature>)

    @Transaction
    fun insertSignaturesDetails(signaturesList: List<Signature>) {
        signaturesList.let { signatures ->
            if (signatures.isNotEmpty()) {
                val updatedSignatures = signatures.map { newSignature ->
                    val localSignature = getSignature(
                        jobID = newSignature.jobID,
                        signatureTypeID = newSignature.signatureTypeID,
                        jobChecklistTemplateItemID = newSignature.jobChecklistTemplateItemID
                    )

                    if (localSignature != null) {
                        deleteSignaturesOfJob(
                            jobId = localSignature.jobID,
                            jobChecklistTemplateItemID = localSignature.jobChecklistTemplateItemID
                        )
                        if (!localSignature.isSync) {
                            localSignature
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

    @Query("SELECT * FROM signature_table WHERE jobID = :jobId AND  jobChecklistTemplateItemID = :jobCheckListTemplateItemId")
    fun getSignaturesByJobDetails(jobId: Int, jobCheckListTemplateItemId: Int): List<Signature>

    @Query("SELECT * FROM signature_table WHERE jobID = :jobId ")
    fun getSignaturesOfASingleJob(jobId: Int): List<Signature>

    @Query("SELECT * FROM signature_table WHERE isSync = 0 AND (signatureURL IS NULL OR signatureURL = '')")
    fun getUnsyncedSignaturesOfAllJobs(): List<Signature>

    @Query("SELECT id FROM signature_table WHERE jobID = :jobId AND jobChecklistTemplateItemID = :templateId AND (signatureURL IS NOT NULL OR signatureBase64 IS NOT NULL)")
    fun getSignatureCountLocally(jobId: Int, templateId: Int): List<Int>


    @Query("SELECT * FROM signature_table WHERE jobID = :jobId AND jobChecklistTemplateItemID = :templateId AND isSync = 0")
    fun getUnsyncedSignatureCountLocally(jobId: Int, templateId: Int): List<Signature>

    @Query("UPDATE signature_table SET signatureURL = :signatureURL,signatureBase64 = :signatureBase64,photoCaptureTime=:photoCaptureTime,latitude = :latitude,longitude = :longitude,isOTPVerified = :isOTPVerified, is_Design_Modified = :isDesignModified,is_Grid_Connected = :isGridConnected,is_Third_Group = :isThirdGroup,isOnlineCapture=:isOnlineCapture,gridConnectionTypeId = :gridConnectionTypeId,signatureSelfie=:signatureSelfie, isEmployee = :isEmployee, isSync = :isSync, identifier = :identifier, source = :source WHERE jobId = :jobId AND jobChecklistTemplateItemID = :jobChecklistTemplateItemID AND signatureTypeId = :signatureTypeId")
    fun saveSignatureRequest(
        signatureURL: String,
        signatureBase64: String,
        jobId: Int,
        jobChecklistTemplateItemID: Int,
        signatureTypeId: Int,
        isSync: Boolean,
        latitude: String,
        longitude: String,
        isDesignModified: Boolean? = null,
        isGridConnected: Boolean? = null,
        isThirdGroup: Boolean? = null,
        gridConnectionTypeId: Int = 0,
        photoCaptureTime: String = "",
        isEmployee: Boolean? = null,
        identifier: String? = "",
        isOTPVerified: Boolean?,
        isOnlineCapture: Boolean?,
        signatureSelfie: String? = "",
        source: String? = ""
    )

    @Query("DELETE FROM signature_table WHERE jobId = :jobId AND jobChecklistTemplateItemID = :jobChecklistTemplateItemID AND isSync = 1")
    fun deleteSignaturesOfJob(jobId: Int, jobChecklistTemplateItemID: Int)

    @Query("SELECT * FROM signature_table WHERE jobID = :jobID AND signatureTypeID = :signatureTypeID AND jobChecklistTemplateItemID = :jobChecklistTemplateItemID")
    fun getSignature(jobID: Int, signatureTypeID: Int, jobChecklistTemplateItemID: Int): Signature?

    @Query("UPDATE signature_table SET isGPSLOCAvailable = :isGpsAvaliable, isSignatureCaptured=:isSignatureCaptured, isOTPVerified= :isOTPVerified WHERE jobID = :jobID AND signatureTypeID = :signatureTypeID AND jobChecklistTemplateItemID = :jobChecklistTemplateItemID")
    fun updateInfo(
        jobID: Int,
        signatureTypeID: Int,
        jobChecklistTemplateItemID: Int,
        isGpsAvaliable: Boolean,
        isSignatureCaptured: Boolean,
        isOTPVerified: Boolean
    )

}
