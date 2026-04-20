package com.au.formpanda.feature.signup.presentation.model

data class AddressDetails(
    var attributedFullText: String? = null,
    var attributedPrimaryText: String? = null,
    var streetNumber: String? = "",
    var streetName: String? = "", var streetType: String? = "",
    var town: String? = "",
    var state: String? = "",
    var postalCode: String? = "",
    var unitNumber: String? = "",
    var unitType: String? = "",
    var country: String? = "",
) {
    val address: String
        get() = "$attributedPrimaryText $attributedFullText"
}
