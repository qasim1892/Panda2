package com.au.formpanda.data

import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.emptyPreferences
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.longPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import com.au.formpanda.extensions.safeUnwrap
import com.au.formpanda.extensions.tryAndCatch
import com.au.formpanda.feature.login.presentation.model.UserLogin
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.launch
import kotlinx.coroutines.runBlocking
import javax.inject.Inject


class UserPreferencesImplDataStore @Inject constructor(
    private val dataStorePreferences: DataStore<Preferences>
) : UserPreferences {

    /**
     * DON'T CHANGE THESE KEYS
     */
    private object PreferencesKeys {
        val userId = intPreferencesKey(name = "user_id")
        val accessToken = stringPreferencesKey(name = "access_token")
        val email = stringPreferencesKey(name = "user_email")
        val userName = stringPreferencesKey(name = "user_name")
        val selfieImage = stringPreferencesKey(name = "selfie_image")
        val statusId = intPreferencesKey(name = "status_id")
        val profileSignature = stringPreferencesKey(name = "profile_signature")
        val frontDrivingLicense = stringPreferencesKey(name = "front_driving_license")
        val backDrivingLicense = stringPreferencesKey(name = "back_driving_license")
        val frontAsoLicense = stringPreferencesKey(name = "front_aso_license")
        val backAsoLicense = stringPreferencesKey(name = "back_aso_license")
        val frontElectricalLicense = stringPreferencesKey(name = "front_electrical_license")
        val electricalLicenseIssueDate =
            stringPreferencesKey(name = "electrical_license_issue_date")
        val electricalLicenseExpiryDate =
            stringPreferencesKey(name = "electrical_license_expiry_date")
        val drivingLicenseIssueDate = stringPreferencesKey(name = "driving_license_issue_date")
        val drivingLicenseExpiryDate = stringPreferencesKey(name = "driving_license_expiry_date")
        val asoLicenseIssueDate = stringPreferencesKey(name = "aso_license_issue_date")
        val asoLicenseExpiryDate = stringPreferencesKey(name = "aso_license_expiry_date")
        val electricianAccNum = stringPreferencesKey(name = "Electrician_acc_num")
        val barkoderKey = stringPreferencesKey(name = "barkoder_key")
        val googleApiKey = stringPreferencesKey(name = "google_api_key")
        val updateShownDateKey = longPreferencesKey(name = "update_shown_date")
        val appVersionKey = stringPreferencesKey(name = "app_version")
        val fcmTokenKey = stringPreferencesKey(name = "fcm_token")
        val barcodeRegexKey = stringPreferencesKey(name = "barcode_regex")

    }

    override suspend fun setLoginUser(userLogin: UserLogin) {
        tryAndCatch {
            dataStorePreferences.edit { preferences ->
                preferences[PreferencesKeys.userId] = userLogin.userId.safeUnwrap()
                preferences[PreferencesKeys.userName] = userLogin.username.safeUnwrap()
                preferences[PreferencesKeys.electricianAccNum] =
                    userLogin.accreditations.safeUnwrap()
            }
        }
    }

    override suspend fun setAccessToken(accessToken: String?) {
        tryAndCatch {
            dataStorePreferences.edit { preferences ->
                preferences[PreferencesKeys.accessToken] = accessToken.safeUnwrap()
            }
        }
    }

    override suspend fun getAccessToken(): Flow<String> {
        return dataStorePreferences.data.catch { exception ->
            if (exception is java.io.IOException) {
                emit(emptyPreferences())
            } else {
                throw exception
            }
        }.map { preferences ->
            preferences[PreferencesKeys.accessToken] ?: ""
        }
    }

    @Volatile
    private var cachedAccessToken: String? = null

    @Volatile
    private var cachedUserId: Int? = null

    init {
        CoroutineScope(Dispatchers.IO + SupervisorJob()).launch {
            getAccessToken().collect { accessToken ->
                cachedAccessToken = accessToken
            }
            getUserId().collect { userId ->
                cachedUserId = userId
            }
        }

    }

    override fun getAccessTokenSync(): String {
        return cachedAccessToken ?: runBlocking {
            getAccessToken().first().also { cachedAccessToken = it }
        }
    }

    override fun getUserIdSync(): Int {
        return cachedUserId ?: runBlocking {
            getUserId().first().also { cachedUserId = it }.safeUnwrap()
        }
    }


    override fun getUserEmail(): Flow<String?> {
        return dataStorePreferences.data.catch { exception ->
            if (exception is java.io.IOException) {
                emit(emptyPreferences())
            } else {
                throw exception
            }
        }.map { preferences ->
            preferences[PreferencesKeys.email]
        }
    }

    override suspend fun getUserId(): Flow<Int?> {
        return dataStorePreferences.data.catch { exception ->
            if (exception is java.io.IOException) {
                emit(emptyPreferences())
            } else {
                throw exception
            }
        }.map { preferences ->
            preferences[PreferencesKeys.userId]
        }
    }

    override suspend fun getGoogleApiKey(): Flow<String?> {
        return dataStorePreferences.data.catch { exception ->
            if (exception is java.io.IOException) {
                emit(emptyPreferences())
            } else {
                throw exception
            }
        }.map { preferences ->
            preferences[PreferencesKeys.googleApiKey]
        }
    }

    override suspend fun setGoogleApiKey(key: String?) {
        tryAndCatch {
            dataStorePreferences.edit { preferences ->
                preferences[PreferencesKeys.googleApiKey] = key.safeUnwrap()
            }
        }
    }

    override suspend fun getBarkoderKey(): Flow<String?> {
        return dataStorePreferences.data.catch { exception ->
            if (exception is java.io.IOException) {
                emit(emptyPreferences())
            } else {
                throw exception
            }
        }.map { preferences ->
            preferences[PreferencesKeys.barkoderKey]
        }
    }

    override suspend fun setBarkoderKey(key: String?) {
        tryAndCatch {
            dataStorePreferences.edit { preferences ->
                preferences[PreferencesKeys.barkoderKey] = key.safeUnwrap()
            }
        }
    }

    override suspend fun getBarcodeRegex(): Flow<String?> {
        return dataStorePreferences.data.catch { exception ->
            if (exception is java.io.IOException) {
                emit(emptyPreferences())
            } else {
                throw exception
            }
        }.map { preferences ->
            preferences[PreferencesKeys.barcodeRegexKey]
        }
    }

    override suspend fun setBarcodeRegex(regex: String?) {
        tryAndCatch {
            dataStorePreferences.edit { preferences ->
                preferences[PreferencesKeys.barcodeRegexKey] = regex.safeUnwrap()
            }
        }
    }

    override suspend fun setUserEmail(email: String?) {
        tryAndCatch {
            dataStorePreferences.edit { preferences ->
                preferences[PreferencesKeys.email] = email.safeUnwrap()
            }
        }
    }

    override suspend fun setAccreditationNumber(accNum: String?) {
        tryAndCatch {
            dataStorePreferences.edit { preferences ->
                preferences[PreferencesKeys.electricianAccNum] = accNum.safeUnwrap()
            }
        }
    }


    override suspend fun getAccreditationNumber(): Flow<String> {
        return dataStorePreferences.data.catch { exception ->
            if (exception is java.io.IOException) {
                emit(emptyPreferences())
            } else {
                throw exception
            }
        }.map { preferences ->
            preferences[PreferencesKeys.electricianAccNum] ?: ""
        }
    }

    override suspend fun setUserName(name: String?) {
        tryAndCatch {
            dataStorePreferences.edit { preferences ->
                preferences[PreferencesKeys.userName] = name.safeUnwrap()
            }
        }
    }

    override suspend fun getUserName(): Flow<String> {
        return dataStorePreferences.data.catch { exception ->
            if (exception is java.io.IOException) {
                emit(emptyPreferences())
            } else {
                throw exception
            }
        }.map { preferences ->
            preferences[PreferencesKeys.userName] ?: ""
        }
    }

    override suspend fun setStatusId(statusId: Int?) {
        tryAndCatch {
            dataStorePreferences.edit { preferences ->
                preferences[PreferencesKeys.statusId] = statusId.safeUnwrap()
            }
        }
    }

    override suspend fun getStatusId(): Flow<Int> {
        return dataStorePreferences.data.catch { exception ->
            if (exception is java.io.IOException) {
                emit(emptyPreferences())
            } else {
                throw exception
            }
        }.map { preferences ->
            preferences[PreferencesKeys.statusId] ?: 0
        }
    }

    override suspend fun setProfileSignature(signature: String?) {
        tryAndCatch {
            dataStorePreferences.edit { preferences ->
                preferences[PreferencesKeys.profileSignature] = signature.safeUnwrap()
            }
        }
    }

    override suspend fun getProfileSignature(): Flow<String> {
        return dataStorePreferences.data.catch { exception ->
            if (exception is java.io.IOException) {
                emit(emptyPreferences())
            } else {
                throw exception
            }
        }.map { preferences ->
            preferences[PreferencesKeys.profileSignature] ?: ""
        }
    }

    override suspend fun setFrontDrivingLicenseImage(image: String?) {
        tryAndCatch {
            dataStorePreferences.edit { preferences ->
                preferences[PreferencesKeys.frontDrivingLicense] = image.safeUnwrap()
            }
        }
    }

    override suspend fun getFrontDrivingLicenseImage(): Flow<String> {
        return dataStorePreferences.data.catch { exception ->
            if (exception is java.io.IOException) {
                emit(emptyPreferences())
            } else {
                throw exception
            }
        }.map { preferences ->
            preferences[PreferencesKeys.frontDrivingLicense] ?: ""
        }
    }

    override suspend fun setDrivingLicenseIssueDate(date: String?) {
        tryAndCatch {
            dataStorePreferences.edit { preferences ->
                preferences[PreferencesKeys.drivingLicenseIssueDate] = date.safeUnwrap()
            }
        }
    }

    override suspend fun getDrivingLicenseIssueDate(): Flow<String> {
        return dataStorePreferences.data.catch { exception ->
            if (exception is java.io.IOException) {
                emit(emptyPreferences())
            } else {
                throw exception
            }
        }.map { preferences ->
            preferences[PreferencesKeys.drivingLicenseIssueDate] ?: ""
        }
    }

    override suspend fun setDrivingLicenseExpiryDate(date: String?) {
        tryAndCatch {
            dataStorePreferences.edit { preferences ->
                preferences[PreferencesKeys.drivingLicenseExpiryDate] = date.safeUnwrap()
            }
        }
    }

    override suspend fun getDrivingLicenseExpiryDate(): Flow<String> {
        return dataStorePreferences.data.catch { exception ->
            if (exception is java.io.IOException) {
                emit(emptyPreferences())
            } else {
                throw exception
            }
        }.map { preferences ->
            preferences[PreferencesKeys.drivingLicenseExpiryDate] ?: ""
        }
    }

    override suspend fun setAsoLicenseExpiryDate(date: String?) {
        tryAndCatch {
            dataStorePreferences.edit { preferences ->
                preferences[PreferencesKeys.asoLicenseExpiryDate] = date.safeUnwrap()
            }
        }
    }

    override suspend fun getAsoLicenseExpiryDate(): Flow<String> {
        return dataStorePreferences.data.catch { exception ->
            if (exception is java.io.IOException) {
                emit(emptyPreferences())
            } else {
                throw exception
            }
        }.map { preferences ->
            preferences[PreferencesKeys.asoLicenseExpiryDate] ?: ""
        }
    }

    override suspend fun setElectricalLicenseExpiryDate(date: String?) {
        tryAndCatch {
            dataStorePreferences.edit { preferences ->
                preferences[PreferencesKeys.electricalLicenseExpiryDate] = date.safeUnwrap()
            }
        }
    }

    override suspend fun getElectricalLicenseExpiryDate(): Flow<String> {
        return dataStorePreferences.data.catch { exception ->
            if (exception is java.io.IOException) {
                emit(emptyPreferences())
            } else {
                throw exception
            }
        }.map { preferences ->
            preferences[PreferencesKeys.electricalLicenseExpiryDate] ?: ""
        }
    }

    override suspend fun setAsoLicenseIssueDate(date: String?) {
        tryAndCatch {
            dataStorePreferences.edit { preferences ->
                preferences[PreferencesKeys.asoLicenseIssueDate] = date.safeUnwrap()
            }
        }
    }

    override suspend fun getAsoLicenseIssueDate(): Flow<String> {
        return dataStorePreferences.data.catch { exception ->
            if (exception is java.io.IOException) {
                emit(emptyPreferences())
            } else {
                throw exception
            }
        }.map { preferences ->
            preferences[PreferencesKeys.asoLicenseIssueDate] ?: ""
        }
    }

    override suspend fun setElectricalLicenseIssueDate(date: String?) {
        tryAndCatch {
            dataStorePreferences.edit { preferences ->
                preferences[PreferencesKeys.electricalLicenseIssueDate] = date.safeUnwrap()
            }
        }
    }

    override suspend fun getElectricalLicenseIssueDate(): Flow<String> {
        return dataStorePreferences.data.catch { exception ->
            if (exception is java.io.IOException) {
                emit(emptyPreferences())
            } else {
                throw exception
            }
        }.map { preferences ->
            preferences[PreferencesKeys.electricalLicenseIssueDate] ?: ""
        }
    }

    override suspend fun setBackLicenseImage(image: String?) {
        tryAndCatch {
            dataStorePreferences.edit { preferences ->
                preferences[PreferencesKeys.backDrivingLicense] = image.safeUnwrap()
            }
        }
    }

    override suspend fun getBackLicenseImage(): Flow<String> {
        return dataStorePreferences.data.catch { exception ->
            if (exception is java.io.IOException) {
                emit(emptyPreferences())
            } else {
                throw exception
            }
        }.map { preferences ->
            preferences[PreferencesKeys.backDrivingLicense] ?: ""
        }
    }

    override suspend fun clearPreferences() {
        tryAndCatch {
            dataStorePreferences.edit { preferences ->
                preferences.clear()
            }
        }
    }

    override suspend fun setSelfieImage(image: String?) {
        tryAndCatch {
            dataStorePreferences.edit { preferences ->
                preferences[PreferencesKeys.selfieImage] = image.safeUnwrap()
            }
        }
    }

    override suspend fun getSelfieImage(): Flow<String> {
        return dataStorePreferences.data.catch { exception ->
            if (exception is java.io.IOException) {
                emit(emptyPreferences())
            } else {
                throw exception
            }
        }.map { preferences ->
            preferences[PreferencesKeys.selfieImage] ?: ""
        }
    }

    override suspend fun setFrontAsoLicenseImage(image: String?) {
        tryAndCatch {
            dataStorePreferences.edit { preferences ->
                preferences[PreferencesKeys.frontAsoLicense] = image.safeUnwrap()
            }
        }
    }

    override suspend fun getFrontAsoLicenseImage(): Flow<String> {
        return dataStorePreferences.data.catch { exception ->
            if (exception is java.io.IOException) {
                emit(emptyPreferences())
            } else {
                throw exception
            }
        }.map { preferences ->
            preferences[PreferencesKeys.frontAsoLicense] ?: ""
        }
    }

    override suspend fun setFrontElectricalLicenseImage(image: String?) {
        tryAndCatch {
            dataStorePreferences.edit { preferences ->
                preferences[PreferencesKeys.frontElectricalLicense] = image.safeUnwrap()
            }
        }
    }

    override suspend fun getFrontElectricalLicenseImage(): Flow<String> {
        return dataStorePreferences.data.catch { exception ->
            if (exception is java.io.IOException) {
                emit(emptyPreferences())
            } else {
                throw exception
            }
        }.map { preferences ->
            preferences[PreferencesKeys.frontElectricalLicense] ?: ""
        }
    }

    override suspend fun setBackAsoLicenseImage(image: String?) {
        tryAndCatch {
            dataStorePreferences.edit { preferences ->
                preferences[PreferencesKeys.backAsoLicense] = image.safeUnwrap()
            }
        }
    }

    override suspend fun getBackAsoLicenseImage(): Flow<String> {
        return dataStorePreferences.data.catch { exception ->
            if (exception is java.io.IOException) {
                emit(emptyPreferences())
            } else {
                throw exception
            }
        }.map { preferences ->
            preferences[PreferencesKeys.backAsoLicense] ?: ""
        }
    }

    override suspend fun setAppUpdateShownDate(date: Long?) {
        tryAndCatch {
            dataStorePreferences.edit { preferences ->
                preferences[PreferencesKeys.updateShownDateKey] = date.safeUnwrap()
            }
        }
    }

    override suspend fun getAppUpdateShownDate(): Flow<Long> {
        return dataStorePreferences.data.catch { exception ->
            if (exception is java.io.IOException) {
                emit(emptyPreferences())
            } else {
                throw exception
            }
        }.map { preferences ->
            preferences[PreferencesKeys.updateShownDateKey] ?: 0L
        }
    }

    override suspend fun setStoredAppVersion(version: String?) {
        tryAndCatch {
            dataStorePreferences.edit { preferences ->
                preferences[PreferencesKeys.appVersionKey] = version.safeUnwrap()
            }
        }
    }

    override suspend fun getStoredAppVersion(): Flow<String> {
        return dataStorePreferences.data.catch { exception ->
            if (exception is java.io.IOException) {
                emit(emptyPreferences())
            } else {
                throw exception
            }
        }.map { preferences ->
            preferences[PreferencesKeys.appVersionKey] ?: ""
        }
    }

    override suspend fun setFcmToken(token: String?) {
        tryAndCatch {
            dataStorePreferences.edit { preferences ->
                preferences[PreferencesKeys.fcmTokenKey] = token.safeUnwrap()
            }
        }
    }

    override suspend fun getFcmToken(): Flow<String> {
        return dataStorePreferences.data.catch { exception ->
            if (exception is java.io.IOException) {
                emit(emptyPreferences())
            } else {
                throw exception
            }
        }.map { preferences ->
            preferences[PreferencesKeys.fcmTokenKey] ?: ""
        }
    }

}