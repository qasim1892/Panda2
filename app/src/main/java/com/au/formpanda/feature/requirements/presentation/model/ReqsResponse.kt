/*
 * Copyright (c) 2024 Qasim Abbasi
 */

package com.au.formpanda.feature.requirements.presentation.model

import android.os.Parcelable
import androidx.room.ColumnInfo
import androidx.room.Entity
import androidx.room.PrimaryKey
import com.au.formpanda.extensions.isYearLessThan1900
import com.au.formpanda.extensions.parseInputDateToCustomFormat
import com.au.formpanda.utils.Utils.DISPLAY_DATE_TIME_FORMAT
import kotlinx.parcelize.IgnoredOnParcel
import kotlinx.parcelize.Parcelize

@Parcelize
@Entity(tableName = "reqs_table")
data class ReqResponse(
    @PrimaryKey val jobChecklistTemplateItemID: Int,
    val id: Int? = null,
    val checkListClassTypeID: Int? = null,
    val checkListClassTypeName: String? = null,
    val checkListPhotoTypeId: Int? = null,
    val checkListPhotoTypeName: String? = null,
    val checkListTemplateID: Int? = null,
    val checklistTemplateItemID: Int? = null,
    val createdByName: String? = null,
    val createdOn: String? = null,
    val deletedByID: Int? = null,
    val folderName: String? = null,
    val isAllowUploadPhotoFromGallery: Boolean? = null,
    val isAtLeastOne: Boolean? = null,
    var isChecked: Boolean? = null,
    var isUnSynced: Boolean = false,
    val isCustomCheckItem: Boolean? = null,
    val isDeleteable: Boolean? = null,
    val isDeleted: Boolean? = null,
    val isDesignerSignature: Boolean? = null,
    val isEditable: Boolean? = null,
    val isElectricianSignature: Boolean? = null,
    val isHomeOwnerSignature: Boolean? = null,
    val isInstallerSignature: Boolean? = null,
    val isLinkToDocument: Boolean? = null,
    val isMapCaptureCustomField: Boolean? = null,
    val isMapCaptureExistingField: Boolean? = null,
    val isOtherSignature: Boolean? = null,
    val isSameAsTotalPanelAmount: Boolean? = null,
    val isSaveCopyTXT: Boolean? = null,
    val isSpecifyAmount: Boolean? = null,
    val itemName: String? = null,
    val requiredUploadCount: Int? = 0,
    val jobID: Int? = null,
    val jobVisitID: Int? = null,
    val mapCaptureId: Int? = null,
    val pdfLocationId: Int? = null,
    val pdfName: String? = null,
    val photoQualityId: Int? = null,
    val photoQualityName: String? = null,
    val scannedTitleHeader: String? = null,
    var selfieTypeId: Int? = null,
    val selfieTypeName: String? = null,
    val specifyAmountValue: Int? = null,
    val totalPanelAmount: Int? = null,
    val updatedByID: Int? = null,
    val updatedOn: String? = null,
    val uploadedPhotoCount: Int? = 0,
    val intervalMinutes: Int? = 0,
    val firstSelfieTime: String? = null,
    val secondSelfieTime: String? = null,
    val region: String? = null,
    val displayOrder: Int = 0,
    val resolution: Int?=1000
) : Parcelable {

    @IgnoredOnParcel
    var isSeparatorViewShown: Boolean = false
    val itemDetails: String
        get() {
            return "$checkListClassTypeName ($uploadedPhotoCount/$requiredUploadCount)"

        }

    val dateTime: String
        get() {
            val createdDate =
                createdOn!!.parseInputDateToCustomFormat(outputPattern = DISPLAY_DATE_TIME_FORMAT)
            return if (createdDate.isEmpty() || createdDate.isYearLessThan1900(
                    DISPLAY_DATE_TIME_FORMAT
                )
            ) {
                ""
            } else {
                createdDate
            }
        }

}

data class ClassTypeIdAndTemplateItemId(
    val jobChecklistTemplateItemID: Int,
    val checkListClassTypeID: Int,
)