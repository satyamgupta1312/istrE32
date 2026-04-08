package com.istre3.app.ui.auth

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.istre3.app.data.repository.AuthRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import javax.inject.Inject

data class LoginState(
    val phone: String = "",
    val password: String = "",
    val isLoading: Boolean = false,
    val error: String? = null,
    val loggedInRole: String? = null,
)

@HiltViewModel
class LoginViewModel @Inject constructor(
    private val authRepo: AuthRepository,
) : ViewModel() {

    private val _state = MutableStateFlow(LoginState())
    val state = _state.asStateFlow()

    fun onPhoneChange(phone: String) {
        _state.value = _state.value.copy(phone = phone, error = null)
    }

    fun onPasswordChange(password: String) {
        _state.value = _state.value.copy(password = password, error = null)
    }

    fun login() {
        val s = _state.value
        if (s.phone.length != 10) {
            _state.value = s.copy(error = "Enter valid 10-digit phone number")
            return
        }
        if (s.password.length < 4) {
            _state.value = s.copy(error = "Password must be at least 4 characters")
            return
        }

        viewModelScope.launch {
            _state.value = s.copy(isLoading = true, error = null)
            try {
                val user = authRepo.login(s.phone, s.password)
                _state.value = _state.value.copy(isLoading = false, loggedInRole = user.role.name)
            } catch (e: Exception) {
                val msg = when {
                    e.message?.contains("401") == true -> "Invalid phone or password"
                    e.message?.contains("connect") == true -> "Cannot connect to server"
                    else -> e.message ?: "Login failed"
                }
                _state.value = _state.value.copy(isLoading = false, error = msg)
            }
        }
    }
}
