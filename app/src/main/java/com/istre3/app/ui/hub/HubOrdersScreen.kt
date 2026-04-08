package com.istre3.app.ui.hub

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ListAlt
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.RadioButtonUnchecked
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import com.istre3.app.data.remote.dto.UpdateItemStatusRequest
import com.istre3.app.ui.theme.*

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HubOrdersScreen(
    viewModel: HubOrdersViewModel = hiltViewModel(),
) {
    val state by viewModel.state.collectAsState()
    var expandedOrderId by remember { mutableStateOf<Int?>(null) }
    var issueDialogItem by remember { mutableStateOf<Pair<String, String>?>(null) } // orderId, itemId
    var issueNote by remember { mutableStateOf("") }
    var issueType by remember { mutableStateOf("DAMAGED") }

    Scaffold(
        containerColor = MaterialTheme.colorScheme.background,
        topBar = {
            TopAppBar(
                title = { Text("Hub Orders", color = Gold) },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = MaterialTheme.colorScheme.surfaceVariant),
            )
        },
    ) { padding ->
        Box(Modifier.fillMaxSize().padding(padding)) {
            when {
                state.isLoading -> {
                    SkeletonList(count = 5, itemHeight = 72.dp)
                }
                state.orders.isEmpty() -> {
                    EmptyStateView(
                        title = "No orders",
                        subtitle = "New orders will show up here",
                        icon = Icons.AutoMirrored.Filled.ListAlt,
                    )
                }
                else -> {
                    LazyColumn(
                        modifier = Modifier.fillMaxSize(),
                        contentPadding = PaddingValues(SpacingL),
                        verticalArrangement = Arrangement.spacedBy(SpacingM),
                    ) {
                        items(state.orders, key = { it.id }) { order ->
                            val isExpanded = expandedOrderId == order.id

                            ArcGlowCard(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clickable {
                                        expandedOrderId = if (isExpanded) null else order.id
                                    },
                            ) {
                                Column {
                                    Row(
                                        Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        verticalAlignment = Alignment.CenterVertically,
                                    ) {
                                        Column {
                                            Text(
                                                order.consumer?.name?.takeIf { it.isNotBlank() } ?: "Consumer",
                                                color = TextPrimary,
                                                fontSize = 15.sp,
                                            )
                                            Text(
                                                "${order.itemCount} items",
                                                color = TextSecondary,
                                                fontSize = 12.sp,
                                            )
                                        }
                                        StatusBadge(
                                            text = order.status.replace("_", " "),
                                            color = when {
                                                order.status.contains("COMPLETED") || order.status == "DELIVERED" -> NeonGreen
                                                order.status.contains("CANCEL") -> HotRed
                                                order.status.contains("IRONING") -> AmberGlow
                                                else -> ArcBlue
                                            },
                                        )
                                    }

                                    // Expanded: show items
                                    AnimatedVisibility(visible = isExpanded) {
                                        Column(modifier = Modifier.padding(top = SpacingM)) {
                                            Divider(color = Gunmetal, thickness = 1.dp)
                                            Spacer(Modifier.height(SpacingS))

                                            if (order.items.isNullOrEmpty()) {
                                                Text("No items", color = TextTertiary, fontSize = 12.sp)
                                            } else {
                                                order.items.forEach { item ->
                                                    Column(
                                                        modifier = Modifier
                                                            .fillMaxWidth()
                                                            .padding(vertical = 4.dp),
                                                    ) {
                                                        Row(
                                                            modifier = Modifier.fillMaxWidth(),
                                                            horizontalArrangement = Arrangement.SpaceBetween,
                                                            verticalAlignment = Alignment.CenterVertically,
                                                        ) {
                                                            // Item name + icon
                                                            Row(
                                                                verticalAlignment = Alignment.CenterVertically,
                                                                modifier = Modifier.weight(1f),
                                                            ) {
                                                                Icon(
                                                                    when (item.status) {
                                                                        "DONE" -> Icons.Default.CheckCircle
                                                                        "DAMAGED", "MISSING" -> Icons.Default.CheckCircle
                                                                        else -> Icons.Default.RadioButtonUnchecked
                                                                    },
                                                                    contentDescription = null,
                                                                    tint = when (item.status) {
                                                                        "DONE" -> NeonGreen
                                                                        "DAMAGED", "MISSING" -> HotRed
                                                                        else -> TextTertiary
                                                                    },
                                                                    modifier = Modifier.size(20.dp),
                                                                )
                                                                Spacer(Modifier.width(SpacingS))
                                                                Column {
                                                                    Text(
                                                                        item.description ?: item.itemType,
                                                                        color = TextPrimary,
                                                                        fontSize = 13.sp,
                                                                    )
                                                                    // Show status label for DAMAGED/MISSING
                                                                    if (item.status == "DAMAGED" || item.status == "MISSING") {
                                                                        Text(
                                                                            item.status,
                                                                            color = HotRed,
                                                                            fontSize = 10.sp,
                                                                            fontWeight = FontWeight.Bold,
                                                                        )
                                                                    }
                                                                }
                                                            }

                                                            // Action buttons — only show if order is still editable (not READY_FOR_DELIVERY or beyond)
                                                            val editable = order.status == "IRONING_IN_PROGRESS" || order.status == "IRONING_COMPLETED" || order.status == "HUB_DROP_COMPLETED"
                                                            if (editable) Row(horizontalArrangement = Arrangement.spacedBy(2.dp)) {
                                                                // DONE button
                                                                TextButton(
                                                                    onClick = {
                                                                        if (item.status == "DONE") {
                                                                            viewModel.updateItemStatus(order.id.toString(), item.id.toString(), "PENDING")
                                                                        } else {
                                                                            viewModel.updateItemStatus(order.id.toString(), item.id.toString(), "DONE")
                                                                        }
                                                                    },
                                                                    contentPadding = PaddingValues(horizontal = 6.dp, vertical = 0.dp),
                                                                ) {
                                                                    Text(
                                                                        if (item.status == "DONE") "UNDO" else "DONE",
                                                                        color = if (item.status == "DONE") AmberGlow else NeonGreen,
                                                                        fontSize = 11.sp,
                                                                        fontWeight = FontWeight.Bold,
                                                                    )
                                                                }
                                                                // ISSUE button
                                                                TextButton(
                                                                    onClick = {
                                                                        if (item.status == "DAMAGED" || item.status == "MISSING") {
                                                                            viewModel.updateItemStatus(order.id.toString(), item.id.toString(), "PENDING")
                                                                        } else {
                                                                            issueDialogItem = Pair(order.id.toString(), item.id.toString())
                                                                            issueNote = ""
                                                                            issueType = "DAMAGED"
                                                                        }
                                                                    },
                                                                    contentPadding = PaddingValues(horizontal = 6.dp, vertical = 0.dp),
                                                                ) {
                                                                    Text(
                                                                        when (item.status) {
                                                                            "DAMAGED" -> "UNDO"
                                                                            "MISSING" -> "UNDO"
                                                                            else -> "ISSUE"
                                                                        },
                                                                    color = HotRed,
                                                                    fontSize = 11.sp,
                                                                    fontWeight = FontWeight.Bold,
                                                                )
                                                            }
                                                        }
                                                        // Show damage note if exists
                                                        if (!item.damageNote.isNullOrBlank()) {
                                                            Text(
                                                                "Note: ${item.damageNote}",
                                                                color = HotRed.copy(alpha = 0.7f),
                                                                fontSize = 11.sp,
                                                                modifier = Modifier.padding(start = 28.dp, top = 2.dp),
                                                            )
                                                        }
                                                    }
                                                }
                                            }

                                            // SUBMIT button — show when all items are done/damaged/missing
                                            val allTerminal = !order.items.isNullOrEmpty() && order.items.all {
                                                it.status == "DONE" || it.status == "DAMAGED" || it.status == "MISSING"
                                            }
                                            if (allTerminal && (order.status == "IRONING_IN_PROGRESS" || order.status == "IRONING_COMPLETED")) {
                                                Spacer(Modifier.height(SpacingM))
                                                GoldButton(
                                                    "SUBMIT — READY FOR DELIVERY",
                                                    onClick = { viewModel.submitOrder(order.id.toString()) },
                                                    modifier = Modifier.fillMaxWidth(),
                                                )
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
    }

    // Issue dialog — report DAMAGED or MISSING with reason
    if (issueDialogItem != null) {
        AlertDialog(
            onDismissRequest = { issueDialogItem = null },
            containerColor = Gunmetal,
            title = { Text("Report Issue", color = Gold) },
            text = {
                Column {
                    // Type selector
                    Row(horizontalArrangement = Arrangement.spacedBy(SpacingS)) {
                        FilterChip(
                            selected = issueType == "DAMAGED",
                            onClick = { issueType = "DAMAGED" },
                            label = { Text("Damaged") },
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = HotRed.copy(alpha = 0.2f),
                                selectedLabelColor = HotRed,
                            ),
                        )
                        FilterChip(
                            selected = issueType == "MISSING",
                            onClick = { issueType = "MISSING" },
                            label = { Text("Missing") },
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = AmberGlow.copy(alpha = 0.2f),
                                selectedLabelColor = AmberGlow,
                            ),
                        )
                    }
                    Spacer(Modifier.height(SpacingM))
                    OutlinedTextField(
                        value = issueNote,
                        onValueChange = { issueNote = it },
                        label = { Text("Reason / Description") },
                        placeholder = { Text("e.g. Fabric torn, stain won't come out") },
                        modifier = Modifier.fillMaxWidth(),
                        minLines = 2,
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = ArcBlue,
                            unfocusedBorderColor = Gunmetal,
                            focusedLabelColor = ArcBlue,
                            cursorColor = ArcBlue,
                            focusedTextColor = TextPrimary,
                            unfocusedTextColor = TextPrimary,
                        ),
                    )
                }
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        val (orderId, itemId) = issueDialogItem!!
                        viewModel.updateItemStatusWithNote(orderId, itemId, issueType, issueNote.trim())
                        issueDialogItem = null
                    },
                    enabled = issueNote.isNotBlank(),
                ) {
                    Text("SUBMIT", color = if (issueNote.isNotBlank()) HotRed else TextTertiary)
                }
            },
            dismissButton = {
                TextButton(onClick = { issueDialogItem = null }) {
                    Text("CANCEL", color = TextSecondary)
                }
            },
        )
    }
}
}
