package com.istre3.app.ui.hub

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Logout
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import com.istre3.app.data.repository.AuthRepository
import com.istre3.app.ui.theme.*
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

data class HubProfileState(
    val name: String = "",
    val phone: String = "",
    val email: String = "",
    val isLoading: Boolean = true,
)

@HiltViewModel
class HubProfileViewModel @Inject constructor(
    private val authRepo: AuthRepository,
) : ViewModel() {
    private val _state = MutableStateFlow(HubProfileState())
    val state = _state.asStateFlow()

    init {
        viewModelScope.launch {
            val user = authRepo.currentUser.value
            _state.value = HubProfileState(
                name = user?.name ?: "",
                phone = user?.phone ?: "",
                email = user?.email ?: "",
                isLoading = false,
            )
        }
    }

    fun logout(onDone: () -> Unit) {
        viewModelScope.launch {
            authRepo.logout()
            onDone()
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HubProfileScreen(
    onLogout: () -> Unit,
    viewModel: HubProfileViewModel = hiltViewModel(),
) {
    val state by viewModel.state.collectAsState()

    Scaffold(
        containerColor = MaterialTheme.colorScheme.background,
        topBar = {
            TopAppBar(
                title = { Text("Profile", color = Gold) },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = MaterialTheme.colorScheme.surfaceVariant),
            )
        },
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .padding(SpacingL)
                .verticalScroll(rememberScrollState()),
            verticalArrangement = Arrangement.spacedBy(SpacingM),
        ) {
            // Name
            ArcGlowCard(modifier = Modifier.fillMaxWidth()) {
                Column(modifier = Modifier.padding(SpacingM)) {
                    Text("Name", color = TextSecondary, fontSize = 12.sp)
                    Text(state.name, color = TextPrimary, fontSize = 16.sp, fontWeight = FontWeight.Medium)
                }
            }

            // Phone
            ArcGlowCard(modifier = Modifier.fillMaxWidth()) {
                Column(modifier = Modifier.padding(SpacingM)) {
                    Text("Phone", color = TextSecondary, fontSize = 12.sp)
                    Text(state.phone, color = TextPrimary, fontSize = 16.sp, fontWeight = FontWeight.Medium)
                }
            }

            // Email
            ArcGlowCard(modifier = Modifier.fillMaxWidth()) {
                Column(modifier = Modifier.padding(SpacingM)) {
                    Text("Email", color = TextSecondary, fontSize = 12.sp)
                    Text(
                        state.email.ifBlank { "Not set" },
                        color = if (state.email.isBlank()) TextTertiary else TextPrimary,
                        fontSize = 16.sp,
                        fontWeight = FontWeight.Medium,
                    )
                }
            }

            Spacer(Modifier.weight(1f))

            // Logout
            OutlinedButton(
                onClick = { viewModel.logout(onLogout) },
                modifier = Modifier.fillMaxWidth(),
                colors = ButtonDefaults.outlinedButtonColors(contentColor = HotRed),
            ) {
                Icon(Icons.AutoMirrored.Filled.Logout, contentDescription = null)
                Spacer(Modifier.width(SpacingS))
                Text("LOGOUT", fontWeight = FontWeight.Bold)
            }
        }
    }
}
