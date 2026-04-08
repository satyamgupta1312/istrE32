package com.istre3.app.ui.hub

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Inbox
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
fun ZoneScreen(
    zoneType: String,
    viewModel: ZoneViewModel = hiltViewModel(),
) {
    val state by viewModel.state.collectAsState()
    val baseTitle = if (zoneType == "a") "Zone A — Pickup" else "Zone B — Delivery"
    val bagCount = state.bags.size
    val accentColor = if (zoneType == "a") ArcBlue else Gold
    var showScanDialog by remember { mutableStateOf(false) }
    var selectedBagQr by remember { mutableStateOf("") }

    // Show snackbar for scan result
    val snackbarHostState = remember { SnackbarHostState() }
    LaunchedEffect(state.scanResult, state.scanError) {
        state.scanResult?.let {
            snackbarHostState.showSnackbar(it)
            viewModel.clearScanState()
        }
        state.scanError?.let {
            snackbarHostState.showSnackbar("Error: $it")
            viewModel.clearScanState()
        }
    }

    Scaffold(
        containerColor = MaterialTheme.colorScheme.background,
        snackbarHost = { SnackbarHost(snackbarHostState) },
        topBar = {
            TopAppBar(
                title = {
                    Column {
                        Text(baseTitle, color = accentColor, fontSize = 18.sp)
                        if (!state.isLoading) {
                            Text(
                                "$bagCount ${if (bagCount == 1) "bag" else "bags"}",
                                color = TextSecondary,
                                fontSize = 11.sp,
                            )
                        }
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = MaterialTheme.colorScheme.surfaceVariant),
            )
        },
    ) { padding ->
        Box(Modifier.fillMaxSize().padding(padding)) {
            when {
                state.isLoading -> {
                    SkeletonList(count = 5, itemHeight = 72.dp)
                }
                state.bags.isEmpty() -> {
                    EmptyStateView(
                        title = "No bags in this zone",
                        subtitle = if (zoneType == "a") "Awaiting bag pickups" else "No bags ready for delivery",
                        icon = Icons.Default.Inbox,
                    )
                }
                else -> {
                    LazyColumn(
                        modifier = Modifier.fillMaxSize(),
                        contentPadding = PaddingValues(SpacingL),
                        verticalArrangement = Arrangement.spacedBy(SpacingM),
                    ) {
                        items(state.bags, key = { it.id }) { bag ->
                            ArcGlowCard(
                                modifier = Modifier.fillMaxWidth().clickable {
                                    if (zoneType == "a") {
                                        selectedBagQr = bag.qrCode
                                        showScanDialog = true
                                    }
                                },
                                glowColor = accentColor,
                            ) {
                                Row(
                                    Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically,
                                ) {
                                    Column {
                                        Text(
                                            bag.qrCode,
                                            color = TextPrimary,
                                            fontSize = 15.sp,
                                            fontWeight = FontWeight.Medium,
                                        )
                                        bag.orderNumber?.let {
                                            Text("Order: $it", color = TextSecondary, fontSize = 12.sp)
                                        }
                                        if (zoneType == "a") {
                                            Text("Tap to assign & start ironing", color = ArcBlue, fontSize = 11.sp)
                                        }
                                    }
                                    StatusBadge(text = bag.status, color = accentColor)
                                }
                            }
                        }
                    }
                }
            }
        }
    }

    // Confirm scan dialog
    if (showScanDialog) {
        AlertDialog(
            onDismissRequest = { showScanDialog = false },
            containerColor = Gunmetal,
            title = { Text("Assign Bag", color = Gold) },
            text = {
                Text(
                    "Scan bag $selectedBagQr? This will assign all items to you for ironing.",
                    color = TextPrimary,
                )
            },
            confirmButton = {
                TextButton(onClick = {
                    showScanDialog = false
                    viewModel.scanBag(selectedBagQr)
                }) {
                    Text("ASSIGN TO ME", color = NeonGreen)
                }
            },
            dismissButton = {
                TextButton(onClick = { showScanDialog = false }) {
                    Text("CANCEL", color = TextSecondary)
                }
            },
        )
    }
}
