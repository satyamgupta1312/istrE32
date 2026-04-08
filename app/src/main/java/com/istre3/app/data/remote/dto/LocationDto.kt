package com.istre3.app.data.remote.dto

import com.squareup.moshi.JsonClass

@JsonClass(generateAdapter = true)
data class LocationBatchRequest(
    val locations: List<LocationPoint>,
)

@JsonClass(generateAdapter = true)
data class LocationPoint(
    val lat: Double,
    val lng: Double,
    val accuracy: Float? = null,
    val speed: Float? = null,
    val heading: Float? = null,
    val timestamp: String? = null,
)
