package com.istre3.app.ui.rider

import android.Manifest
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.net.Uri
import android.provider.Settings
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.camera.core.CameraSelector
import androidx.camera.core.ImageAnalysis
import androidx.camera.core.Preview
import androidx.camera.lifecycle.ProcessCameraProvider
import androidx.camera.view.PreviewView
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.CameraAlt
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.core.content.ContextCompat
import androidx.hilt.navigation.compose.hiltViewModel
import com.google.mlkit.vision.barcode.BarcodeScanning
import com.google.mlkit.vision.common.InputImage
import com.istre3.app.ui.theme.*
import java.util.concurrent.Executors

private fun hasCameraPermission(context: Context): Boolean =
    ContextCompat.checkSelfPermission(context, Manifest.permission.CAMERA) == PackageManager.PERMISSION_GRANTED

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ScannerScreen(
    onBack: () -> Unit,
    onQrScanned: ((String) -> Unit)? = null,
    viewModel: ScannerViewModel = hiltViewModel(),
) {
    val state by viewModel.state.collectAsState()
    val context = LocalContext.current

    var hasPermission by remember { mutableStateOf(hasCameraPermission(context)) }
    var permissionDenied by remember { mutableStateOf(false) }

    val permissionLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.RequestPermission(),
    ) { granted ->
        hasPermission = granted
        permissionDenied = !granted
    }

    LaunchedEffect(Unit) {
        if (!hasPermission) permissionLauncher.launch(Manifest.permission.CAMERA)
    }

    Scaffold(
        containerColor = MaterialTheme.colorScheme.background,
        topBar = {
            TopAppBar(
                title = { Text("Scan QR Code", color = ArcBlue) },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back", tint = TextPrimary)
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = MaterialTheme.colorScheme.surfaceVariant),
            )
        },
    ) { padding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding),
        ) {
            when {
                !hasPermission && !permissionDenied -> {
                    // Initial state — permission being requested
                    Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                        ArcReactorSpinner(size = 48.dp)
                    }
                }
                permissionDenied -> {
                    // Permission denied — show recovery UI
                    Column(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(SpacingXL),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.Center,
                    ) {
                        Icon(
                            Icons.Default.CameraAlt,
                            contentDescription = null,
                            tint = HotRed,
                            modifier = Modifier.size(64.dp),
                        )
                        Spacer(Modifier.height(SpacingL))
                        Text(
                            "Camera permission required",
                            color = TextPrimary,
                            fontSize = 18.sp,
                            fontWeight = FontWeight.SemiBold,
                        )
                        Spacer(Modifier.height(SpacingS))
                        Text(
                            "We need camera access to scan QR codes on bags.",
                            color = TextSecondary,
                            fontSize = 13.sp,
                        )
                        Spacer(Modifier.height(SpacingXL))
                        GoldButton(
                            "GRANT PERMISSION",
                            onClick = {
                                permissionLauncher.launch(Manifest.permission.CAMERA)
                            },
                            modifier = Modifier.fillMaxWidth(),
                        )
                        Spacer(Modifier.height(SpacingS))
                        OutlinedButton(
                            onClick = {
                                val intent = Intent(Settings.ACTION_APPLICATION_DETAILS_SETTINGS).apply {
                                    data = Uri.fromParts("package", context.packageName, null)
                                }
                                context.startActivity(intent)
                            },
                            modifier = Modifier.fillMaxWidth().heightIn(min = MinTouchTarget),
                            colors = ButtonDefaults.outlinedButtonColors(contentColor = ArcBlue),
                            shape = RoundedCornerShape(RadiusSmall),
                        ) {
                            Text("OPEN SETTINGS", fontWeight = FontWeight.SemiBold)
                        }
                    }
                }
                else -> {
                    // Has permission — show camera
                    CameraPreview(onBarcodeDetected = viewModel::onBarcodeDetected)
                    ScanFrameOverlay()
                    // Manual QR entry — for emulator/testing
                    if (state.scannedCode == null) {
                        ManualQrEntry(onSubmit = viewModel::onBarcodeDetected)
                    }
                    if (state.scannedCode != null) {
                        ScanResultOverlay(
                            code = state.scannedCode!!,
                            bagInfo = state.bagInfo,
                            error = state.error,
                            onDone = {
                                if (state.bagInfo != null && onQrScanned != null) {
                                    onQrScanned(state.scannedCode!!)
                                } else {
                                    onBack()
                                }
                            },
                            onScanAgain = { viewModel.reset() },
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun CameraPreview(onBarcodeDetected: (String) -> Unit) {
    val context = LocalContext.current
    val lifecycleOwner = LocalLifecycleOwner.current

    AndroidView(
        factory = { ctx ->
            val previewView = PreviewView(ctx)
            val cameraProviderFuture = ProcessCameraProvider.getInstance(ctx)
            cameraProviderFuture.addListener({
                val cameraProvider = cameraProviderFuture.get()
                val preview = Preview.Builder().build().also {
                    it.surfaceProvider = previewView.surfaceProvider
                }
                val analyzer = ImageAnalysis.Builder()
                    .setBackpressureStrategy(ImageAnalysis.STRATEGY_KEEP_ONLY_LATEST)
                    .build()
                    .also { analysis ->
                        analysis.setAnalyzer(Executors.newSingleThreadExecutor()) { imageProxy ->
                            @Suppress("UnsafeOptInUsageError")
                            val mediaImage = imageProxy.image
                            if (mediaImage != null) {
                                val image = InputImage.fromMediaImage(mediaImage, imageProxy.imageInfo.rotationDegrees)
                                val scanner = BarcodeScanning.getClient()
                                scanner.process(image)
                                    .addOnSuccessListener { barcodes ->
                                        barcodes.firstOrNull()?.rawValue?.let { code ->
                                            onBarcodeDetected(code)
                                        }
                                    }
                                    .addOnCompleteListener { imageProxy.close() }
                            } else {
                                imageProxy.close()
                            }
                        }
                    }
                try {
                    cameraProvider.unbindAll()
                    cameraProvider.bindToLifecycle(
                        lifecycleOwner,
                        CameraSelector.DEFAULT_BACK_CAMERA,
                        preview,
                        analyzer,
                    )
                } catch (_: Exception) { }
            }, ContextCompat.getMainExecutor(ctx))
            previewView
        },
        modifier = Modifier.fillMaxSize(),
    )
}

@Composable
private fun ScanFrameOverlay() {
    BoxWithConstraints(
        modifier = Modifier.fillMaxSize(),
        contentAlignment = Alignment.Center,
    ) {
        // Adaptive sizing — 70% of shortest edge, capped
        val frameSize = (minOf(maxWidth.value, maxHeight.value) * 0.7f).coerceIn(200f, 320f).dp
        Box(
            modifier = Modifier
                .size(frameSize)
                .border(2.dp, ArcBlue.copy(alpha = 0.6f), RoundedCornerShape(RadiusMedium)),
        )
    }
}

@Composable
private fun BoxScope.ManualQrEntry(onSubmit: (String) -> Unit) {
    var qrText by remember { mutableStateOf("") }

    Box(
        modifier = Modifier
            .fillMaxWidth()
            .align(Alignment.BottomCenter)
            .background(Gunmetal.copy(alpha = 0.95f))
            .padding(SpacingL),
    ) {
        Column {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(
                    Icons.Default.Edit,
                    contentDescription = null,
                    tint = ArcBlue,
                    modifier = Modifier.size(IconSizeM),
                )
                Spacer(Modifier.width(SpacingS))
                Text("Manual Entry", color = TextSecondary, fontSize = 12.sp)
            }
            Spacer(Modifier.height(SpacingS))
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(SpacingS),
            ) {
                OutlinedTextField(
                    value = qrText,
                    onValueChange = { qrText = it },
                    placeholder = { Text("e.g. BAG-NOI62-001", color = TextTertiary) },
                    singleLine = true,
                    modifier = Modifier.weight(1f),
                    shape = RoundedCornerShape(RadiusSmall),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = ArcBlue,
                        unfocusedBorderColor = BorderDefault,
                        cursorColor = ArcBlue,
                        focusedTextColor = TextPrimary,
                        unfocusedTextColor = TextPrimary,
                    ),
                )
                GoldButton(
                    text = "SUBMIT",
                    onClick = {
                        val trimmed = qrText.trim()
                        if (trimmed.isNotEmpty()) {
                            onSubmit(trimmed)
                        }
                    },
                    enabled = qrText.isNotBlank(),
                )
            }
        }
    }
}

@Composable
private fun BoxScope.ScanResultOverlay(
    code: String,
    bagInfo: String?,
    error: String?,
    onDone: () -> Unit,
    onScanAgain: () -> Unit,
) {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .align(Alignment.BottomCenter)
            .background(Gunmetal.copy(alpha = 0.95f))
            .padding(SpacingXL),
    ) {
        Column {
            Text("Scanned", color = TextSecondary, fontSize = 12.sp)
            Spacer(Modifier.height(SpacingXS))
            Text(code, color = ArcBlue, fontSize = 16.sp, fontWeight = FontWeight.SemiBold)
            if (bagInfo != null) {
                Spacer(Modifier.height(SpacingXS))
                Text(bagInfo, color = NeonGreen, fontSize = 14.sp)
            }
            if (error != null) {
                Spacer(Modifier.height(SpacingXS))
                Text(error, color = HotRed, fontSize = 14.sp)
            }
            Spacer(Modifier.height(SpacingM))
            Row(horizontalArrangement = Arrangement.spacedBy(SpacingM)) {
                GoldButton("DONE", onClick = onDone, modifier = Modifier.weight(1f))
                OutlinedButton(
                    onClick = onScanAgain,
                    modifier = Modifier.weight(1f).heightIn(min = MinTouchTarget),
                    colors = ButtonDefaults.outlinedButtonColors(contentColor = ArcBlue),
                    shape = RoundedCornerShape(RadiusSmall),
                ) { Text("SCAN AGAIN") }
            }
        }
    }
}
