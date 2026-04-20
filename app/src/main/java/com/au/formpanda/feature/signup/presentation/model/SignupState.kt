/*
 * Copyright (c) Qasim Abbasi 2025.
 */

package com.au.formpanda.feature.signup.presentation.model

import com.au.formpanda.utils.DataUtil.getStateList
import com.au.formpanda.utils.enums.EmailOtpType
import com.au.formpanda.utils.enums.SmsOtpType
import kotlinx.coroutines.Job

data class SignupState(
    var isSearchEnable: Boolean = true,
    var isValidPassword: Boolean = false,
    var enteredPassword: String = "",
    var isSignup: Boolean = false,
    var isAuthorizedPartnerLogin: Boolean = false,
    var isSocialSignup: Boolean = false,
    var isPasswordVisible: Boolean = false,
    var agree: Boolean = false,
    var recipientNumber: String = "",
    var recipientEmail: String = "",
    var electricianExistingNumber: String = "",
    var electricianExistingEmail: String = "",
    var mTag: String = "",
    var otpSmsOtpType: SmsOtpType? = null,
    var otpEmailType: EmailOtpType? = null,
    var unitNumber: String? = null,
    var selectedCountryCode: String? = null,
    var streetTypeId: Int = 0,
    var unitTypeId: Int = 0,
    var unitType: String? = "",
    var streetType: String? = "",
    var debounceJob: Job? = null,
    var availableItems: MutableList<StateId> = getStateList().toMutableList(),
    var usedItems: MutableList<StateId> = mutableListOf(),
    var selectedStateItems: MutableList<ElectricianStatesLicense> = mutableListOf(),
)