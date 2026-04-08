package com.istre3.app.ui.rider

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Logout
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import com.istre3.app.ui.theme.*

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ProfileScreen(
    onLogout: () -> Unit,
    viewModel: ProfileViewModel = hiltViewModel(),
) {
    val state by viewModel.state.collectAsState()

    Scaffold(
        containerColor = MaterialTheme.colorScheme.background,
        topBar = {
            TopAppBar(
                title = { Text("Profile", color = Gold) },
                actions = {
                    IconButton(onClick = { viewModel.logout(onLogout) }) {
                        Icon(Icons.AutoMirrored.Filled.Logout, contentDescription = "Logout", tint = HotRed)
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = MaterialTheme.colorScheme.surfaceVariant),
            )
        },
    ) { padding ->
        if (state.isLoading) {
            Box(Modifier.fillMaxSize().padding(padding), contentAlignment = Alignment.Center) {
                ArcReactorSpinner(size = 48.dp)
            }
        } else {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(padding)
                    .verticalScroll(rememberScrollState())
                    .padding(SpacingL),
                verticalArrangement = Arrangement.spacedBy(SpacingM),
            ) {
                // User info (read-only)
                ArcGlowCard(Modifier.fillMaxWidth()) {
                    Text(
                        state.name.takeIf { it.isNotBlank() } ?: "Unknown user",
                        color = TextPrimary,
                        fontSize = 18.sp,
                        fontWeight = FontWeight.Medium,
                    )
                    Text(state.phone, color = TextSecondary, fontSize = 14.sp)
                }

                SectionTitle("Vehicle Information", color = Gold)

                IstrTextField(
                    value = state.vehicleType,
                    onValueChange = { viewModel.onFieldChange("vehicleType", it) },
                    label = "Vehicle Type",
                    modifier = Modifier.fillMaxWidth(),
                )
                IstrTextField(
                    value = state.vehicleNumber,
                    onValueChange = { viewModel.onFieldChange("vehicleNumber", it) },
                    label = "Vehicle Number",
                    modifier = Modifier.fillMaxWidth(),
                )

                Spacer(Modifier.height(SpacingS))
                SectionTitle("Payment Details", color = Gold)

                IstrTextField(
                    value = state.bankAccountNo,
                    onValueChange = { viewModel.onFieldChange("bankAccountNo", it) },
                    label = "Bank Account No",
                    modifier = Modifier.fillMaxWidth(),
                )
                IstrTextField(
                    value = state.bankIfsc,
                    onValueChange = { viewModel.onFieldChange("bankIfsc", it) },
                    label = "Bank IFSC",
                    modifier = Modifier.fillMaxWidth(),
                )
                IstrTextField(
                    value = state.upiId,
                    onValueChange = { viewModel.onFieldChange("upiId", it) },
                    label = "UPI ID",
                    modifier = Modifier.fillMaxWidth(),
                )

                state.error?.let {
                    ErrorCard(message = it, modifier = Modifier.fillMaxWidth())
                }
                if (state.saved) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            Icons.Default.CheckCircle,
                            contentDescription = null,
                            tint = NeonGreen,
                            modifier = Modifier.size(IconSizeS),
                        )
                        Spacer(Modifier.width(SpacingS))
                        Text("Profile saved!", color = NeonGreen, fontSize = 13.sp)
                    }
                }

                Spacer(Modifier.height(SpacingS))

                if (state.isSaving) {
                    Box(Modifier.fillMaxWidth(), contentAlignment = Alignment.Center) {
                        ArcReactorSpinner(size = 36.dp)
                    }
                } else {
                    GoldButton("SAVE", onClick = { viewModel.save() }, modifier = Modifier.fillMaxWidth())
                }
            }
        }
    }
}
