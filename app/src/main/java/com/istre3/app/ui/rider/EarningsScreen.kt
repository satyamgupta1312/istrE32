package com.istre3.app.ui.rider

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AccountBalanceWallet
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import com.istre3.app.ui.theme.*

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun EarningsScreen(
    viewModel: EarningsViewModel = hiltViewModel(),
) {
    val state by viewModel.state.collectAsState()

    Scaffold(
        containerColor = MaterialTheme.colorScheme.background,
        topBar = {
            TopAppBar(
                title = { Text("Earnings", color = Gold) },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = MaterialTheme.colorScheme.surfaceVariant),
            )
        },
    ) { padding ->
        if (state.isLoading) {
            Box(Modifier.fillMaxSize().padding(padding), contentAlignment = Alignment.Center) {
                ArcReactorSpinner(size = 56.dp)
            }
        } else {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(padding)
                    .verticalScroll(rememberScrollState())
                    .padding(SpacingL),
            ) {
                val earnings = state.earnings

                // Hero card — projected salary with arc ring
                ArcGlowCard(Modifier.fillMaxWidth(), glowColor = Gold) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier.fillMaxWidth(),
                    ) {
                        // Arc ring progress
                        val present = earnings?.currentMonth?.daysPresent ?: 0
                        val total = earnings?.workingDays ?: 26
                        val progress = if (total > 0) present.toFloat() / total else 0f

                        Box(contentAlignment = Alignment.Center, modifier = Modifier.size(80.dp)) {
                            Canvas(Modifier.size(80.dp)) {
                                val stroke = 6.dp.toPx()
                                val arcSize = Size(size.width - stroke, size.height - stroke)
                                val topLeft = Offset(stroke / 2, stroke / 2)
                                // Background ring
                                drawArc(DarkPanel, 0f, 360f, false, topLeft, arcSize, style = Stroke(stroke))
                                // Progress ring
                                drawArc(Gold, -90f, 360f * progress, false, topLeft, arcSize, style = Stroke(stroke, cap = StrokeCap.Round))
                            }
                            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                Text("$present", color = Gold, fontSize = 20.sp, fontWeight = FontWeight.Bold)
                                Text("/$total", color = TextSecondary, fontSize = 12.sp)
                            }
                        }

                        Spacer(Modifier.width(SpacingL))

                        Column {
                            Text("Projected Salary", color = TextSecondary, fontSize = 12.sp)
                            Text(
                                "Rs ${earnings?.currentMonth?.projectedSalary ?: 0}",
                                color = Gold,
                                fontSize = 28.sp,
                                fontWeight = FontWeight.Bold,
                            )
                            Text(
                                "Rs ${earnings?.perDayRate ?: 0}/day",
                                color = ArcBlue,
                                fontSize = 13.sp,
                            )
                        }
                    }
                }

                Spacer(Modifier.height(SpacingL))

                // Stats row
                Row(horizontalArrangement = Arrangement.spacedBy(SpacingM)) {
                    ArcGlowCard(Modifier.weight(1f)) {
                        Text("Monthly", color = TextSecondary, fontSize = 11.sp)
                        Text(
                            "Rs ${earnings?.monthlySalary ?: 0}",
                            color = TextPrimary,
                            fontSize = 16.sp,
                            fontWeight = FontWeight.SemiBold,
                        )
                    }
                    ArcGlowCard(Modifier.weight(1f)) {
                        Text("Trips", color = TextSecondary, fontSize = 11.sp)
                        Text(
                            "${earnings?.currentMonth?.tripsCompleted ?: 0}",
                            color = ArcBlue,
                            fontSize = 16.sp,
                            fontWeight = FontWeight.SemiBold,
                        )
                    }
                }

                Spacer(Modifier.height(SpacingXL))

                // History
                SectionTitle("History", color = Gold)
                Spacer(Modifier.height(SpacingM))

                if (state.history.isEmpty()) {
                    EmptyStateView(
                        title = "No history yet",
                        subtitle = "Complete trips to see earnings here",
                        icon = Icons.Default.AccountBalanceWallet,
                        modifier = Modifier.height(200.dp),
                    )
                } else {
                    state.history.forEach { h ->
                        ArcGlowCard(Modifier.fillMaxWidth().padding(bottom = SpacingS)) {
                            Row(
                                Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                            ) {
                                Column {
                                    Text("${monthName(h.month)} ${h.year}", color = TextPrimary, fontSize = 14.sp)
                                    Text("${h.daysPresent}/${h.workingDays} days", color = TextSecondary, fontSize = 12.sp)
                                }
                                Text(
                                    "Rs ${h.amount.toInt()}",
                                    color = Gold,
                                    fontSize = 16.sp,
                                    fontWeight = FontWeight.SemiBold,
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

private fun monthName(month: Int): String = listOf(
    "", "Jan", "Feb", "Mar", "Apr", "May", "Jun",
    "Jul", "Aug", "Sep", "Oct", "Nov", "Dec",
).getOrElse(month) { "" }
