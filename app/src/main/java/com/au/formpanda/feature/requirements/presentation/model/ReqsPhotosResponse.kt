/*
 * Copyright (c) 2024 Qasim Abbasi
 */

package com.au.formpanda.feature.requirements.presentation.model

import android.os.Parcelable
import androidx.room.Entity
import androidx.room.PrimaryKey
import com.au.formpanda.extensions.mergeBase64Parts
import com.au.formpanda.utils.Utils.PDF_DOC
import kotlinx.parcelize.Parcelize

data class ChecklistPhotosResponse(
    val jobChecklistPhotosResponse: ArrayList<CheckListPhoto>? = arrayListOf(),
)

@Parcelize
@Entity(tableName = "req_photos")
data class CheckListPhoto(
    @PrimaryKey val identifier: String,
    val id: Int,
    val createdByID: Int,
    val photoURL: String?,
    var photoBase64: String? = null,
    val photoBase64Part2: String? = null,
    val photoBase64Part3: String? = null,
    val photoPath: String? = null,
    val fileExtension: String? = null,
    val scannedCode: String?,
    val jobID: Int?,
    var checklistClassTypeID: Int,
    var isSelected: Boolean = false,
    val jobChecklistTemplateItemID: Int,
    val createdOn: String? = "",
    var isSync: Boolean = true,
    var isDeleted: Boolean = false,
    var submissionStageId: Int? = 0,
    val latitude: String? = "0.0",
    val longitude: String? = "0.0",
    val photoCaptureTime: String = "",
    val timestamp: Int? = 0,
    val uploadTypeId: Int? = 0,
    val source: String?,
    val isOnlineCapture: Boolean?
) : Parcelable {
    val displayImageData: String?
        get() {
            val isPdf = fileExtension.equals(PDF_DOC, ignoreCase = true)
            return if (isPdf) {
                photoPath
            } else {
                val mergedBase64 = mergeBase64Parts(photoBase64, photoBase64Part2, photoBase64Part3)
                when {
                    mergedBase64.isNotEmpty() -> mergedBase64
                    !photoURL.isNullOrEmpty() -> photoURL
                    else -> null
                }
            }
        }
}