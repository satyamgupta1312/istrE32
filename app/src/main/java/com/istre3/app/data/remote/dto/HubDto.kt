package com.istre3.app.data.remote.dto

import com.squareup.moshi.JsonClass

@JsonClass(generateAdapter = true)
data class HubDashboardResponse(
    val zoneA: Int = 0,
    val ironing: Int = 0,
    val zoneB: Int = 0,
    val dispatched: Int = 0,
    val totalStaff: Int = 0,
    val totalBags: Int = 0,
    val availableBags: Int = 0,
)

@JsonClass(generateAdapter = true)
data class HubOrdersResponse(
    val data: List<HubOrderResponse> = emptyList(),
    val meta: HubOrdersMeta? = null,
)

@JsonClass(generateAdapter = true)
data class HubOrdersMeta(
    val total: Int = 0,
    val page: Int = 1,
    val limit: Int = 20,
    val totalPages: Int = 0,
)

@JsonClass(generateAdapter = true)
data class HubOrderResponse(
    val id: Int,
    val orderNumber: String = "",
    val status: String = "",
    val itemCount: Int = 0,
    val consumerId: Int? = null,
    val hubId: Int? = null,
    val consumer: ConsumerResponse? = null,
    val items: List<OrderItemResponse>? = null,
    val createdAt: String = "",
)

@JsonClass(generateAdapter = true)
data class OrderItemResponse(
    val id: Int,
    val orderId: Int = 0,
    val itemType: String = "",
    val description: String? = null,
    val status: String = "PENDING",
    val damageNote: String? = null,
)

@JsonClass(generateAdapter = true)
data class UpdateItemStatusRequest(
    val status: String,
    val damageNote: String? = null,
    val damagePhotoUrl: String? = null,
)

@JsonClass(generateAdapter = true)
data class CheckInRequest(
    val photoUrl: String,
    val lat: Double,
    val lng: Double,
)

@JsonClass(generateAdapter = true)
data class ZoneBagResponse(
    val id: Int,
    val qrCode: String = "",
    val currentOrderId: Int? = null,
    val status: String = "",
    val currentOrder: ZoneOrderResponse? = null,
)

@JsonClass(generateAdapter = true)
data class ZoneOrderResponse(
    val id: Int,
    val orderNumber: String = "",
    val consumer: ConsumerResponse? = null,
)

@JsonClass(generateAdapter = true)
data class StaffResponse(
    val id: Int,
    val userId: Int? = null,
    val hubId: Int? = null,
    val user: StaffUserResponse? = null,
)

@JsonClass(generateAdapter = true)
data class StaffUserResponse(
    val id: Int,
    val name: String = "",
    val phone: String = "",
    val isActive: Boolean = true,
)
