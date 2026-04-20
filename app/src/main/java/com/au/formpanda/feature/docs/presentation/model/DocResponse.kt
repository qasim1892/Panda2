/*
 * Copyright (c) 2024 Qasim Abbasi
 */

package com.au.formpanda.feature.docs.presentation.model

import androidx.room.Entity
import androidx.room.PrimaryKey
import com.au.formpanda.R
import com.au.formpanda.extensions.getFileExtension
import com.au.formpanda.extensions.isImage

@Entity(tableName = "documents", primaryKeys = ["jobId", "documentId", "documentTypeId"])
data class Document(
    val id: Int = 0,
    var jobId: Int,
    val isPDFUpload: Boolean = false,
    val documentURL: String,
    val isEditableDocument: Boolean = false,
    val documentFileName: String,
    val documentId: Int,
    val documentSubTypeId: Int,
    val documentSubTypeName: String,
    val documentTypeId: Int,
    val documentTypeName: String,
    val isDeleted: Boolean,
    val parentId: Int,
    val parentType: String
) {
    var showBottomLine: Boolean = false
    val placeHolderIcon: Int
        get() = if (documentFileName.getFileExtension().isImage()) {
            R.drawable.image_placeholder
        } else {
            R.drawable.ic_pdf_icon
        }
}

@Entity(tableName = "ces_documents")
data class CesDocuments(
    @PrimaryKey val id: Int = 0,
    val documentTypeId: Int,
    val label: String,
    val documents: List<Document>,
    )

@Entity(tableName = "other_documents")
data class OtherDocuments(
    @PrimaryKey val id: Int = 0,
    val documentTypeId: Int,
    val label: String,
    val documents: List<Document>,
)

@Entity(tableName = "stc_documents")
data class StcDocuments(
    @PrimaryKey val id: Int = 0,
    val documentTypeId: Int,
    val label: String,
    val documents: List<Document>,
)

@Entity(tableName = "electricity_bill")
data class ElectricityBill(
    @PrimaryKey val id: Int = 0,
    val documentTypeId: Int,
    val label: String,
    val documents: List<Document>,
)

@Entity(tableName = "panel_invoice")
data class PanelInvoice(
    @PrimaryKey val id: Int = 0,
    val documentTypeId: Int,
    val label: String,
    val documents: List<Document>,
)




