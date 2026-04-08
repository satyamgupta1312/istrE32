package com.istre3.app

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.animation.*
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.compose.rememberNavController
import com.istre3.app.data.repository.AuthRepository
import com.istre3.app.domain.model.UserRole
import com.istre3.app.ui.navigation.AppNavGraph
import com.istre3.app.ui.navigation.Screen
import com.istre3.app.ui.theme.*
import dagger.hilt.android.AndroidEntryPoint
import kotlinx.coroutines.delay
import javax.inject.Inject

@AndroidEntryPoint
class MainActivity : ComponentActivity() {

    @Inject lateinit var authRepository: AuthRepository

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            IstrE3Theme {
                var showSplash by remember { mutableStateOf(true) }
                var startDestination by remember { mutableStateOf<String?>(null) }

                LaunchedEffect(Unit) {
                    // Determine start destination
                    startDestination = if (authRepository.isLoggedIn) {
                        val user = authRepository.currentUser.value
                        val role = user?.role
                        // Check if already checked in today
                        val checkedIn = try { authRepository.isCheckedInToday() } catch (_: Exception) { false }
                        if (checkedIn) {
                            when (role) {
                                UserRole.HUB_STAFF -> Screen.HubDashboard.route
                                else -> Screen.RiderHome.route
                            }
                        } else {
                            // Not checked in today -- go to daily check-in
                            Screen.DailyCheckIn.route
                        }
                    } else {
                        Screen.Login.route
                    }
                    delay(1500) // Show splash for 1.5s
                    showSplash = false
                }

                if (showSplash || startDestination == null) {
                    // Splash Screen
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .background(SuitBlack),
                        contentAlignment = Alignment.Center,
                    ) {
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            ArcReactorSpinner(size = 80.dp)
                            Spacer(Modifier.height(24.dp))
                            Text(
                                "istrE3",
                                color = Gold,
                                fontSize = 32.sp,
                                fontWeight = FontWeight.Bold,
                            )
                            Spacer(Modifier.height(8.dp))
                            Text(
                                "IRON MAN MODE ACTIVATED",
                                color = ArcBlue,
                                fontSize = 12.sp,
                            )
                        }
                    }
                } else {
                    // Main App
                    val navController = rememberNavController()
                    AppNavGraph(
                        navController = navController,
                        startDestination = startDestination!!,
                    )
                }
            }
        }
    }
}
