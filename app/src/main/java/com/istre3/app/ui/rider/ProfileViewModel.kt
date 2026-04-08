package com.istre3.app.ui.rider

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.istre3.app.data.remote.dto.RiderProfileResponse
import com.istre3.app.data.repository.AuthRepository
import com.istre3.app.data.repository.EarningsRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import javax.inject.Inject

data class ProfileState(
    val name: String = "",
    val phone: String = "",
    val vehicleType: String = "",
    val vehicleNumber: String = "",
    val bankAccountNo: String = "",
    val bankIfsc: String = "",
    val upiId: String = "",
    val isLoading: Boolean = true,
    val isSaving: Boolean = false,
    val error: String? = null,
    val saved: Boolean = false,
)

@HiltViewModel
class ProfileViewModel @Inject constructor(
    private val earningsRepo: EarningsRepository,
    private val authRepo: AuthRepository,
) : ViewModel() {

    private val _state = MutableStateFlow(ProfileState())
    val state = _state.asStateFlow()

    init { load() }

    private fun load() {
        viewModelScope.launch {
            try {
                val user = authRepo.currentUser.value
                val profile = earningsRepo.getRiderProfile()
                _state.value = ProfileState(
                    name = user?.name ?: "",
                    phone = user?.phone ?: "",
                    vehicleType = profile.vehicleType ?: "",
                    vehicleNumber = profile.vehicleNumber ?: "",
                    bankAccountNo = profile.bankAccountNo ?: "",
                    bankIfsc = profile.bankIfsc ?: "",
                    upiId = profile.upiId ?: "",
                    isLoading = false,
                )
            } catch (e: Exception) {
                _state.value = _state.value.copy(isLoading = false, error = e.message)
            }
        }
    }

    fun onFieldChange(field: String, value: String) {
        _state.value = when (field) {
            "vehicleType" -> _state.value.copy(vehicleType = value)
            "vehicleNumber" -> _state.value.copy(vehicleNumber = value)
            "bankAccountNo" -> _state.value.copy(bankAccountNo = value)
            "bankIfsc" -> _state.value.copy(bankIfsc = value)
            "upiId" -> _state.value.copy(upiId = value)
            else -> _state.value
        }
    }

    fun save() {
        viewModelScope.launch {
            val s = _state.value
            _state.value = s.copy(isSaving = true, error = null)
            try {
                earningsRepo.updateProfile(
                    vehicleType = s.vehicleType.ifBlank { null },
                    vehicleNumber = s.vehicleNumber.ifBlank { null },
                    bankAccountNo = s.bankAccountNo.ifBlank { null },
                    bankIfsc = s.bankIfsc.ifBlank { null },
                    upiId = s.upiId.ifBlank { null },
                )
                _state.value = _state.value.copy(isSaving = false, saved = true)
            } catch (e: Exception) {
                _state.value = _state.value.copy(isSaving = false, error = e.message)
            }
        }
    }

    fun logout(onDone: () -> Unit) {
        viewModelScope.launch {
            authRepo.logout()
            onDone()
        }
    }
}
