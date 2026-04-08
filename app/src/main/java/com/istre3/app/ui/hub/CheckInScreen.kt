package com.istre3.app.ui.hub

import android.Manifest
import android.content.pm.PackageManager
import android.graphics.Bitmap
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.CameraAlt
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.LocationOff
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.content.ContextCompat
import androidx.hilt.navigation.compose.hiltViewModel
import com.google.android.gms.location.LocationServices
import com.istre3.app.ui.theme.*
import java.io.File
import java.io.FileOutputStream

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CheckInScreen(
    onBack: () -> Unit,
    viewModel: CheckInViewModel = hiltViewModel(),
) {
    val state by viewModel.state.collectAsState()
    val context = LocalContext.current

    // Camera launcher — returns a thumbnail bitmap
    val cameraLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.TakePicturePreview(),
    ) { bitmap: Bitmap? ->
        if (bitmap != null) {
            try {
                val photosDir = File(context.filesDir, "photos").apply { mkdirs() }
                val file = File(photosDir, "checkin_${System.currentTimeMillis()}.jpg")
                FileOutputStream(file).use { out ->
                    bitmap.compress(Bitmap.CompressFormat.JPEG, 80, out)
                }
                viewModel.setPhoto(file.absolutePath)
            } catch (_: Exception) { }
        }
    }

    val cameraPermissionLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.RequestPermission(),
    ) { granted -> if (granted) cameraLauncher.launch(null) }

    // Fetch location
    LaunchedEffect(Unit) {
        val fusedClient = LocationServices.getFusedLocationProviderClient(context)
        if (ContextCompat.checkSelfPermission(context, Manifest.permission.ACCESS_FINE_LOCATION) == PackageManager.PERMISSION_GRANTED) {
            fusedClient.lastLocation.addOnSuccessListener { loc ->
                if (loc != null) viewModel.setLocation(loc.latitude, loc.longitude)
            }
        }
    }

    val locationPermission = rememberLauncherForActivityResult(
        ActivityResultContracts.RequestPermission(),
    ) { granted ->
        if (granted) {
            val fusedClient = LocationServices.getFusedLocationProviderClient(context)
            if (ContextCompat.checkSelfPermission(context, Manifest.permission.ACCESS_FINE_LOCATION) == PackageManager.PERMISSION_GRANTED) {
                fusedClient.lastLocation.addOnSuccessListener { loc ->
                    if (loc != null) viewModel.setLocation(loc.latitude, loc.longitude)
                }
            }
        }
    }

    LaunchedEffect(Unit) {
        if (ContextCompat.checkSelfPermission(context, Manifest.permission.ACCESS_FINE_LOCATION) != PackageManager.PERMISSION_GRANTED) {
            locationPermission.launch(Manifest.permission.ACCESS_FINE_LOCATION)
        }
    }

    Scaffold(
        containerColor = MaterialTheme.colorScheme.background,
        topBar = {
            TopAppBar(
                title = { Text("Check In", color = Gold) },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back", tint = TextPrimary)
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = MaterialTheme.colorScheme.surfaceVariant),
            )
        },
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .padding(SpacingXL),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center,
        ) {
            if (state.success) {
                Icon(
                    Icons.Default.CheckCircle,
                    contentDescription = null,
                    tint = NeonGreen,
                    modifier = Modifier.size(80.dp),
                )
                Spacer(Modifier.height(SpacingL))
                Text("Check-in Successful!", color = NeonGreen, fontSize = 20.sp, fontWeight = FontWeight.Bold)
                Spacer(Modifier.height(SpacingL))
                GoldButton("DONE", onClick = onBack, modifier = Modifier.fillMaxWidth())
            } else {
                // Selfie card
                ArcGlowCard(
                    modifier = Modifier.fillMaxWidth(),
                    glowColor = if (state.photoPath != null) NeonGreen else ArcBlue,
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            if (state.photoPath != null) Icons.Default.CheckCircle else Icons.Default.CameraAlt,
                            contentDescription = null,
                            tint = if (state.photoPath != null) NeonGreen else TextSecondary,
                            modifier = Modifier.size(IconSizeXL),
                        )
                        Spacer(Modifier.width(SpacingM))
                        Column {
                            Text(
                                if (state.photoPath != null) "Selfie captured" else "Take a selfie",
                                color = TextPrimary,
                                fontSize = 16.sp,
                                fontWeight = FontWeight.Medium,
                            )
                            Text("Required for attendance", color = TextSecondary, fontSize = 12.sp)
                        }
                    }
                }

                Spacer(Modifier.height(SpacingM))

                OutlinedButton(
                    onClick = {
                        if (ContextCompat.checkSelfPermission(context, Manifest.permission.CAMERA) == PackageManager.PERMISSION_GRANTED) {
                            cameraLauncher.launch(null)
                        } else {
                            cameraPermissionLauncher.launch(Manifest.permission.CAMERA)
                        }
                    },
                    modifier = Modifier.fillMaxWidth().heightIn(min = MinTouchTarget),
                    colors = ButtonDefaults.outlinedButtonColors(contentColor = ArcBlue),
                    shape = androidx.compose.foundation.shape.RoundedCornerShape(RadiusSmall),
                ) {
                    Icon(Icons.Default.CameraAlt, contentDescription = null, modifier = Modifier.size(IconSizeS))
                    Spacer(Modifier.width(SpacingS))
                    Text(if (state.photoPath != null) "RETAKE SELFIE" else "TAKE SELFIE", fontWeight = FontWeight.SemiBold)
                }

                Spacer(Modifier.height(SpacingL))

                // Location card
                ArcGlowCard(
                    modifier = Modifier.fillMaxWidth(),
                    glowColor = if (state.lat != null) NeonGreen else HotRed,
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            if (state.lat != null) Icons.Default.LocationOn else Icons.Default.LocationOff,
                            contentDescription = null,
                            tint = if (state.lat != null) NeonGreen else HotRed,
                            modifier = Modifier.size(IconSizeL),
                        )
                        Spacer(Modifier.width(SpacingM))
                        Text(
                            if (state.lat != null) "Location: ${String.format("%.4f", state.lat)}, ${String.format("%.4f", state.lng)}"
                            else "Getting location...",
                            color = TextSecondary,
                            fontSize = 13.sp,
                        )
                    }
                }

                Spacer(Modifier.height(SpacingXL))

                state.error?.let {
                    ErrorCard(message = it, modifier = Modifier.fillMaxWidth())
                    Spacer(Modifier.height(SpacingM))
                }

                if (state.isSubmitting) {
                    ArcReactorSpinner(size = 40.dp)
                } else {
                    GoldButton(
                        "CHECK IN",
                        onClick = { viewModel.submit() },
                        modifier = Modifier.fillMaxWidth(),
                        enabled = state.photoPath != null && state.lat != null,
                    )
                }
            }
        }
    }
}
