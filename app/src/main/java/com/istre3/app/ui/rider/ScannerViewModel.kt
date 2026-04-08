package com.istre3.app.ui.rider

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.istre3.app.data.repository.TaskRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import retrofit2.HttpException
import javax.inject.Inject

data class ScannerState(
    val scannedCode: String? = null,
    val bagInfo: String? = null,
    val error: String? = null,
    val isProcessing: Boolean = false,
)

@HiltViewModel
class ScannerViewModel @Inject constructor(
    private val taskRepo: TaskRepository,
    savedStateHandle: SavedStateHandle,
) : ViewModel() {

    // "scanOnly" mode = just capture QR, don't call bags/scan API
    private val scanOnly: Boolean = savedStateHandle["scanOnly"] ?: false

    private val _state = MutableStateFlow(ScannerState())
    val state = _state.asStateFlow()

    fun onBarcodeDetected(code: String) {
        if (_state.value.isProcessing || _state.value.scannedCode != null) return

        _state.value = _state.value.copy(isProcessing = true, scannedCode = code)

        if (scanOnly) {
            // Just capture the code, no API call
            _state.value = _state.value.copy(
                isProcessing = false,
                bagInfo = "Bag: $code",
            )
            return
        }

        viewModelScope.launch {
            try {
                val bag = taskRepo.scanBag(code)
                _state.value = _state.value.copy(
                    isProcessing = false,
                    bagInfo = "Bag: ${bag.qrCode} | Status: ${bag.status}",
                )
            } catch (e: HttpException) {
                val body = e.response()?.errorBody()?.string() ?: ""
                val msg = Regex("\"message\":\"([^\"]+)\"").find(body)?.groupValues?.get(1)
                    ?: "Error ${e.code()}"
                _state.value = _state.value.copy(
                    isProcessing = false,
                    error = msg,
                )
            } catch (e: Exception) {
                _state.value = _state.value.copy(
                    isProcessing = false,
                    error = e.message ?: "Scan failed",
                )
            }
        }
    }

    fun reset() {
        _state.value = ScannerState()
    }
}
