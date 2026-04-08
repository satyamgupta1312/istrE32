package com.istre3.app.ui.hub

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.istre3.app.data.repository.HubRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import javax.inject.Inject

data class CheckInState(
    val photoPath: String? = null,
    val lat: Double? = null,
    val lng: Double? = null,
    val isSubmitting: Boolean = false,
    val success: Boolean = false,
    val error: String? = null,
)

@HiltViewModel
class CheckInViewModel @Inject constructor(
    private val repo: HubRepository,
) : ViewModel() {

    private val _state = MutableStateFlow(CheckInState())
    val state = _state.asStateFlow()

    fun setPhoto(path: String) {
        _state.value = _state.value.copy(photoPath = path)
    }

    fun setLocation(lat: Double, lng: Double) {
        _state.value = _state.value.copy(lat = lat, lng = lng)
    }

    fun submit() {
        val s = _state.value
        if (s.photoPath == null) {
            _state.value = s.copy(error = "Please take a selfie first")
            return
        }
        if (s.lat == null || s.lng == null) {
            _state.value = s.copy(error = "Location not available")
            return
        }

        viewModelScope.launch {
            _state.value = s.copy(isSubmitting = true, error = null)
            try {
                repo.checkIn(photoUrl = s.photoPath!!, lat = s.lat!!, lng = s.lng!!)
                _state.value = _state.value.copy(isSubmitting = false, success = true)
            } catch (e: Exception) {
                val msg = e.message ?: "Check-in failed"
                _state.value = _state.value.copy(isSubmitting = false, error = msg)
            }
        }
    }
}
