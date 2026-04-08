package com.istre3.app.ui.hub

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.istre3.app.data.repository.HubRepository
import com.istre3.app.domain.model.HubDashboard
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import javax.inject.Inject

data class HubDashboardState(
    val dashboard: HubDashboard? = null,
    val isLoading: Boolean = true,
    val error: String? = null,
    val checkedIn: Boolean = false,
)

@HiltViewModel
class HubDashboardViewModel @Inject constructor(
    private val repo: HubRepository,
) : ViewModel() {

    private val _state = MutableStateFlow(HubDashboardState())
    val state = _state.asStateFlow()

    init { load() }

    fun markCheckedIn() {
        _state.value = _state.value.copy(checkedIn = true)
    }

    fun load() {
        viewModelScope.launch {
            _state.value = _state.value.copy(isLoading = true, error = null)
            try {
                val dashboard = repo.getDashboard()
                _state.value = _state.value.copy(dashboard = dashboard, isLoading = false)
            } catch (e: Exception) {
                _state.value = _state.value.copy(isLoading = false, error = e.message)
            }
        }
    }
}
