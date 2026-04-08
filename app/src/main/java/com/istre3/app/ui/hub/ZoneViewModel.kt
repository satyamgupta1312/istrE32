package com.istre3.app.ui.hub

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.istre3.app.data.repository.HubRepository
import com.istre3.app.domain.model.ZoneBag
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import javax.inject.Inject

data class ZoneState(
    val bags: List<ZoneBag> = emptyList(),
    val isLoading: Boolean = true,
    val error: String? = null,
    val zoneType: String = "a",
    val scanResult: String? = null,
    val scanError: String? = null,
)

@HiltViewModel
class ZoneViewModel @Inject constructor(
    private val repo: HubRepository,
    savedStateHandle: SavedStateHandle,
) : ViewModel() {

    private val _state = MutableStateFlow(ZoneState(zoneType = savedStateHandle["type"] ?: "a"))
    val state = _state.asStateFlow()

    init { load() }

    fun load() {
        viewModelScope.launch {
            _state.value = _state.value.copy(isLoading = true, error = null)
            try {
                val bags = if (_state.value.zoneType == "a") repo.getZoneA() else repo.getZoneB()
                _state.value = _state.value.copy(bags = bags, isLoading = false)
            } catch (e: Exception) {
                _state.value = _state.value.copy(isLoading = false, error = e.message)
            }
        }
    }

    fun scanBag(qrCode: String) {
        viewModelScope.launch {
            _state.value = _state.value.copy(scanResult = null, scanError = null)
            try {
                repo.scanBag(qrCode)
                _state.value = _state.value.copy(scanResult = "Bag $qrCode assigned! Items ready for ironing.")
                load() // Refresh list
            } catch (e: Exception) {
                _state.value = _state.value.copy(scanError = e.message ?: "Scan failed")
            }
        }
    }

    fun clearScanState() {
        _state.value = _state.value.copy(scanResult = null, scanError = null)
    }
}
