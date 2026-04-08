package com.istre3.app.ui.rider

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ListAlt
import androidx.compose.material.icons.filled.AccountBalanceWallet
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Inventory2
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.QrCodeScanner
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.hilt.navigation.compose.hiltViewModel
import com.istre3.app.domain.model.AssignmentStatus
import com.istre3.app.domain.model.AssignmentType
import com.istre3.app.domain.model.RiderTask
import com.istre3.app.ui.navigation.Screen
import com.istre3.app.ui.theme.*

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun RiderHomeScreen(
    onTaskClick: (taskId: String) -> Unit,
    onNavigate: (route: String) -> Unit,
    viewModel: RiderHomeViewModel = hiltViewModel(),
) {
    val state by viewModel.state.collectAsState()
    var showBatchPickupDialog by remember { mutableStateOf(false) }
    var showHubDropDialog by remember { mutableStateOf(false) }

    // Refresh tasks every time this screen becomes visible (back from task detail, etc.)
    val lifecycleOwner = androidx.lifecycle.compose.LocalLifecycleOwner.current
    DisposableEffect(lifecycleOwner) {
        val observer = androidx.lifecycle.LifecycleEventObserver { _, event ->
            if (event == androidx.lifecycle.Lifecycle.Event.ON_RESUME) {
                viewModel.refresh()
            }
        }
        lifecycleOwner.lifecycle.addObserver(observer)
        onDispose { lifecycleOwner.lifecycle.removeObserver(observer) }
    }

    Scaffold(
        containerColor = MaterialTheme.colorScheme.background,
        topBar = {
            TopAppBar(
                title = {
                    Column {
                        Text(state.userName.ifEmpty { "Rider" }, fontSize = 18.sp, color = Gold)
                        Text(
                            if (state.isOnline) "ONLINE" else "OFFLINE",
                            fontSize = 11.sp,
                            color = if (state.isOnline) NeonGreen else HotRed,
                        )
                    }
                },
                actions = {
                    Switch(
                        checked = state.isOnline,
                        onCheckedChange = { viewModel.toggleOnline() },
                        colors = SwitchDefaults.colors(
                            checkedThumbColor = NeonGreen,
                            checkedTrackColor = NeonGreen.copy(alpha = 0.3f),
                            uncheckedThumbColor = HotRed,
                            uncheckedTrackColor = HotRed.copy(alpha = 0.3f),
                        ),
                    )
                },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = MaterialTheme.colorScheme.surfaceVariant),
            )
        },
        bottomBar = {
            RiderBottomNav(currentRoute = Screen.RiderHome.route, onNavigate = onNavigate)
        },
    ) { padding ->
        if (showBatchPickupDialog) {
            BatchPickupDialog(
                isLoading = state.isBatchPickupLoading,
                error = state.batchPickupError,
                success = state.batchPickupSuccess,
                onSubmit = { codes -> viewModel.batchPickup(codes) },
                onDismiss = {
                    showBatchPickupDialog = false
                    viewModel.clearBatchPickupResult()
                },
            )
        }

        // Hub Drop dialog
        if (showHubDropDialog) {
            BatchPickupDialog(
                title = "Drop Bags at Hub",
                subtitle = "Scan bag QR codes to drop at Zone A",
                buttonLabel = "DROP",
                isLoading = state.isHubDropLoading,
                error = state.hubDropError,
                success = state.hubDropSuccess,
                onSubmit = { codes -> viewModel.hubDropBatch(codes) },
                onDismiss = {
                    showHubDropDialog = false
                    viewModel.clearHubDropResult()
                },
            )
        }

        Box(modifier = Modifier.fillMaxSize().padding(padding)) {
            when {
                state.isLoading && state.tasks.isEmpty() -> {
                    SkeletonList(count = 4, itemHeight = 110.dp)
                }
                state.error != null && state.tasks.isEmpty() -> {
                    Box(
                        Modifier.fillMaxSize().padding(SpacingL),
                        contentAlignment = Alignment.Center,
                    ) {
                        ErrorCard(
                            message = state.error ?: "Failed to load tasks",
                            onRetry = { viewModel.refresh() },
                            modifier = Modifier.fillMaxWidth(),
                        )
                    }
                }
                state.tasks.isEmpty() -> {
                    Column(modifier = Modifier.fillMaxSize()) {
                        if (state.isOnline) {
                            Row(
                                modifier = Modifier.fillMaxWidth().padding(SpacingL),
                                horizontalArrangement = Arrangement.spacedBy(SpacingS),
                            ) {
                                GoldButton(
                                    text = "BATCH PICKUP",
                                    onClick = {
                                        viewModel.clearBatchPickupResult()
                                        showBatchPickupDialog = true
                                    },
                                    modifier = Modifier.weight(1f),
                                )
                                OutlinedButton(
                                    onClick = {
                                        viewModel.clearHubDropResult()
                                        showHubDropDialog = true
                                    },
                                    modifier = Modifier.weight(1f).heightIn(min = MinTouchTarget),
                                    colors = ButtonDefaults.outlinedButtonColors(contentColor = ArcBlue),
                                ) {
                                    Text("DROP BAGS", fontWeight = FontWeight.Bold, fontSize = 13.sp)
                                }
                            }
                        }
                        EmptyStateView(
                            title = "No tasks assigned",
                            subtitle = "Even JARVIS takes a break.",
                            icon = Icons.AutoMirrored.Filled.ListAlt,
                        )
                    }
                }
                else -> {
                    LazyColumn(
                        modifier = Modifier.fillMaxSize(),
                        contentPadding = PaddingValues(SpacingL),
                        verticalArrangement = Arrangement.spacedBy(SpacingM),
                    ) {
                        if (state.isOnline) {
                            item(key = "action_buttons") {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.spacedBy(SpacingS),
                                ) {
                                    GoldButton(
                                        text = "BATCH PICKUP",
                                        onClick = {
                                            viewModel.clearBatchPickupResult()
                                            showBatchPickupDialog = true
                                        },
                                        modifier = Modifier.weight(1f),
                                    )
                                    OutlinedButton(
                                        onClick = {
                                            viewModel.clearHubDropResult()
                                            showHubDropDialog = true
                                        },
                                        modifier = Modifier.weight(1f).heightIn(min = MinTouchTarget),
                                        colors = ButtonDefaults.outlinedButtonColors(contentColor = ArcBlue),
                                    ) {
                                        Text("DROP BAGS", fontWeight = FontWeight.Bold, fontSize = 13.sp)
                                    }
                                }
                            }
                        }
                        items(state.tasks, key = { it.id }) { task ->
                            TaskCard(task = task, onClick = { onTaskClick(task.id) })
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun TaskCard(task: RiderTask, onClick: () -> Unit) {
    ArcGlowCard(
        modifier = Modifier.fillMaxWidth().clickable(onClick = onClick),
        glowColor = if (task.type == AssignmentType.PICKUP) ArcBlue else Gold,
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            // Type badge
            StatusBadge(
                text = task.type.name,
                color = if (task.type == AssignmentType.PICKUP) ArcBlue else Gold,
            )
            Spacer(Modifier.width(SpacingS))
            StatusBadge(
                text = task.status.name.replace("_", " "),
                color = when (task.status) {
                    AssignmentStatus.ASSIGNED -> AmberGlow
                    AssignmentStatus.ACCEPTED -> ArcBlue
                    AssignmentStatus.EN_ROUTE -> Gold
                    AssignmentStatus.ARRIVED -> Gold
                    AssignmentStatus.COMPLETED -> NeonGreen
                    AssignmentStatus.FAILED -> HotRed
                    AssignmentStatus.CANCELLED -> HotRed
                },
            )
            Spacer(Modifier.weight(1f))
            if (task.status == AssignmentStatus.ASSIGNED) {
                PulseIndicator()
            }
        }

        Spacer(Modifier.height(SpacingM))

        Text(
            text = task.order?.consumer?.name?.takeIf { it.isNotBlank() } ?: "Consumer",
            color = TextPrimary,
            fontSize = 16.sp,
        )
        Text(
            text = task.order?.consumer?.address?.takeIf { it.isNotBlank() } ?: "No address",
            color = TextSecondary,
            fontSize = 13.sp,
            maxLines = 2,
        )

        Spacer(Modifier.height(SpacingXS))
        Text(
            text = "${task.order?.itemCount ?: 0} items",
            color = ArcBlue,
            fontSize = 12.sp,
        )
    }
}

@Composable
private fun BatchPickupDialog(
    title: String = "Batch Pickup from Hub",
    subtitle: String = "Enter bag QR codes from Zone B",
    buttonLabel: String = "PICKUP",
    isLoading: Boolean,
    error: String?,
    success: Boolean,
    onSubmit: (List<String>) -> Unit,
    onDismiss: () -> Unit,
) {
    var qrInput by remember { mutableStateOf("") }
    var qrCodes by remember { mutableStateOf(listOf<String>()) }

    // Auto-dismiss on success
    LaunchedEffect(success) {
        if (success) onDismiss()
    }

    Dialog(onDismissRequest = { if (!isLoading) onDismiss() }) {
        ArcGlowCard(
            modifier = Modifier.fillMaxWidth(),
            glowColor = Gold,
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Icon(Icons.Default.Inventory2, contentDescription = null, tint = Gold, modifier = Modifier.size(IconSizeL))
                Spacer(Modifier.width(SpacingS))
                Text(title, color = Gold, fontSize = 18.sp, fontWeight = FontWeight.Bold)
                Spacer(Modifier.weight(1f))
                IconButton(onClick = { if (!isLoading) onDismiss() }) {
                    Icon(Icons.Default.Close, contentDescription = "Close", tint = TextSecondary)
                }
            }

            Spacer(Modifier.height(SpacingS))
            Text("Scan or enter bag QR codes for delivery pickup.", color = TextSecondary, fontSize = 13.sp)

            Spacer(Modifier.height(SpacingM))

            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                OutlinedTextField(
                    value = qrInput,
                    onValueChange = { qrInput = it.uppercase() },
                    label = { Text("Bag QR Code") },
                    placeholder = { Text("e.g. BAG-001") },
                    modifier = Modifier.weight(1f),
                    singleLine = true,
                    enabled = !isLoading,
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = ArcBlue,
                        unfocusedBorderColor = Gunmetal,
                        focusedLabelColor = ArcBlue,
                        cursorColor = ArcBlue,
                        focusedTextColor = TextPrimary,
                        unfocusedTextColor = TextPrimary,
                    ),
                )
                Spacer(Modifier.width(SpacingS))
                OutlinedButton(
                    onClick = {
                        val code = qrInput.trim()
                        if (code.isNotBlank() && code !in qrCodes) {
                            qrCodes = qrCodes + code
                            qrInput = ""
                        }
                    },
                    enabled = qrInput.isNotBlank() && !isLoading,
                    modifier = Modifier.heightIn(min = MinTouchTarget),
                    colors = ButtonDefaults.outlinedButtonColors(contentColor = ArcBlue),
                    shape = RoundedCornerShape(RadiusSmall),
                ) {
                    Text("ADD", fontWeight = FontWeight.SemiBold, fontSize = 13.sp)
                }
            }

            if (qrCodes.isNotEmpty()) {
                Spacer(Modifier.height(SpacingM))
                Text("Added (${qrCodes.size}):", color = TextSecondary, fontSize = 12.sp)
                Spacer(Modifier.height(SpacingXS))
                qrCodes.forEachIndexed { index, code ->
                    Row(
                        modifier = Modifier.fillMaxWidth().padding(vertical = SpacingXS),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        StatusBadge(text = code, color = ArcBlue)
                        Spacer(Modifier.weight(1f))
                        if (!isLoading) {
                            IconButton(
                                onClick = { qrCodes = qrCodes.toMutableList().also { it.removeAt(index) } },
                                modifier = Modifier.size(MinTouchTargetCompact),
                            ) {
                                Icon(Icons.Default.Close, contentDescription = "Remove", tint = HotRed, modifier = Modifier.size(IconSizeS))
                            }
                        }
                    }
                }
            }

            error?.let { err ->
                Spacer(Modifier.height(SpacingM))
                ErrorCard(message = err)
            }

            Spacer(Modifier.height(SpacingL))

            if (isLoading) {
                Box(Modifier.fillMaxWidth(), contentAlignment = Alignment.Center) {
                    ArcReactorSpinner(size = 40.dp)
                }
            } else {
                GoldButton(
                    text = "$buttonLabel (${qrCodes.size} bags)",
                    onClick = { onSubmit(qrCodes) },
                    modifier = Modifier.fillMaxWidth(),
                    enabled = qrCodes.isNotEmpty(),
                )
            }
        }
    }
}

@Composable
fun RiderBottomNav(currentRoute: String, onNavigate: (String) -> Unit) {
    NavigationBar(containerColor = MaterialTheme.colorScheme.surfaceVariant) {
        val items = listOf(
            Triple(Screen.RiderHome.route, "Tasks", Icons.Default.Home),
            Triple(Screen.RiderScanner.route, "Scanner", Icons.Default.QrCodeScanner),
            Triple(Screen.RiderEarnings.route, "Earnings", Icons.Default.AccountBalanceWallet),
            Triple(Screen.RiderProfile.route, "Profile", Icons.Default.Person),
        )
        items.forEach { (route, label, icon) ->
            val selected = currentRoute == route
            NavigationBarItem(
                selected = selected,
                onClick = { if (!selected) onNavigate(route) },
                icon = { Icon(icon, contentDescription = label) },
                label = { Text(label, fontSize = 11.sp) },
                colors = NavigationBarItemDefaults.colors(
                    selectedIconColor = Gold,
                    selectedTextColor = Gold,
                    unselectedIconColor = TextSecondary,
                    unselectedTextColor = TextSecondary,
                    indicatorColor = Gold.copy(alpha = 0.18f),
                ),
            )
        }
    }
}
