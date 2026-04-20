package com.au.formpanda.feature.home.presentation.model

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity("pie_chart")
data class OverallProgressResponse(
    @PrimaryKey(autoGenerate = true) val id: Int,
    val completedJobPercentage: Double?=null,
    val completedJobs: Int?,
    val openJobPercentage: Double?=null,
    val openJobs: Int?,
    val totalJobs: Int?
)
