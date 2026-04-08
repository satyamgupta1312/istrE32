package com.istre3.app.data.repository

import com.istre3.app.data.remote.ApiService
import com.istre3.app.data.remote.dto.*
import com.istre3.app.domain.model.*
import com.squareup.moshi.Moshi
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class AuthRepository @Inject constructor(
    private val api: ApiService,
    private val tokenStore: TokenStore,
    private val moshi: Moshi,
) {
    private val _currentUser = MutableStateFlow<User?>(null)
    val currentUser = _currentUser.asStateFlow()

    val isLoggedIn: Boolean get() = tokenStore.isLoggedIn

    init {
        // Restore user from stored JSON
        tokenStore.userJson?.let { json ->
            try {
                val adapter = moshi.adapter(UserResponse::class.java)
                adapter.fromJson(json)?.let { _currentUser.value = it.toDomain() }
            } catch (_: Exception) {}
        }
    }

    suspend fun login(phone: String, password: String): User {
        val response = api.login(AppLoginRequest(phone, password))
        tokenStore.save(response.accessToken, response.refreshToken)
        val userResponse = response.user ?: throw IllegalStateException("Login response missing user")
        val user = userResponse.toDomain()
        _currentUser.value = user
        // Persist user JSON
        val adapter = moshi.adapter(UserResponse::class.java)
        tokenStore.saveUser(adapter.toJson(userResponse))
        return user
    }

    suspend fun logout() {
        tokenStore.refreshToken?.let { rt ->
            try { api.logout(LogoutRequest(rt)) } catch (_: Exception) {}
        }
        tokenStore.clear()
        _currentUser.value = null
    }

    suspend fun fetchMe(): User {
        val response = api.me()
        val user = response.toDomain()
        _currentUser.value = user
        return user
    }

    suspend fun isCheckedInToday(): Boolean {
        return try {
            val response = api.getAttendanceToday()
            response.checkedIn
        } catch (_: Exception) {
            false
        }
    }

    suspend fun dailyCheckIn(photoUrl: String, lat: Double?, lng: Double?) {
        api.dailyCheckIn(DailyCheckInRequest(photoUrl, lat, lng))
    }
}

fun UserResponse.toDomain() = User(
    id = id.toString(),
    phone = phone,
    name = name,
    email = email,
    role = try { UserRole.valueOf(role) } catch (_: Exception) { UserRole.RIDER },
    hubId = (hubId ?: riderProfile?.hubId ?: hubStaffProfile?.hubId)?.toString(),
    isActive = isActive,
    riderProfile = riderProfile?.let {
        RiderProfile(
            id = it.id.toString(),
            vehicleType = it.vehicleType,
            vehicleNumber = it.vehicleNumber,
            bankAccountNo = it.bankAccountNo,
            bankIfsc = it.bankIfsc,
            upiId = it.upiId,
            isOnline = it.isOnline,
        )
    },
    hubStaffProfile = hubStaffProfile?.let {
        HubStaffProfile(
            id = it.id.toString(),
            hub = it.hub?.let { h -> Hub(id = h.id.toString(), name = h.name, code = h.code, city = h.city) },
        )
    },
)
