package com.au.formpanda.geotag.model

data class ImageDetails(
    var jobId: String? = null,
    var elementsList: MutableList<String> = mutableListOf(),
    var locationInfo: LocationInfo = LocationInfo(),
    var metadata: ImageMetaData = ImageMetaData(),
    var style: TextOverlayStyle = TextOverlayStyle(),
)
