package com.au.formpanda.extensions

val privacyRegex = Regex("privacy.?policy", RegexOption.IGNORE_CASE)
val termsRegex = Regex("terms.?and.?conditions", RegexOption.IGNORE_CASE)
 val alphaNumericRegex =Regex("^[a-zA-Z0-9]+$")

fun String.isValidBarcode(regex: Regex): Boolean {
    return this.matches(regex = regex)
}