package com.istre3.app.ui.common

import android.Manifest
import android.content.pm.PackageManager
import android.graphics.Bitmap
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CameraAlt
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Image
import androidx.compose.material.icons.filled.Person
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.content.ContextCompat
import androidx.hilt.navigation.compose.hiltViewModel
import com.google.android.gms.location.LocationServices
import com.istre3.app.ui.theme.*
import java.io.File
import java.io.FileOutputStream

@Composable
fun DailyCheckInScreen(
    onCheckInComplete: (role: String) -> Unit,
    viewModel: DailyCheckInViewModel = hiltViewModel(),
) {
    val state by viewModel.state.collectAsState()
    val context = LocalContext.current
    var capturedBitmap by remember { mutableStateOf<Bitmap?>(null) }

    // Navigate on success
    LaunchedEffect(state.success) {
        if (state.success) {
            onCheckInComplete(state.userRole?.name ?: "RIDER")
        }
    }

    // Camera launcher -- returns a thumbnail bitmap
    val cameraLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.TakePicturePreview(),
    ) { bitmap: Bitmap? ->
        if (bitmap != null) {
            capturedBitmap = bitmap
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

    // Gallery launcher (for testing)
    val galleryLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.GetContent(),
    ) { uri ->
        if (uri != null) {
            try {
                val photosDir = File(context.filesDir, "photos").apply { mkdirs() }
                val file = File(photosDir, "checkin_${System.currentTimeMillis()}.jpg")
                context.contentResolver.openInputStream(uri)?.use { input ->
                    FileOutputStream(file).use { output ->
                        input.copyTo(output)
                    }
                }
                capturedBitmap = null // gallery won't have a bitmap preview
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

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background),
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(SpacingXL),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center,
        ) {
            // Arc reactor spinner as branding
            ArcReactorSpinner(size = 48.dp)

            Spacer(Modifier.height(SpacingL))

            Text(
                "Daily Check-in",
                color = Gold,
                fontSize = 24.sp,
                fontWeight = FontWeight.Bold,
            )

            Spacer(Modifier.height(SpacingS))

            Text(
                "IDENTITY VERIFICATION PROTOCOL",
                color = ArcBlue,
                fontSize = 11.sp,
                letterSpacing = 2.sp,
            )

            Spacer(Modifier.height(SpacingXXL))

            // Selfie preview area
            Box(
                modifier = Modifier
                    .size(180.dp)
                    .clip(CircleShape)
                    .background(DarkPanel)
                    .border(
                        width = 2.dp,
                        color = if (state.photoPath != null) NeonGreen else ArcBlue.copy(alpha = 0.4f),
                        shape = CircleShape,
                    ),
                contentAlignment = Alignment.Center,
            ) {
                if (capturedBitmap != null) {
                    Image(
                        bitmap = capturedBitmap!!.asImageBitmap(),
                        contentDescription = "Selfie preview",
                        modifier = Modifier.fillMaxSize().clip(CircleShape),
                        contentScale = ContentScale.Crop,
                    )
                } else if (state.photoPath != null) {
                    // Photo selected from gallery (no bitmap preview available)
                    Icon(
                        Icons.Default.CheckCircle,
                        contentDescription = null,
                        tint = NeonGreen,
                        modifier = Modifier.size(64.dp),
                    )
                } else {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Icon(
                            Icons.Default.Person,
                            contentDescription = null,
                            tint = TextTertiary,
                            modifier = Modifier.size(64.dp),
                        )
                        Spacer(Modifier.height(SpacingS))
                        Text(
                            "Take a selfie",
                            color = TextSecondary,
                            fontSize = 12.sp,
                        )
                    }
                }
            }

            Spacer(Modifier.height(SpacingXL))

            // Camera button
            OutlinedButton(
                onClick = {
                    if (ContextCompat.checkSelfPermission(context, Manifest.permission.CAMERA) == PackageManager.PERMISSION_GRANTED) {
                        cameraLauncher.launch(null)
                    } else {
                        cameraPermissionLauncher.launch(Manifest.permission.CAMERA)
                    }
                },
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(min = MinTouchTarget),
                colors = ButtonDefaults.outlinedButtonColors(contentColor = ArcBlue),
                shape = RoundedCornerShape(RadiusSmall),
            ) {
                Icon(Icons.Default.CameraAlt, contentDescription = null, modifier = Modifier.size(IconSizeM))
                Spacer(Modifier.width(SpacingS))
                Text(
                    if (state.photoPath != null) "RETAKE SELFIE" else "TAKE SELFIE",
                    fontWeight = FontWeight.SemiBold,
                )
            }

            Spacer(Modifier.height(SpacingS))

            // Gallery button (for testing)
            OutlinedButton(
                onClick = { galleryLauncher.launch("image/*") },
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(min = MinTouchTarget),
                colors = ButtonDefaults.outlinedButtonColors(contentColor = TextSecondary),
                shape = RoundedCornerShape(RadiusSmall),
            ) {
                Icon(Icons.Default.Image, contentDescription = null, modifier = Modifier.size(IconSizeM))
                Spacer(Modifier.width(SpacingS))
                Text("GALLERY (TESTING)", fontWeight = FontWeight.SemiBold)
            }

            Spacer(Modifier.height(SpacingXL))

            // Error
            state.error?.let {
                ErrorCard(message = it, modifier = Modifier.fillMaxWidth())
                Spacer(Modifier.height(SpacingM))
            }

            // Check In button
            if (state.isSubmitting) {
                ArcReactorSpinner(size = 40.dp)
                Spacer(Modifier.height(SpacingS))
                Text("Verifying identity...", color = ArcBlue, fontSize = 12.sp)
            } else {
                GoldButton(
                    text = "CHECK IN",
                    onClick = { viewModel.submit() },
                    modifier = Modifier.fillMaxWidth(),
                    enabled = state.photoPath != null,
                )
            }

            Spacer(Modifier.height(SpacingL))

            Text(
                "Mandatory daily attendance.\nSelfie verifies your identity.",
                color = TextTertiary,
                fontSize = 11.sp,
                textAlign = TextAlign.Center,
            )
        }
    }
}
