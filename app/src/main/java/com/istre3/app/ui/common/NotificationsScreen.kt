package com.istre3.app.ui.common

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Circle
import androidx.compose.material.icons.filled.NotificationsNone
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import com.istre3.app.ui.theme.*

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun NotificationsScreen(
    viewModel: NotificationsViewModel = hiltViewModel(),
) {
    val state by viewModel.state.collectAsState()

    Scaffold(
        containerColor = MaterialTheme.colorScheme.background,
        topBar = {
            TopAppBar(
                title = { Text("Notifications", color = Gold) },
                actions = {
                    TextButton(onClick = { viewModel.markAllRead() }) {
                        Text("Mark all read", color = ArcBlue, fontSize = 12.sp)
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
                state.notifications.isEmpty() -> {
                    EmptyStateView(
                        title = "No notifications",
                        subtitle = "You're all caught up",
                        icon = Icons.Default.NotificationsNone,
                    )
                }
                else -> {
                    LazyColumn(
                        modifier = Modifier.fillMaxSize(),
                        contentPadding = PaddingValues(SpacingL),
                        verticalArrangement = Arrangement.spacedBy(SpacingS),
                    ) {
                        items(state.notifications) { notif ->
                            ArcGlowCard(
                                Modifier.fillMaxWidth(),
                                glowColor = if (!notif.isRead) ArcBlue else DarkPanel,
                            ) {
                                Row(verticalAlignment = Alignment.Top) {
                                    if (!notif.isRead) {
                                        Icon(
                                            Icons.Default.Circle,
                                            contentDescription = null,
                                            tint = ArcBlue,
                                            modifier = Modifier.size(8.dp).padding(top = 6.dp),
                                        )
                                        Spacer(Modifier.width(SpacingS))
                                    }
                                    Column {
                                        Text(notif.title, color = TextPrimary, fontSize = 14.sp)
                                        Text(notif.body, color = TextSecondary, fontSize = 12.sp)
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}
