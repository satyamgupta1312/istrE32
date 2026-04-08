package com.istre3.app.domain.model

data class User(
    val id: String,
    val phone: String,
    val name: String,
    val email: String? = null,
    val role: UserRole,
    val hubId: String? = null,
    val isActive: Boolean = true,
    val riderProfile: RiderProfile? = null,
    val hubStaffProfile: HubStaffProfile? = null,
)

data class RiderProfile(
    val id: String,
    val vehicleType: String? = null,
    val vehicleNumber: String? = null,
    val bankAccountNo: String? = null,
    val bankIfsc: String? = null,
    val upiId: String? = null,
    val isOnline: Boolean = false,
)

data class HubStaffProfile(
    val id: String,
    val hub: Hub? = null,
)

data class Hub(
    val id: String,
    val name: String,
    val code: String = "",
    val city: String = "",
    val lat: Double? = null,
    val lng: Double? = null,
)
