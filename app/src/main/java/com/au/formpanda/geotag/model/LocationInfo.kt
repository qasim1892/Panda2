package com.au.formpanda.geotag.model

import android.location.Location

data class LocationInfo(
    var place: String = "",
    var latLng: String = "",
    var location: Location?=null,

)
