package com.istre3.app.ui.hub

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.istre3.app.data.remote.dto.HubOrderResponse
import com.istre3.app.data.repository.HubRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import javax.inject.Inject

data class HubOrdersState(
    val orders: List<HubOrderResponse> = emptyList(),
    val isLoading: Boolean = true,
    val error: String? = null,
)

@HiltViewModel
class HubOrdersViewModel @Inject constructor(
    private val repo: HubRepository,
) : ViewModel() {

    private val _state = MutableStateFlow(HubOrdersState())
    val state = _state.asStateFlow()

    init { load() }

    fun load() {
        viewModelScope.launch {
            _state.value = _state.value.copy(isLoading = true, error = null)
            try {
                val response = repo.getOrders()
                _state.value = HubOrdersState(orders = response.data, isLoading = false)
            } catch (e: Exception) {
                _state.value = _state.value.copy(isLoading = false, error = e.message)
            }
        }
    }

    fun submitOrder(orderId: String) {
        viewModelScope.launch {
            try {
                repo.submitOrder(orderId)
                val response = repo.getOrders()
                _state.value = _state.value.copy(orders = response.data)
            } catch (e: Exception) {
                _state.value = _state.value.copy(error = e.message)
            }
        }
    }

    fun updateItemStatusWithNote(orderId: String, itemId: String, status: String, note: String) {
        viewModelScope.launch {
            try {
                repo.updateItemStatusWithNote(orderId, itemId, status, note)
                val response = repo.getOrders()
                _state.value = _state.value.copy(orders = response.data)
            } catch (e: Exception) {
                _state.value = _state.value.copy(error = e.message)
            }
        }
    }

    fun updateItemStatus(orderId: String, itemId: String, status: String) {
        viewModelScope.launch {
            try {
                repo.updateItemStatus(orderId, itemId, status)
                // Refresh without resetting loading state (keeps UI stable)
                val response = repo.getOrders()
                _state.value = _state.value.copy(orders = response.data)
            } catch (e: Exception) {
                _state.value = _state.value.copy(error = e.message)
            }
        }
    }
}
