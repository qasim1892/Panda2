/*
 * Copyright (c) 2024 Qasim Abbasi
 */

package com.au.formpanda.feature.home.presentation.model

import androidx.room.Entity
import androidx.room.PrimaryKey
import com.au.formpanda.extensions.isYearLessThan1900
import com.au.formpanda.extensions.parseInputDateToCustomFormat
import com.au.formpanda.extensions.safeUnwrap
import com.au.formpanda.feature.joboverview.presentation.model.JobBattery
import com.au.formpanda.feature.joboverview.presentation.model.JobInverter
import com.au.formpanda.feature.joboverview.presentation.model.JobPanel
import com.au.formpanda.feature.joboverview.presentation.model.JobSystemBrand
import com.au.formpanda.feature.requirements.presentation.model.ReqResponse
import com.au.formpanda.feature.signaturedetails.presentation.model.Signature
import com.au.formpanda.utils.Utils.DISPLAY_DATE_FORMAT

@Entity(tableName = "jobs_list")
data class JobsListResponse(
    @PrimaryKey val jobId: Int,
    val id: Int? = null,
    var userId: Int? = null,
    val companyAbn: String? = null,
    val companyName: String? = null,
    val completeAddressInstallation: String? = null,
    val companyRepresentativeName: String? = null,
    val completeAddressOwner: String? = null,
    val createdOn: String? = null,
    val deemingPeriodName: String? = null,
    val designerName: String? = null,
    val electricianName: String? = null,
    val gridConnectionTypeName: String? = null,
    val email: String? = null,
    val entityname: String? = null,
    val firstName: String? = null,
    val fullName: String? = null,
    val gridConnectionTypeNameInstallation: String? = null,
    val gridConnectionTypeIdInstallation: Int? = null,
    val gridConnectionTypeId: Int? = null,
    val installationDate: String? = null,
    val installerName: String? = null,
    val inverterBrand: String? = null,
    val inverterModel: String? = null,
    val inverterSeries: String? = null,
    val isDeleted: Boolean? = null,
    val jobNumber: String? = null,
    val jobOwnerId: Int? = null,
    val jobOwnerTypeId: Int? = null,
    val jobStageId: Int? = null,
    val jobStageName: String? = null,
    val jobTypeId: Int? = null,
    val jobTypeName: String? = null,
    val jobVisitId: Int? = null,
    val lastName: String? = null,
    val mobile: String? = null,
    val numberOfInverter: Int? = null,
    val numberOfPanel: Int? = null,
    val organizationName: String? = null,
    val panelBrand: String? = null,
    val panelModel: String? = null,
    val phone: String? = null,
    val postCodeInstallation: String? = null,
    val postCodeOwner: String? = null,
    val postalDeliveryNumberOwner: String? = null,
    val postalDeliveryTypeNameOwner: String? = null,
    val priorityId: Int? = null,
    val refNumber: String? = null,
    val resellerID: Int? = null,
    val solarCompanyID: Int? = null,
    val stCvalue: String? = null,
    val stcPricing: String? = null,
    val stateOwner: String? = null,
    val streetNameOwner: String? = null,
    val streetNumberOwner: String? = null,
    val streetTypeIdOwner: Int? = null,
    val systemSize: String? = null,
    val title: String? = null,
    val townOwner: String? = null,
    val visitEndDate: String? = null,
    val visitStartDate: String? = null,
    val visitStatus: String? = null,
    val visitStatusId: Int? = null,
    val designerAsoAccreditionNo: String? = null,
    val designerAccreditationType: String? = null,
    val electricianAsoAccreditionNo: String? = null,
    val electricianAccreditationType: String? = null,
    val installerAsoAccreditionNo: String? = null,
    val installerAccreditationType: String? = null,
    val resellerCompanyName: String? = null,
    val resellerEntityName: String? = null,
    val resellerFirstName: String? = null,
    val resellerLastName: String? = null,
    val resellerName: String? = null,
    val resellerABN: String? = null,
    val solarRetailerCompanyName: String? = null,
    val solarRetailerEntityName: String? = null,
    val solarRetailerFirstName: String? = null,
    val solarRetailerLastName: String? = null,
    val solarRetailerName: String? = null,
    val solarRetailerABN: String? = null,
    val systemModel: String? = null,
    val systemBrand: String? = null,
    val jobSubmissionStageId: Int = 0,
    val numberOfSystem: Int = 0,
    val installerID: Int = 0,
    val jobDesignerID: Int = 0,
    val jobElectricianID: Int = 0,
    val nmi: String?=null,
    val jobPanel: List<JobPanel>? = emptyList(),
    val jobBattery: List<JobBattery>? = emptyList(),
    val jobInverter: List<JobInverter>? = emptyList(),
    val jobSystemBrand: List<JobSystemBrand>? = emptyList(),
    val requirementItems: List<ReqResponse>? =  emptyList(),
    val signaturesList: List<Signature>? =  emptyList(),
    var isSync: Boolean = true //true by default, will false when data is in queue and job is finalised
) {

    val abnNumber: String
        get() {
            return if (companyAbn?.isNotEmpty() == true) {
                "ABN: $companyAbn"
            } else {
                ""
            }
        }

    val jobVisitStatus: String
        get() {
            return if (!isSync) {
                "Data in Queue"
            } else {
                visitStatus.safeUnwrap()
            }
        }

    val dateTime: String
        get() {
            val visitDate =
                visitStartDate!!.parseInputDateToCustomFormat(outputPattern = DISPLAY_DATE_FORMAT)
            return if (visitDate.isEmpty() || visitDate.isYearLessThan1900(DISPLAY_DATE_FORMAT)) {
                ""
            } else {
                visitDate
            }
        }

    val installationFormatedDate: String
        get() {
            val installationDate =
                installationDate?.parseInputDateToCustomFormat(outputPattern = DISPLAY_DATE_FORMAT)
            return if (installationDate.isNullOrEmpty() || installationDate.isYearLessThan1900(
                    DISPLAY_DATE_FORMAT
                )
            ) {
                ""
            } else {
                installationDate
            }
        }
    val location: String
        get() = completeAddressInstallation.safeUnwrap()

}

