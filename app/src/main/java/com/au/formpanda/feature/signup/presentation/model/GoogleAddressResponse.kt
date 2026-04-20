package com.au.formpanda.feature.signup.presentation.model

data class GoogleAddressResponse(
    val results: List<Result>,
    val status: String
) {
    data class Result(
        val geometry: Geometry,
    ) {
        data class Geometry(
            val location: Location,
        ) {
            data class Location(
                val lat: Double?=0.0,
                val lng: Double?=0.0
            )

        }
    }
}