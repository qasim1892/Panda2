package com.au.formpanda.utils.enums

enum class SmsOtpType(val intValue: Int) {
    SIGNUP(intValue = 1), CLIENT_SIGNATURE(intValue =3),
    INSTALLER_SIGNATURE(intValue =4), DESIGNER_SIGNATURE(intValue =5), ELECTRICIAN_SIGNATURE(intValue =6), UPDATE_MOBILE_NO(
        intValue =7), VERIFY_DEVICE(intValue =8), WITNESS_SIGNATURE(intValue =9),
}
