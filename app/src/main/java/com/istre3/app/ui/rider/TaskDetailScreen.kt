package com.istre3.app.ui.rider

import android.Manifest
import android.content.Intent
import android.content.pm.PackageManager
import android.graphics.Bitmap
import android.graphics.ImageDecoder
import android.net.Uri
import android.os.Build
import android.provider.MediaStore
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.CameraAlt
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Image
import androidx.compose.material.icons.filled.Navigation
import androidx.compose.material.icons.filled.Phone
import androidx.compose.material.icons.filled.QrCodeScanner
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
import com.istre3.app.domain.model.AssignmentStatus
import com.istre3.app.domain.model.AssignmentType
import com.istre3.app.ui.theme.*
import java.io.File
import java.io.FileOutputStream

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun TaskDetailScreen(
    taskId: String,
    scannedQr: String? = null,
    onBack: () -> Unit,
    onScanQr: () -> Unit,
    onScanQrOnly: () -> Unit = onScanQr,
    viewModel: TaskDetailViewModel = hiltViewModel(),
) {
    val state by viewModel.state.collectAsState()

    // Pass scanned QR from navigation back to ViewModel
    LaunchedEffect(scannedQr) {
        if (scannedQr != null) {
            viewModel.setScannedQr(scannedQr)
        }
    }
    val context = LocalContext.current

    // Helper to save a bitmap to local storage and set as photo
    fun saveBitmapAsPhoto(bitmap: Bitmap) {
        try {
            val photosDir = File(context.filesDir, "photos").apply { mkdirs() }
            val file = File(photosDir, "task_${taskId}_${System.currentTimeMillis()}.jpg")
            FileOutputStream(file).use { out ->
                bitmap.compress(Bitmap.CompressFormat.JPEG, 80, out)
            }
            viewModel.setPhotoPath(file.absolutePath)
        } catch (_: Exception) { }
    }

    // Camera launcher — returns a thumbnail bitmap
    val cameraLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.TakePicturePreview(),
    ) { bitmap: Bitmap? ->
        if (bitmap != null) saveBitmapAsPhoto(bitmap)
    }

    val cameraPermissionLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.RequestPermission(),
    ) { granted -> if (granted) cameraLauncher.launch(null) }

    // Gallery launcher — picks an image from gallery
    val galleryLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.GetContent(),
    ) { uri: Uri? ->
        if (uri != null) {
            try {
                val bitmap = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.P) {
                    ImageDecoder.decodeBitmap(ImageDecoder.createSource(context.contentResolver, uri))
                } else {
                    @Suppress("DEPRECATION")
                    MediaStore.Images.Media.getBitmap(context.contentResolver, uri)
                }
                saveBitmapAsPhoto(bitmap)
            } catch (_: Exception) { }
        }
    }

    Scaffold(
        containerColor = MaterialTheme.colorScheme.background,
        topBar = {
            TopAppBar(
                title = { Text("Task Detail", color = Gold) },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back", tint = TextPrimary)
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = MaterialTheme.colorScheme.surfaceVariant),
            )
        },
    ) { padding ->
        Box(Modifier.fillMaxSize().padding(padding)) {
            when {
                state.isLoading -> {
                    ArcLoadingOverlay()
                }
                state.task == null -> {
                    Column(
                        modifier = Modifier.fillMaxSize().padding(SpacingL),
                        verticalArrangement = Arrangement.Center,
                    ) {
                        ErrorCard(
                            message = state.error ?: "Task not found",
                            onRetry = { viewModel.loadTask() },
                        )
                    }
                }
                else -> {
                    val task = state.task!!
                    val consumer = task.order?.consumer
                    val phone = consumer?.phone?.takeIf { it.isNotBlank() }
                    val lat = consumer?.lat
                    val lng = consumer?.lng

                    Column(
                        modifier = Modifier
                            .fillMaxSize()
                            .verticalScroll(rememberScrollState())
                            .padding(SpacingL),
                    ) {
                        // Status + Type badges
                        Row(horizontalArrangement = Arrangement.spacedBy(SpacingS)) {
                            StatusBadge(
                                text = task.type.name,
                                color = if (task.type == AssignmentType.PICKUP) ArcBlue else Gold,
                            )
                            StatusBadge(
                                text = task.status.name.replace("_", " "),
                                color = when (task.status) {
                                    AssignmentStatus.COMPLETED -> NeonGreen
                                    AssignmentStatus.FAILED, AssignmentStatus.CANCELLED -> HotRed
                                    else -> AmberGlow
                                },
                            )
                        }

                        Spacer(Modifier.height(SpacingXL))

                        // Consumer info
                        ArcGlowCard(Modifier.fillMaxWidth()) {
                            SectionTitle("Customer", color = Gold)
                            Spacer(Modifier.height(SpacingS))
                            Text(
                                consumer?.name?.takeIf { it.isNotBlank() } ?: "Unknown customer",
                                color = TextPrimary,
                                fontSize = 18.sp,
                                fontWeight = FontWeight.Medium,
                            )
                            Text(
                                consumer?.address?.takeIf { it.isNotBlank() } ?: "No address provided",
                                color = TextSecondary,
                                fontSize = 14.sp,
                            )
                            Spacer(Modifier.height(SpacingS))
                            Text(
                                "${task.order?.itemCount ?: 0} items",
                                color = ArcBlue,
                                fontSize = 13.sp,
                                fontWeight = FontWeight.Medium,
                            )

                            if (phone != null || (lat != null && lng != null)) {
                                Spacer(Modifier.height(SpacingM))
                                Row(horizontalArrangement = Arrangement.spacedBy(SpacingM)) {
                                    if (phone != null) {
                                        OutlinedButton(
                                            onClick = {
                                                context.startActivity(Intent(Intent.ACTION_DIAL, Uri.parse("tel:$phone")))
                                            },
                                            modifier = Modifier.weight(1f).heightIn(min = MinTouchTarget),
                                            colors = ButtonDefaults.outlinedButtonColors(contentColor = ArcBlue),
                                            shape = RoundedCornerShape(RadiusSmall),
                                        ) {
                                            Icon(Icons.Default.Phone, contentDescription = null, modifier = Modifier.size(IconSizeS))
                                            Spacer(Modifier.width(SpacingXS))
                                            Text("Call", fontSize = 13.sp)
                                        }
                                    }
                                    if (lat != null && lng != null) {
                                        OutlinedButton(
                                            onClick = {
                                                val uri = Uri.parse("google.navigation:q=$lat,$lng")
                                                val intent = Intent(Intent.ACTION_VIEW, uri).apply {
                                                    setPackage("com.google.android.apps.maps")
                                                }
                                                context.startActivity(intent)
                                            },
                                            modifier = Modifier.weight(1f).heightIn(min = MinTouchTarget),
                                            colors = ButtonDefaults.outlinedButtonColors(contentColor = Gold),
                                            shape = RoundedCornerShape(RadiusSmall),
                                        ) {
                                            Icon(Icons.Default.Navigation, contentDescription = null, modifier = Modifier.size(IconSizeS))
                                            Spacer(Modifier.width(SpacingXS))
                                            Text("Navigate", fontSize = 13.sp)
                                        }
                                    }
                                }
                            }
                        }

                        Spacer(Modifier.height(SpacingL))

                        // QR scan status
                        state.scannedQr?.let { qr ->
                            ArcGlowCard(Modifier.fillMaxWidth(), glowColor = NeonGreen) {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Icon(Icons.Default.CheckCircle, contentDescription = null, tint = NeonGreen, modifier = Modifier.size(IconSizeM))
                                    Spacer(Modifier.width(SpacingS))
                                    Text("Bag scanned: $qr", color = NeonGreen, fontSize = 13.sp)
                                }
                            }
                            Spacer(Modifier.height(SpacingL))
                        }

                        // Photo status
                        state.photoPath?.let {
                            ArcGlowCard(Modifier.fillMaxWidth(), glowColor = NeonGreen) {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Icon(Icons.Default.CameraAlt, contentDescription = null, tint = NeonGreen, modifier = Modifier.size(IconSizeM))
                                    Spacer(Modifier.width(SpacingS))
                                    Text("Photo captured", color = NeonGreen, fontSize = 13.sp)
                                }
                            }
                            Spacer(Modifier.height(SpacingL))
                        }

                        // Error
                        state.error?.let { err ->
                            ErrorCard(message = err, modifier = Modifier.fillMaxWidth())
                            Spacer(Modifier.height(SpacingM))
                        }

                        // Action buttons
                        if (!state.isActing) {
                            when (task.status) {
                                AssignmentStatus.ASSIGNED -> {
                                    GoldButton("ACCEPT", onClick = { viewModel.accept() }, modifier = Modifier.fillMaxWidth())
                                    Spacer(Modifier.height(SpacingS))
                                    OutlinedButton(
                                        onClick = { viewModel.reject(null) },
                                        modifier = Modifier.fillMaxWidth().heightIn(min = MinTouchTarget),
                                        colors = ButtonDefaults.outlinedButtonColors(contentColor = HotRed),
                                        shape = RoundedCornerShape(RadiusSmall),
                                    ) { Text("REJECT", fontWeight = FontWeight.SemiBold) }
                                }
                                AssignmentStatus.ACCEPTED -> {
                                    GoldButton("EN ROUTE", onClick = { viewModel.updateStatus(AssignmentStatus.EN_ROUTE) }, modifier = Modifier.fillMaxWidth())
                                }
                                AssignmentStatus.EN_ROUTE -> {
                                    GoldButton("ARRIVED", onClick = { viewModel.updateStatus(AssignmentStatus.ARRIVED) }, modifier = Modifier.fillMaxWidth())
                                }
                                AssignmentStatus.ARRIVED -> {
                                    val isPickup = task.type == AssignmentType.PICKUP
                                    // Bag scan — only required for pickup
                                    if (isPickup && state.scannedQr == null) {
                                        OutlinedButton(
                                            onClick = onScanQr,
                                            modifier = Modifier.fillMaxWidth().heightIn(min = MinTouchTarget),
                                            colors = ButtonDefaults.outlinedButtonColors(contentColor = ArcBlue),
                                            shape = RoundedCornerShape(RadiusSmall),
                                        ) {
                                            Icon(Icons.Default.QrCodeScanner, contentDescription = null, modifier = Modifier.size(IconSizeM))
                                            Spacer(Modifier.width(SpacingS))
                                            Text("SCAN BAG QR", fontWeight = FontWeight.SemiBold)
                                        }
                                        Spacer(Modifier.height(SpacingS))
                                    }
                                    // Photo capture — camera or gallery (required for both pickup and delivery)
                                    if (state.photoPath == null) {
                                        Row(
                                            modifier = Modifier.fillMaxWidth(),
                                            horizontalArrangement = Arrangement.spacedBy(SpacingS),
                                        ) {
                                            OutlinedButton(
                                                onClick = {
                                                    if (ContextCompat.checkSelfPermission(context, Manifest.permission.CAMERA) == PackageManager.PERMISSION_GRANTED) {
                                                        cameraLauncher.launch(null)
                                                    } else {
                                                        cameraPermissionLauncher.launch(Manifest.permission.CAMERA)
                                                    }
                                                },
                                                modifier = Modifier.weight(1f).heightIn(min = MinTouchTarget),
                                                colors = ButtonDefaults.outlinedButtonColors(contentColor = ArcBlue),
                                                shape = RoundedCornerShape(RadiusSmall),
                                            ) {
                                                Icon(Icons.Default.CameraAlt, contentDescription = null, modifier = Modifier.size(IconSizeM))
                                                Spacer(Modifier.width(SpacingXS))
                                                Text(
                                                    if (isPickup) "CAMERA" else "DELIVERY PHOTO",
                                                    fontWeight = FontWeight.SemiBold,
                                                    fontSize = 13.sp,
                                                )
                                            }
                                            OutlinedButton(
                                                onClick = { galleryLauncher.launch("image/*") },
                                                modifier = Modifier.weight(1f).heightIn(min = MinTouchTarget),
                                                colors = ButtonDefaults.outlinedButtonColors(contentColor = Gold),
                                                shape = RoundedCornerShape(RadiusSmall),
                                            ) {
                                                Icon(Icons.Default.Image, contentDescription = null, modifier = Modifier.size(IconSizeM))
                                                Spacer(Modifier.width(SpacingXS))
                                                Text("GALLERY", fontWeight = FontWeight.SemiBold, fontSize = 13.sp)
                                            }
                                        }
                                        Spacer(Modifier.height(SpacingS))
                                    }
                                    GoldButton(
                                        if (isPickup) "COMPLETE" else "COMPLETE DELIVERY",
                                        onClick = { viewModel.updateStatus(AssignmentStatus.COMPLETED) },
                                        modifier = Modifier.fillMaxWidth(),
                                    )
                                }
                                AssignmentStatus.COMPLETED -> {
                                    // Pickup completed — show "DROP AT HUB" if order needs hub drop
                                    if (task.type == AssignmentType.PICKUP) {
                                        ArcGlowCard(modifier = Modifier.fillMaxWidth()) {
                                            Column(modifier = Modifier.padding(SpacingM)) {
                                                Text("Pickup Complete", color = NeonGreen, fontWeight = FontWeight.Bold)
                                                Spacer(Modifier.height(SpacingXS))
                                                Text("Scan bag QR at hub to drop off", color = TextSecondary, fontSize = 13.sp)
                                            }
                                        }
                                        Spacer(Modifier.height(SpacingM))
                                        var hubDropQr by remember { mutableStateOf("") }
                                        OutlinedTextField(
                                            value = hubDropQr,
                                            onValueChange = { hubDropQr = it.uppercase() },
                                            label = { Text("Bag QR Code") },
                                            placeholder = { Text("e.g. BAG-TEST-002") },
                                            modifier = Modifier.fillMaxWidth(),
                                            singleLine = true,
                                            colors = OutlinedTextFieldDefaults.colors(
                                                focusedBorderColor = ArcBlue,
                                                unfocusedBorderColor = Gunmetal,
                                                focusedLabelColor = ArcBlue,
                                                cursorColor = ArcBlue,
                                                focusedTextColor = TextPrimary,
                                                unfocusedTextColor = TextPrimary,
                                            ),
                                        )
                                        Spacer(Modifier.height(SpacingS))
                                        GoldButton(
                                            "DROP AT HUB",
                                            onClick = { if (hubDropQr.isNotBlank()) viewModel.hubDrop(hubDropQr.trim()) },
                                            modifier = Modifier.fillMaxWidth(),
                                            enabled = hubDropQr.isNotBlank(),
                                        )
                                    }
                                }
                                else -> { /* No actions for FAILED, CANCELLED */ }
                            }
                        } else {
                            Box(Modifier.fillMaxWidth(), contentAlignment = Alignment.Center) {
                                ArcReactorSpinner(size = 40.dp)
                            }
                        }
                    }
                }
            }
        }
    }
}
