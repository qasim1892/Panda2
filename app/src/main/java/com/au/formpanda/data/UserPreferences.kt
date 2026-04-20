package com.au.formpanda.data

import com.au.formpanda.feature.login.presentation.model.UserLogin
import kotlinx.coroutines.flow.Flow

interface UserPreferences {
    suspend fun setLoginUser(userLogin: UserLogin)
    suspend fun setAccessToken(accessToken: String?)
    suspend fun getAccessToken(): Flow<String>
    fun getAccessTokenSync(): String
    fun getUserEmail(): Flow<String?>
    suspend fun getUserId(): Flow<Int?>
    fun getUserIdSync(): Int
    suspend fun getGoogleApiKey(): Flow<String?>
    suspend fun setGoogleApiKey(key: String?)
    suspend fun getBarkoderKey(): Flow<String?>
    suspend fun setBarkoderKey(key: String?)
    suspend fun getBarcodeRegex(): Flow<String?>
    suspend fun setBarcodeRegex(regex: String?)
    suspend fun setUserEmail(email: String?)
    suspend fun setAccreditationNumber(accNum: String?)
    suspend fun getAccreditationNumber(): Flow<String>
    suspend fun setUserName(name: String?)
    suspend fun getUserName(): Flow<String>
    suspend fun setStatusId(statusId: Int?)
    suspend fun getStatusId(): Flow<Int>
    suspend fun setProfileSignature(signature: String?)
    suspend fun getProfileSignature(): Flow<String>
    suspend fun setFrontDrivingLicenseImage(image: String?)
    suspend fun getFrontDrivingLicenseImage(): Flow<String>
    suspend fun setDrivingLicenseIssueDate(date: String?)
    suspend fun getDrivingLicenseIssueDate(): Flow<String>
    suspend fun setDrivingLicenseExpiryDate(date: String?)
    suspend fun getDrivingLicenseExpiryDate(): Flow<String>
    suspend fun setAsoLicenseExpiryDate(date: String?)
    suspend fun getAsoLicenseExpiryDate(): Flow<String>
    suspend fun setElectricalLicenseExpiryDate(date: String?)
    suspend fun getElectricalLicenseExpiryDate(): Flow<String>
    suspend fun setAsoLicenseIssueDate(date: String?)
    suspend fun getAsoLicenseIssueDate(): Flow<String>
    suspend fun setElectricalLicenseIssueDate(date: String?)
    suspend fun getElectricalLicenseIssueDate(): Flow<String>
    suspend fun setBackLicenseImage(image: String?)
    suspend fun getBackLicenseImage(): Flow<String>
    suspend fun clearPreferences()
    suspend fun setSelfieImage(image: String?)
    suspend fun getSelfieImage(): Flow<String>
    suspend fun setFrontAsoLicenseImage(image: String?)
    suspend fun getFrontAsoLicenseImage(): Flow<String>
    suspend fun setFrontElectricalLicenseImage(image: String?)
    suspend fun getFrontElectricalLicenseImage(): Flow<String>
    suspend fun setBackAsoLicenseImage(image: String?)
    suspend fun getBackAsoLicenseImage(): Flow<String>
    suspend fun setAppUpdateShownDate(date: Long?)
    suspend fun getAppUpdateShownDate(): Flow<Long>
    suspend fun setStoredAppVersion(version: String?)
    suspend fun getStoredAppVersion(): Flow<String>
    suspend fun setFcmToken(token: String?)
    suspend fun getFcmToken(): Flow<String>
}