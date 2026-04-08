package com.istre3.app.data.remote.dto

import com.squareup.moshi.JsonClass

@JsonClass(generateAdapter = true)
data class AppLoginRequest(
    val phone: String,
    val password: String,
)

@JsonClass(generateAdapter = true)
data class RefreshRequest(
    val refreshToken: String,
)

@JsonClass(generateAdapter = true)
data class LogoutRequest(
    val refreshToken: String,
)

@JsonClass(generateAdapter = true)
data class FcmTokenRequest(
    val fcmToken: String,
)

@JsonClass(generateAdapter = true)
data class AuthResponse(
    val accessToken: String,
    val refreshToken: String,
    val user: UserResponse? = null,
)

@JsonClass(generateAdapter = true)
data class UserResponse(
    val id: Int,
    val phone: String,
    val name: String,
    val email: String? = null,
    val role: String,
    val hubId: Int? = null,
    val isActive: Boolean = true,
    val riderProfile: RiderProfileResponse? = null,
    val hubStaffProfile: HubStaffProfileResponse? = null,
)

@JsonClass(generateAdapter = true)
data class RiderProfileResponse(
    val id: Int,
    val hubId: Int? = null,
    val vehicleType: String? = null,
    val vehicleNumber: String? = null,
    val bankAccountNo: String? = null,
    val bankIfsc: String? = null,
    val upiId: String? = null,
    val isOnline: Boolean = false,
)

@JsonClass(generateAdapter = true)
data class HubStaffProfileResponse(
    val id: Int,
    val hubId: Int? = null,
    val hub: HubResponse? = null,
)

@JsonClass(generateAdapter = true)
data class HubResponse(
    val id: Int,
    val name: String,
    val code: String = "",
    val city: String = "",
    val lat: Double? = null,
    val lng: Double? = null,
)

@JsonClass(generateAdapter = true)
data class MessageResponse(
    val message: String,
)

@JsonClass(generateAdapter = true)
data class AttendanceTodayResponse(
    val checkedIn: Boolean = false,
)

@JsonClass(generateAdapter = true)
data class DailyCheckInRequest(
    val photoUrl: String,
    val lat: Double? = null,
    val lng: Double? = null,
)
