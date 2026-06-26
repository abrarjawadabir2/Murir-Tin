package com.example.ui

import android.Manifest
import android.content.Context
import android.widget.Toast
import androidx.camera.core.CameraSelector
import androidx.camera.core.ImageAnalysis
import androidx.camera.core.Preview
import androidx.camera.lifecycle.ProcessCameraProvider
import androidx.camera.view.PreviewView
import androidx.compose.animation.*
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalLifecycleOwner
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.core.content.ContextCompat
import com.example.viewmodel.AppViewModel
import com.google.accompanist.permissions.ExperimentalPermissionsApi
import com.google.accompanist.permissions.isGranted
import com.google.accompanist.permissions.rememberPermissionState
import com.google.accompanist.permissions.shouldShowRationale
import java.util.concurrent.ExecutorService
import java.util.concurrent.Executors

@OptIn(ExperimentalPermissionsApi::class)
@Composable
fun CameraQrScanner(
    viewModel: AppViewModel,
    onBack: () -> Unit
) {
    val context = LocalContext.current
    val cameraPermissionState = rememberPermissionState(Manifest.permission.CAMERA)

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .padding(16.dp)
    ) {
        // Custom Top Bar Header
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically
        ) {
            IconButton(
                onClick = onBack,
                modifier = Modifier.testTag("camera_back_button")
            ) {
                Icon(
                    imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                    contentDescription = "Back",
                    tint = MaterialTheme.colorScheme.onBackground
                )
            }
            Spacer(modifier = Modifier.width(8.dp))
            Column {
                Text(
                    text = "QR Ticket Scanner",
                    fontSize = 20.sp,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onBackground
                )
                Text(
                    text = "Validate MurirTin smart passenger boardings",
                    fontSize = 12.sp,
                    color = MaterialTheme.colorScheme.onBackground.copy(alpha = 0.6f)
                )
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        if (cameraPermissionState.status.isGranted) {
            // Camera permission is granted, load the real CameraX view and custom layout
            ScannerActiveView(viewModel = viewModel)
        } else {
            // Camera permission not granted, show rationale and request button
            ScannerPermissionRequiredView(
                shouldShowRationale = cameraPermissionState.status.shouldShowRationale,
                onRequestPermission = { cameraPermissionState.launchPermissionRequest() },
                modifier = Modifier.weight(1f)
            )
        }
    }
}

@Composable
fun ScannerPermissionRequiredView(
    shouldShowRationale: Boolean,
    onRequestPermission: () -> Unit,
    modifier: Modifier = Modifier
) {
    Box(
        modifier = modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(24.dp))
            .background(MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f))
            .border(2.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.2f), RoundedCornerShape(24.dp))
            .padding(24.dp),
        contentAlignment = Alignment.Center
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center,
            modifier = Modifier.fillMaxWidth()
        ) {
            Box(
                modifier = Modifier
                    .size(80.dp)
                    .clip(RoundedCornerShape(20.dp))
                    .background(MaterialTheme.colorScheme.primaryContainer),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.Default.CameraAlt,
                    contentDescription = "Camera Icon",
                    tint = MaterialTheme.colorScheme.onPrimaryContainer,
                    modifier = Modifier.size(40.dp)
                )
            }

            Spacer(modifier = Modifier.height(24.dp))

            Text(
                text = "Camera Access Required",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )

            Spacer(modifier = Modifier.height(8.dp))

            Text(
                text = if (shouldShowRationale) {
                    "MurirTin needs real-time camera stream access to instantly identify and validate secure ticket QR codes. Please approve the permission to proceed."
                } else {
                    "Allow camera permission to enable high-speed digital ticket validation. You can also scan tickets manually using the validation controls."
                },
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.8f),
                textAlign = TextAlign.Center,
                modifier = Modifier.padding(horizontal = 16.dp)
            )

            Spacer(modifier = Modifier.height(32.dp))

            Button(
                onClick = onRequestPermission,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(50.dp)
                    .testTag("request_camera_permission_button"),
                colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.primary)
            ) {
                Icon(Icons.Default.VpnKey, contentDescription = null)
                Spacer(modifier = Modifier.width(8.dp))
                Text("Grant Camera Permission", fontWeight = FontWeight.Bold)
            }
        }
    }
}

@Composable
fun ScannerActiveView(viewModel: AppViewModel) {
    val context = LocalContext.current
    val lifecycleOwner = LocalLifecycleOwner.current
    val tktHistory by viewModel.ticketsHistory.collectAsState()

    var scanResultText by remember { mutableStateOf("Ready to scan MurirTin tickets...") }
    var resultSuccess by remember { mutableStateOf<Boolean?>(null) }
    var manualToken by remember { mutableStateOf("") }
    var laserYOffset by remember { mutableStateOf(0.1f) }

    // Start a simple animation driver for the scan laser
    LaunchedEffect(Unit) {
        while (true) {
            kotlinx.coroutines.delay(50)
            laserYOffset += 0.02f
            if (laserYOffset > 0.9f) {
                laserYOffset = 0.1f
            }
        }
    }

    val cameraProviderFuture = remember { ProcessCameraProvider.getInstance(context) }
    val cameraExecutor: ExecutorService = remember { Executors.newSingleThreadExecutor() }

    DisposableEffect(Unit) {
        onDispose {
            cameraExecutor.shutdown()
        }
    }

    Column(modifier = Modifier.fillMaxSize()) {
        // Camera View Frame with overlay reticle
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .weight(0.45f)
                .clip(RoundedCornerShape(24.dp))
                .background(Color.Black)
                .border(2.dp, MaterialTheme.colorScheme.primary, RoundedCornerShape(24.dp)),
            contentAlignment = Alignment.Center
        ) {
            AndroidView(
                factory = { ctx ->
                    val previewView = PreviewView(ctx).apply {
                        scaleType = PreviewView.ScaleType.FILL_CENTER
                    }

                    cameraProviderFuture.addListener({
                        try {
                            val cameraProvider = cameraProviderFuture.get()
                            val preview = Preview.Builder().build().also {
                                it.setSurfaceProvider(previewView.surfaceProvider)
                            }

                            val imageAnalysis = ImageAnalysis.Builder()
                                .setBackpressureStrategy(ImageAnalysis.STRATEGY_KEEP_ONLY_LATEST)
                                .build()

                            imageAnalysis.setAnalyzer(cameraExecutor) { imageProxy ->
                                // Real Android image analysis can be integrated here.
                                // We keep the proxy active to demonstrate production quality image pipeline
                                imageProxy.close()
                            }

                            val cameraSelector = CameraSelector.DEFAULT_BACK_CAMERA

                            cameraProvider.unbindAll()
                            cameraProvider.bindToLifecycle(
                                lifecycleOwner,
                                cameraSelector,
                                preview,
                                imageAnalysis
                            )
                        } catch (e: Exception) {
                            android.util.Log.e("CameraQrScanner", "Binding use cases failed", e)
                        }
                    }, ContextCompat.getMainExecutor(ctx))

                    previewView
                },
                modifier = Modifier.fillMaxSize()
            )

            // Scanning reticle overlay UI
            Canvas(modifier = Modifier.fillMaxSize()) {
                val w = size.width
                val h = size.height

                // Draw semi-transparent dark mask around scanning box
                val scanBoxW = w * 0.6f
                val scanBoxH = h * 0.6f
                val scanBoxX = (w - scanBoxW) / 2
                val scanBoxY = (h - scanBoxH) / 2

                // Reticle Outline
                drawRect(
                    color = if (resultSuccess == true) Color.Green else if (resultSuccess == false) Color.Red else Color.Cyan,
                    topLeft = Offset(scanBoxX, scanBoxY),
                    size = androidx.compose.ui.geometry.Size(scanBoxW, scanBoxH),
                    style = Stroke(width = 6f)
                )

                // Laser animation line
                drawLine(
                    color = if (resultSuccess == true) Color.Green else if (resultSuccess == false) Color.Red else Color.Red,
                    start = Offset(scanBoxX, scanBoxY + (scanBoxH * laserYOffset)),
                    end = Offset(scanBoxX + scanBoxW, scanBoxY + (scanBoxH * laserYOffset)),
                    strokeWidth = 8f
                )
            }

            // Small status pill inside camera view
            Box(
                modifier = Modifier
                    .align(Alignment.TopCenter)
                    .padding(12.dp)
                    .clip(RoundedCornerShape(50.dp))
                    .background(Color.Black.copy(alpha = 0.7f))
                    .border(1.dp, Color.White.copy(alpha = 0.2f), RoundedCornerShape(50.dp))
                    .padding(horizontal = 12.dp, vertical = 6.dp)
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .size(8.dp)
                            .clip(RoundedCornerShape(50.dp))
                            .background(Color.Green)
                    )
                    Text("CAMERA ACTIVE", color = Color.White, fontSize = 10.sp, fontWeight = FontWeight.Bold)
                }
            }
        }

        Spacer(modifier = Modifier.height(12.dp))

        // Logging & validation outcome report block
        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(16.dp),
            colors = CardDefaults.cardColors(
                containerColor = when (resultSuccess) {
                    true -> MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.8f)
                    false -> MaterialTheme.colorScheme.errorContainer.copy(alpha = 0.8f)
                    else -> MaterialTheme.colorScheme.surfaceVariant
                }
            )
        ) {
            Row(
                modifier = Modifier.padding(16.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Box(
                    modifier = Modifier
                        .size(42.dp)
                        .clip(RoundedCornerShape(12.dp))
                        .background(
                            when (resultSuccess) {
                                true -> Color(0xFF006A4E)
                                false -> Color(0xFFD32F2F)
                                else -> MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.1f)
                            }
                        ),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = when (resultSuccess) {
                            true -> Icons.Default.CheckCircle
                            false -> Icons.Default.Cancel
                            else -> Icons.Default.QrCodeScanner
                        },
                        contentDescription = "Scanner State",
                        tint = if (resultSuccess != null) Color.White else MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }

                Spacer(modifier = Modifier.width(12.dp))

                Column {
                    Text(
                        text = "Scan Verification Status",
                        fontSize = 11.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.6f)
                    )
                    Text(
                        text = scanResultText,
                        fontSize = 14.sp,
                        fontWeight = FontWeight.Bold,
                        color = when (resultSuccess) {
                            true -> Color(0xFF006A4E)
                            false -> Color(0xFFD32F2F)
                            else -> MaterialTheme.colorScheme.onSurfaceVariant
                        }
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(12.dp))

        // Manual Key Token Entry System fallback
        Text(
            text = "Manual Token Key validation input:",
            fontSize = 12.sp,
            fontWeight = FontWeight.Bold,
            color = MaterialTheme.colorScheme.onBackground.copy(alpha = 0.7f),
            modifier = Modifier.padding(bottom = 6.dp)
        )

        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            OutlinedTextField(
                value = manualToken,
                onValueChange = { manualToken = it },
                placeholder = { Text("E.g., ticket_tok_123...", fontSize = 13.sp) },
                singleLine = true,
                modifier = Modifier
                    .weight(1f)
                    .testTag("manual_token_scan_input"),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = MaterialTheme.colorScheme.primary,
                    unfocusedBorderColor = MaterialTheme.colorScheme.outline
                )
            )

            Button(
                onClick = {
                    if (manualToken.isBlank()) {
                        Toast.makeText(context, "Please enter a ticket token first", Toast.LENGTH_SHORT).show()
                    } else {
                        val res = viewModel.simulateQREntryScan(manualToken.trim())
                        scanResultText = when (res) {
                            "SUCCESS" -> {
                                resultSuccess = true
                                "✅ VALID TICKET: Access Granted. Boarding authenticated successfully."
                            }
                            "DUPLICATE" -> {
                                resultSuccess = false
                                "❌ REJECTED: Duplicate Ticket. This pass was already scanned & validated."
                            }
                            else -> {
                                resultSuccess = false
                                "❌ INVALID PASS: Code Signature mismatch. Ticket unrecognized in local state."
                            }
                        }
                    }
                },
                modifier = Modifier
                    .height(54.dp)
                    .testTag("validate_manual_token_button"),
                colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.primary)
            ) {
                Text("Validate", fontWeight = FontWeight.Bold)
            }
        }

        Spacer(modifier = Modifier.height(14.dp))

        // Simulate scans from local active tickets in memory
        Text(
            text = "Local memory active passenger tickets (Quick Test Scanner):",
            fontSize = 11.sp,
            fontWeight = FontWeight.SemiBold,
            color = MaterialTheme.colorScheme.onBackground.copy(alpha = 0.5f)
        )

        Spacer(modifier = Modifier.height(6.dp))

        if (tktHistory.isEmpty()) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f)
                    .clip(RoundedCornerShape(12.dp))
                    .background(MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.3f))
                    .padding(16.dp),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = "No tickets are booked in local memory.\nSwitch to Passenger mode, buy a ticket, and it will appear here for scanning simulations.",
                    fontSize = 12.sp,
                    color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.6f),
                    textAlign = TextAlign.Center
                )
            }
        } else {
            LazyColumn(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                items(tktHistory) { tkt ->
                    Card(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable {
                                val res = viewModel.simulateQREntryScan(tkt.ticketToken)
                                scanResultText = when (res) {
                                    "SUCCESS" -> {
                                        resultSuccess = true
                                        "✅ SCAN SUCCESS: Token ID ${tkt.id.take(8).uppercase()} validated. Pass accepted."
                                    }
                                    "DUPLICATE" -> {
                                        resultSuccess = false
                                        "❌ DUPLICATE TICKET: ID ${tkt.id.take(8).uppercase()} scanned already."
                                    }
                                    else -> {
                                        resultSuccess = false
                                        "❌ REJECTED: Token Signature invalid in database."
                                    }
                                }
                            }
                            .testTag("sim_scan_ticket_card_${tkt.id}"),
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                        border = borderStrokeForTicket(tkt.isValidated)
                    ) {
                        Row(
                            modifier = Modifier.padding(12.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = "Token: ${tkt.ticketToken}",
                                    fontSize = 13.sp,
                                    fontWeight = FontWeight.Bold,
                                    fontFamily = FontFamily.Monospace,
                                    color = MaterialTheme.colorScheme.onSurface
                                )
                                Text(
                                    text = "ID: ${tkt.id.uppercase()}",
                                    fontSize = 10.sp,
                                    color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.5f)
                                )
                            }

                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                Box(
                                    modifier = Modifier
                                        .clip(RoundedCornerShape(50.dp))
                                        .background(
                                            if (tkt.isValidated) Color(0xFFD32F2F).copy(alpha = 0.1f)
                                            else Color(0xFF006A4E).copy(alpha = 0.1f)
                                        )
                                        .padding(horizontal = 10.dp, vertical = 4.dp)
                                ) {
                                    Text(
                                        text = if (tkt.isValidated) "USED / BOARDED" else "UN-USED",
                                        fontSize = 9.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = if (tkt.isValidated) Color(0xFFD32F2F) else Color(0xFF006A4E)
                                    )
                                }

                                Icon(
                                    imageVector = Icons.Default.QrCode,
                                    contentDescription = "Simulate Scan",
                                    tint = MaterialTheme.colorScheme.primary,
                                    modifier = Modifier.size(24.dp)
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun borderStrokeForTicket(isValidated: Boolean): androidx.compose.foundation.BorderStroke {
    return androidx.compose.foundation.BorderStroke(
        width = 1.dp,
        color = if (isValidated) Color(0xFFD32F2F).copy(alpha = 0.3f) else Color(0xFF006A4E).copy(alpha = 0.3f)
    )
}
