package com.au.formpanda.interfaces

fun interface OnSelfieTimeUpdateListener {
    fun onSelfieTimeUpdated(
        firstSelfieTime: String?,
        secondSelfieTime: String?,
        firstSelfieChecklistTemplateId: Int,
        secondSelfieChecklistTemplateId: Int,
    )
}