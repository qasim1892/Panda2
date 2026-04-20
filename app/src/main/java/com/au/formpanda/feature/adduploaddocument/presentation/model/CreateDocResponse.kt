/*
 * Copyright (c) 2024 Qasim Abbasi
 */

package com.au.formpanda.feature.adduploaddocument.presentation.model

import androidx.room.ColumnInfo
import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "upload_type")
data class UploadType(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    @ColumnInfo(name = "document_type_id") val documentTypeID: Int,
    @ColumnInfo(name = "document_type_name") val documentTypeName: String,
){
    var isSelected: Boolean = false
}
