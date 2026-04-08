package com.istre3.app.ui.common

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.istre3.app.data.repository.AuthRepository
import com.istre3.app.domain.model.UserRole
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import javax.inject.Inject

data class DailyCheckInState(
    val photoPath: String? = null,
    val lat: Double? = null,
    val lng: Double? = null,
    val isSubmitting: Boolean = false,
    val success: Boolean = false,
    val userRole: UserRole? = null,
    val error: String? = null,
)

@HiltViewModel
class DailyCheckInViewModel @Inject constructor(
    private val authRepo: AuthRepository,
) : ViewModel() {

    private val _state = MutableStateFlow(DailyCheckInState())
    val state = _state.asStateFlow()

    fun setPhoto(path: String) {
        _state.value = _state.value.copy(photoPath = path, error = null)
    }

    fun setLocation(lat: Double, lng: Double) {
        _state.value = _state.value.copy(lat = lat, lng = lng)
    }

    fun submit() {
        val s = _state.value
        if (s.photoPath == null) {
            _state.value = s.copy(error = "Take a selfie to check in, soldier")
            return
        }

        viewModelScope.launch {
            _state.value = s.copy(isSubmitting = true, error = null)
            try {
                authRepo.dailyCheckIn(
                    photoUrl = s.photoPath!!,
                    lat = s.lat,
                    lng = s.lng,
                )
                val role = authRepo.currentUser.value?.role
                _state.value = _state.value.copy(isSubmitting = false, success = true, userRole = role)
            } catch (e: Exception) {
                val msg = e.message ?: "Check-in failed"
                _state.value = _state.value.copy(isSubmitting = false, error = msg)
            }
        }
    }
}
