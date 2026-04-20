package com.au.formpanda.feature.home.presentation.model

import com.au.formpanda.feature.requirements.presentation.model.ReqResponse
import com.au.formpanda.feature.signaturedetails.presentation.model.Signature

data class RequirementsResponse(
    val checklistItems: List<ReqResponse>? = listOf(),
    val signaturesList: List<Signature>? = listOf()
)