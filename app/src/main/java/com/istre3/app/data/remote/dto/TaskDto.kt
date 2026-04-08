package com.istre3.app.data.remote.dto

import com.squareup.moshi.JsonClass

@JsonClass(generateAdapter = true)
data class TaskListResponse(
    val tasks: List<TaskResponse>,
)

@JsonClass(generateAdapter = true)
data class TaskResponse(
    val id: Int,
    val orderId: Int,
    val type: String,
    val status: String,
    val order: TaskOrderResponse? = null,
    val createdAt: String = "",
)

@JsonClass(generateAdapter = true)
data class TaskOrderResponse(
    val id: Int,
    val orderNumber: String = "",
    val itemCount: Int = 0,
    val consumer: ConsumerResponse? = null,
)

@JsonClass(generateAdapter = true)
data class ConsumerResponse(
    val id: Int = 0,
    val name: String,
    val phone: String = "",
    val address: String = "",
    val lat: Double? = null,
    val lng: Double? = null,
)

@JsonClass(generateAdapter = true)
data class OnlineRequest(
    val isOnline: Boolean,
)

@JsonClass(generateAdapter = true)
data class UpdateTaskStatusRequest(
    val status: String,
    val failureReason: String? = null,
    val bagQrCode: String? = null,
    val actualItemCount: Int? = null,
    val photoUrl: String? = null,
    val lat: Double? = null,
    val lng: Double? = null,
)

@JsonClass(generateAdapter = true)
data class RejectRequest(
    val reason: String? = null,
)

@JsonClass(generateAdapter = true)
data class BagScanRequest(
    val bagQrCode: String,
)

@JsonClass(generateAdapter = true)
data class BagScanResponse(
    val id: Int,
    val qrCode: String = "",
    val status: String = "",
    val orderId: Int? = null,
)

@JsonClass(generateAdapter = true)
data class BatchPickupRequest(
    val bagQrCodes: List<String>,
)
