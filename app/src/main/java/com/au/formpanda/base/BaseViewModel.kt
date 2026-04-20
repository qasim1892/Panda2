package com.au.formpanda.base

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.au.formpanda.common.CoroutineContextProvider
import com.au.formpanda.data.UserPreferences
import com.au.formpanda.data.roomdb.LoginUserDetailsDao
import com.au.formpanda.extensions.safeUnwrap
import com.au.formpanda.utils.enums.ProfileStatus
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch
import kotlinx.coroutines.runBlocking
import kotlinx.coroutines.withContext
import javax.inject.Inject

abstract class BaseViewModel : ViewModel() {

    @Inject
    lateinit var coroutineContextProvider: CoroutineContextProvider

    @Inject
    lateinit var preferences: UserPreferences

    val email: Flow<String?> by lazy {
        preferences.getUserEmail()
    }

    @Inject
    lateinit var loginUserDetailsDao: LoginUserDetailsDao

    /**
     * Job interface and all its derived interfaces are not stable for inheritance in 3rd party libraries,
     * as new methods might be added to this interface in the future, but is stable for use.
     */

    val apiCallJobs = mutableListOf<Job>()
    override fun onCleared() {
        super.onCleared()
        apiCallJobs.forEach { it.cancel() }
    }

    fun cancelAllJobs() {
        apiCallJobs.forEach { it.cancel() }
    }

    fun setFrontDrivingLicenseImage(image: String?) {
        viewModelScope.launch {
            preferences.setFrontDrivingLicenseImage(image = image)
        }
    }

    fun setBackDrivingLicenseImage(image: String?) {
        viewModelScope.launch {
            preferences.setBackLicenseImage(image = image)
        }
    }

    fun setFrontAsoImage(image: String?) {
        viewModelScope.launch {
            preferences.setFrontAsoLicenseImage(image = image)
        }
    }

    fun setBackAsoImage(image: String?) {
        viewModelScope.launch {
            preferences.setBackAsoLicenseImage(image = image)
        }
    }

    fun setFrontElectricalImage(image: String?) {
        viewModelScope.launch {
            preferences.setFrontElectricalLicenseImage(image = image)
        }
    }

    fun setDrivingLicenseIssueDate(date: String?) {
        viewModelScope.launch {
            preferences.setDrivingLicenseIssueDate(date = date)
        }
    }

    fun setDrivingLicenseExpiryDate(date: String?) {
        viewModelScope.launch {
            preferences.setDrivingLicenseExpiryDate(date = date)
        }
    }

    fun setAsoLicenseIssueDate(date: String?) {
        viewModelScope.launch {
            preferences.setAsoLicenseIssueDate(date = date)
        }
    }

    fun setAsoLicenseExpiryDate(date: String?) {
        viewModelScope.launch {
            preferences.setAsoLicenseExpiryDate(date = date)
        }
    }

    fun setElectricalLicenseIssueDate(date: String?) {
        viewModelScope.launch {
            preferences.setElectricalLicenseIssueDate(date = date)
        }
    }

    fun setElectricalLicenseExpiryDate(date: String?) {
        viewModelScope.launch {
            preferences.setElectricalLicenseExpiryDate(date = date)
        }
    }

    fun setSelfieImage(selfieImage: String?) {
        viewModelScope.launch {
            preferences.setSelfieImage(image = selfieImage)
        }
    }

    fun getUserName(): String {
        return runBlocking(Dispatchers.IO) {
            preferences.getUserName().first()
        }
    }

    fun getAccreditationNumber(): String {
        return runBlocking(Dispatchers.IO) {
            preferences.getAccreditationNumber().first()
        }
    }


    fun setStatusId(statusId: Int?) {
        viewModelScope.launch {
            preferences.setStatusId(statusId = statusId)
        }
    }

    suspend fun getUserId(): Int = withContext(coroutineContextProvider.io) {
        loginUserDetailsDao.getLoggedInUserId() ?: 0
    }

    suspend fun getProfileStatusId(): Int = withContext(coroutineContextProvider.io) {
        loginUserDetailsDao.getProfileStatusId() ?: 0
    }

    suspend fun isUserStatusRedirectionAllowed(): Boolean =
        withContext(coroutineContextProvider.io) {
            loginUserDetailsDao.isUserStatusRedirectionAllowed() ?: false
        }

    fun setUserEmail(email: String?) {
        viewModelScope.launch {
            preferences.setUserEmail(email = email)
        }
    }

    fun updateProfileStatusId(statusId: Int) {
        viewModelScope.launch {
            loginUserDetailsDao.updateProfileStatusId(newStatusId = statusId)
        }
    }

    fun updateIsAllowRedirection(isAllowed: Boolean) {
        viewModelScope.launch {
            loginUserDetailsDao.updateUserStatusRedirectionAllowed(userStatusRedirectionAllowed = isAllowed)
        }
    }

    private fun getStatusId(): Int {
        return runBlocking(Dispatchers.IO) {
            preferences.getStatusId().first()
        }
    }

    fun setUserName(userName: String?) {
        viewModelScope.launch {
            preferences.setUserName(name = userName)
        }
    }

    fun getProfileSignature(): String {
        return runBlocking(Dispatchers.IO) {
            preferences.getProfileSignature().first()
        }
    }

    fun isProfileVerified(): Boolean {
        return getStatusId() == ProfileStatus.APPROVED.value
    }

    fun isProfilePending(): Boolean {
        return getStatusId() == ProfileStatus.PENDING.value
    }


    fun getSelfieImage(): String {
        return runBlocking(Dispatchers.IO) {
            preferences.getSelfieImage().first()
        }
    }

    fun setAccessToken(accessToken: String) {
        viewModelScope.launch {
            preferences.setAccessToken(accessToken = accessToken)
        }
    }

    fun clearPreferences() {
        viewModelScope.launch {
            preferences.clearPreferences()
        }
    }

    fun getGoogleApiKey(): String {
        return runBlocking(Dispatchers.IO) {
            preferences.getGoogleApiKey().first() ?: ""
        }
    }
    fun setGoogleApiKey(key: String?) {
        viewModelScope.launch {
            preferences.setGoogleApiKey(key = key)
        }
    }

    fun setBarkoderKey(key: String?) {
        viewModelScope.launch {
            preferences.setBarkoderKey(key = key)
        }
    }

    fun setBarcodeRegex(regex: String?) {
        viewModelScope.launch {
            preferences.setBarcodeRegex(regex = regex)
        }
    }
}