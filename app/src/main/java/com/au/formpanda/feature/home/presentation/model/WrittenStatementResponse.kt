package com.au.formpanda.feature.home.presentation.model

import androidx.room.Entity
import androidx.room.PrimaryKey

data class WrittenStatementResponse(
    val designerStatement: List<StatementModel?>? = null,
    val electricianStatement: List<StatementModel?>? = null,
    val installerStatement: List<StatementModel?>? = null,
    val ownerStatement: List<StatementModel?>? = null,
    val retailerStatement: List<StatementModel?>? = null
)
@Entity(tableName = "written_statements")
data class StatementModel(
    @PrimaryKey val id: Int? = null,
    val tag: String? = null,
    val text: String? = null,
    val order: Int? = null,
    val parentTag: String? = null,
    val tagName: String? = null,
    val tagValue: String? = null,
    val isRadioButton: Boolean? = null,
    val jobTypeId: Int? = null,
    val style: String? = null,
    val writtenStatementId: Int? = null
)
