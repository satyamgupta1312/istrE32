package com.istre3.app.ui.hub

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ListAlt
import androidx.compose.material.icons.filled.Dashboard
import androidx.compose.material.icons.filled.Inbox
import androidx.compose.material.icons.filled.Layers
import androidx.compose.material.icons.filled.LocalShipping
import androidx.compose.material.icons.filled.Person
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import com.istre3.app.ui.navigation.Screen
import com.istre3.app.ui.theme.*

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HubDashboardScreen(
    onNavigate: (route: String) -> Unit,
    viewModel: HubDashboardViewModel = hiltViewModel(),
) {
    val state by viewModel.state.collectAsState()

    // Refresh on resume
    val lifecycleOwner = androidx.lifecycle.compose.LocalLifecycleOwner.current
    DisposableEffect(lifecycleOwner) {
        val observer = androidx.lifecycle.LifecycleEventObserver { _, event ->
            if (event == androidx.lifecycle.Lifecycle.Event.ON_RESUME) {
                viewModel.load()
            }
        }
        lifecycleOwner.lifecycle.addObserver(observer)
        onDispose { lifecycleOwner.lifecycle.removeObserver(observer) }
    }

    Scaffold(
        containerColor = MaterialTheme.colorScheme.background,
        topBar = {
            TopAppBar(
                title = { Text("Hub Dashboard", color = Gold) },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = MaterialTheme.colorScheme.surfaceVariant),
            )
        },
        bottomBar = {
            HubBottomNav(currentRoute = Screen.HubDashboard.route, onNavigate = onNavigate)
        },
    ) { padding ->
        when {
            state.isLoading -> {
                Box(Modifier.fillMaxSize().padding(padding), contentAlignment = Alignment.Center) {
                    ArcReactorSpinner(size = 56.dp)
                }
            }
            state.error != null -> {
                Box(
                    Modifier.fillMaxSize().padding(padding).padding(SpacingL),
                    contentAlignment = Alignment.Center,
                ) {
                    ErrorCard(
                        message = state.error ?: "Failed to load dashboard",
                        onRetry = { viewModel.load() },
                        modifier = Modifier.fillMaxWidth(),
                    )
                }
            }
            else -> {
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(padding)
                        .padding(SpacingL),
                    verticalArrangement = Arrangement.spacedBy(SpacingM),
                ) {
                    val d = state.dashboard

                    // Stats row 1
                    Row(horizontalArrangement = Arrangement.spacedBy(SpacingM)) {
                        StatCard("Zone A", "${d?.zoneA ?: 0}", ArcBlue, Modifier.weight(1f))
                        StatCard("Ironing", "${d?.ironing ?: 0}", AmberGlow, Modifier.weight(1f))
                    }

                    // Stats row 2
                    Row(horizontalArrangement = Arrangement.spacedBy(SpacingM)) {
                        StatCard("Zone B", "${d?.zoneB ?: 0}", NeonGreen, Modifier.weight(1f))
                        StatCard("Dispatched", "${d?.dispatched ?: 0}", Gold, Modifier.weight(1f))
                    }

                    // Stats row 3
                    Row(horizontalArrangement = Arrangement.spacedBy(SpacingM)) {
                        StatCard("Total Staff", "${d?.totalStaff ?: 0}", ArcBlue, Modifier.weight(1f))
                        StatCard("Bags", "${d?.availableBags ?: 0}/${d?.totalBags ?: 0}", NeonGreen, Modifier.weight(1f))
                    }

                    Spacer(Modifier.height(SpacingS))

                    // Zone cards
                    ArcGlowCard(
                        modifier = Modifier.fillMaxWidth().clickable { onNavigate(Screen.HubZone.create("a")) },
                        glowColor = ArcBlue,
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.Default.Inbox, contentDescription = null, tint = ArcBlue, modifier = Modifier.size(IconSizeL))
                            Spacer(Modifier.width(SpacingM))
                            Column {
                                Text("Zone A — Pickup Queue", color = TextPrimary, fontSize = 14.sp)
                                Text("Bags waiting for ironing", color = TextSecondary, fontSize = 12.sp)
                            }
                        }
                    }

                    ArcGlowCard(
                        modifier = Modifier.fillMaxWidth().clickable { onNavigate(Screen.HubZone.create("b")) },
                        glowColor = Gold,
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.Default.LocalShipping, contentDescription = null, tint = Gold, modifier = Modifier.size(IconSizeL))
                            Spacer(Modifier.width(SpacingM))
                            Column {
                                Text("Zone B — Ready for Delivery", color = TextPrimary, fontSize = 14.sp)
                                Text("Ironed bags ready for dispatch", color = TextSecondary, fontSize = 12.sp)
                            }
                        }
                    }

                    Spacer(Modifier.height(SpacingS))

                    // Check-in button
                    if (state.checkedIn) {
                        OutlinedButton(
                            onClick = {},
                            enabled = false,
                            modifier = Modifier.fillMaxWidth(),
                            colors = ButtonDefaults.outlinedButtonColors(
                                disabledContentColor = NeonGreen,
                            ),
                        ) {
                            Text("CHECKED IN", fontWeight = FontWeight.Bold)
                        }
                    } else {
                        GoldButton(
                            "CHECK IN",
                            onClick = {
                                viewModel.markCheckedIn()
                                onNavigate(Screen.HubCheckIn.route)
                            },
                            modifier = Modifier.fillMaxWidth(),
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun HubBottomNav(currentRoute: String, onNavigate: (String) -> Unit) {
    NavigationBar(containerColor = MaterialTheme.colorScheme.surfaceVariant) {
        val items = listOf(
            Triple(Screen.HubDashboard.route, "Dashboard", Icons.Default.Dashboard),
            Triple(Screen.HubOrders.route, "Orders", Icons.AutoMirrored.Filled.ListAlt),
            Triple(Screen.HubZone.create("a"), "Zones", Icons.Default.Layers),
            Triple(Screen.HubProfile.route, "Profile", Icons.Default.Person),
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
