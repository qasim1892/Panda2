/*
 * Copyright (c) 2023 Qasim Abbasi
 */

package com.au.formpanda.feature.license.presentation

import com.au.formpanda.base.BaseViewModel
import com.au.formpanda.extensions.safeUnwrap
import com.au.formpanda.feature.profile.data.ProfileDelegate
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import javax.inject.Inject

@HiltViewModel
class LicenseViewModel @Inject constructor(
    private val profileDelegate: ProfileDelegate
) : BaseViewModel(), ProfileDelegate by profileDelegate {

    fun getFrontDrivingLicenseImage(): String {
        return runBlocking(Dispatchers.IO) {
            preferences.getFrontDrivingLicenseImage().first().safeUnwrap()
        }
    }

    fun getBackDrivingLicenseImage(): String {
        return runBlocking(Dispatchers.IO) {
            preferences.getBackLicenseImage().first().safeUnwrap()
        }

    }

    fun getFrontAsoLicenseImage(): String {
        return runBlocking(Dispatchers.IO) {
            preferences.getFrontAsoLicenseImage().first().safeUnwrap()
        }
    }

    fun getDrivingLicenseIssueDate(): String {
        return runBlocking(Dispatchers.IO) {
            preferences.getDrivingLicenseIssueDate().first().safeUnwrap()
        }
    }

    fun getDrivingLicenseExpiryDate(): String {
        return runBlocking(Dispatchers.IO) {
            preferences.getDrivingLicenseExpiryDate().first().safeUnwrap()
        }
    }

    fun getAsoLicenseIssueDate(): String {
        return runBlocking(Dispatchers.IO) {
            preferences.getAsoLicenseIssueDate().first().safeUnwrap()
        }
    }

    fun getAsoLicenseExpiryDate(): String {
        return runBlocking(Dispatchers.IO) {
            preferences.getAsoLicenseExpiryDate().first().safeUnwrap()
        }

    }

    fun getElectricalLicenseIssueDate(): String {
        return runBlocking(Dispatchers.IO) {
            preferences.getElectricalLicenseIssueDate().first()
        }
    }

    fun getElectricalLicenseExpiryDate(): String {
        return runBlocking(Dispatchers.IO) {
            preferences.getElectricalLicenseExpiryDate().first().safeUnwrap()
        }
    }

    fun getBackAsoLicenseImage(): String {
        return runBlocking(Dispatchers.IO) {
            preferences.getBackAsoLicenseImage().first().safeUnwrap()
        }
    }

    fun getFrontElectricalLicenseImage(): String {
        return runBlocking(Dispatchers.IO) {
            preferences.getFrontElectricalLicenseImage().first().safeUnwrap()
        }
    }

}