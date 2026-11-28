package com.example.ui.screens

import android.Manifest
import android.content.Intent
import android.content.pm.PackageManager
import android.webkit.WebView
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.annotation.OptIn
import androidx.camera.core.CameraSelector
import androidx.camera.core.ExperimentalGetImage
import androidx.camera.core.ImageAnalysis
import androidx.camera.core.Preview
import androidx.camera.lifecycle.ProcessCameraProvider
import androidx.camera.view.PreviewView
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.border
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CameraAlt
import androidx.compose.material.icons.filled.Download
import androidx.compose.material.icons.filled.FlashlightOn
import androidx.compose.material.icons.filled.QrCodeScanner
import androidx.compose.material.icons.filled.Share
import androidx.compose.material3.Button
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.core.content.ContextCompat
import androidx.lifecycle.compose.LocalLifecycleOwner
import com.example.data.BackupAndWebExporter
import com.example.data.Expense
import com.example.data.Phone
import com.example.data.RepairJob
import com.example.data.Sale
import com.example.data.ShopFormatters
import com.example.data.ShopReportSummary
import com.example.data.ShopUser
import com.example.ui.components.IconBadge
import com.example.ui.components.ResponsiveScreenContainer
import com.example.ui.components.SectionCard
import com.example.ui.components.ShopTopBar
import com.example.ui.components.StatusPill
import com.google.mlkit.vision.barcode.BarcodeScanning
import com.google.mlkit.vision.common.InputImage
import java.util.concurrent.Executors

@OptIn(ExperimentalGetImage::class)
@Composable
fun BarcodeScannerScreen(
    onCodeScanned: (String) -> Unit,
    onBack: () -> Unit
) {
    BackHandler(onBack = onBack)
    val context = LocalContext.current
    val lifecycleOwner = LocalLifecycleOwner.current

    var hasCameraPermission by remember {
        mutableStateOf(
            ContextCompat.checkSelfPermission(context, Manifest.permission.CAMERA) ==
                PackageManager.PERMISSION_GRANTED
        )
    }
    var torchEnabled by remember { mutableStateOf(false) }
    var manualCode by remember { mutableStateOf("") }
    var detectedPreview by remember { mutableStateOf<String?>(null) }
    var cameraControlRef by remember { mutableStateOf<androidx.camera.core.Camera?>(null) }

    val permissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { granted ->
        hasCameraPermission = granted
    }

    LaunchedEffect(Unit) {
        if (!hasCameraPermission) {
            permissionLauncher.launch(Manifest.permission.CAMERA)
        }
    }

    val analysisExecutor = remember { Executors.newSingleThreadExecutor() }
    val scanner = remember { BarcodeScanning.getClient() }

    DisposableEffect(Unit) {
        onDispose {
            analysisExecutor.shutdown()
            scanner.close()
        }
    }

    Scaffold(
        topBar = {
            ShopTopBar(
                title = "Live QR & Barcode Scanner",
                subtitle = "Scan IMEI / Box Barcode",
                onBack = onBack,
                actions = {
                    if (hasCameraPermission) {
                        IconButton(
                            onClick = {
                                torchEnabled = !torchEnabled
                                cameraControlRef?.cameraControl?.enableTorch(torchEnabled)
                            },
                            modifier = Modifier
                                .minimumInteractiveComponentSize()
                                .testTag("scanner_torch_button")
                        ) {
                            Icon(
                                Icons.Filled.FlashlightOn,
                                contentDescription = "Toggle flashlight",
                                tint = if (torchEnabled) Color(0xFFF59E0B) else MaterialTheme.colorScheme.onSurface
                            )
                        }
                    }
                }
            )
        }
    ) { innerPadding ->
        ResponsiveScreenContainer(modifier = Modifier.padding(innerPadding)) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .weight(1f)
                        .clip(RoundedCornerShape(20.dp)),
                    contentAlignment = Alignment.Center
                ) {
                    if (hasCameraPermission) {
                        AndroidView(
                            factory = { ctx ->
                                val previewView = PreviewView(ctx)
                                val cameraProviderFuture = ProcessCameraProvider.getInstance(ctx)
                                cameraProviderFuture.addListener({
                                    val cameraProvider = cameraProviderFuture.get()
                                    val preview = Preview.Builder().build().also {
                                        it.surfaceProvider = previewView.surfaceProvider
                                    }
                                    val analysis = ImageAnalysis.Builder()
                                        .setBackpressureStrategy(ImageAnalysis.STRATEGY_KEEP_ONLY_LATEST)
                                        .build()
                                    analysis.setAnalyzer(analysisExecutor) { imageProxy ->
                                        val mediaImage = imageProxy.image
                                        if (mediaImage != null) {
                                            val inputImage = InputImage.fromMediaImage(
                                                mediaImage,
                                                imageProxy.imageInfo.rotationDegrees
                                            )
                                            scanner.process(inputImage)
                                                .addOnSuccessListener { barcodes ->
                                                    val value = barcodes.firstOrNull()?.rawValue
                                                    if (!value.isNullOrBlank() && detectedPreview == null) {
                                                        detectedPreview = value
                                                        onCodeScanned(value)
                                                    }
                                                }
                                                .addOnCompleteListener {
                                                    imageProxy.close()
                                                }
                                        } else {
                                            imageProxy.close()
                                        }
                                    }
                                    try {
                                        cameraProvider.unbindAll()
                                        cameraControlRef = cameraProvider.bindToLifecycle(
                                            lifecycleOwner,
                                            CameraSelector.DEFAULT_BACK_CAMERA,
                                            preview,
                                            analysis
                                        )
                                    } catch (_: Exception) {
                                    }
                                }, ContextCompat.getMainExecutor(ctx))
                                previewView
                            },
                            modifier = Modifier.fillMaxSize()
                        )
                        Box(
                            modifier = Modifier
                                .size(250.dp, 155.dp)
                                .border(2.5.dp, Color(0xFFEF4444), RoundedCornerShape(18.dp))
                        )
                        StatusPill(
                            text = "Align IMEI barcode or QR inside frame",
                            containerColor = Color(0xFF0A0809).copy(alpha = 0.82f),
                            contentColor = Color.White,
                            modifier = Modifier
                                .align(Alignment.TopCenter)
                                .padding(top = 14.dp)
                        )
                    } else {
                        SectionCard {
                            Column(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(vertical = 12.dp),
                                horizontalAlignment = Alignment.CenterHorizontally
                            ) {
                                IconBadge(
                                    icon = Icons.Filled.CameraAlt,
                                    tint = MaterialTheme.colorScheme.primary,
                                    size = 56.dp,
                                    iconSize = 28.dp
                                )
                                Spacer(modifier = Modifier.height(12.dp))
                                Text("Camera Permission Needed", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                                Spacer(modifier = Modifier.height(6.dp))
                                Text(
                                    "Grant camera permission to scan IMEI barcodes and QR codes live.",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                                Spacer(modifier = Modifier.height(14.dp))
                                Button(
                                    onClick = { permissionLauncher.launch(Manifest.permission.CAMERA) },
                                    shape = RoundedCornerShape(14.dp),
                                    modifier = Modifier
                                        .minimumInteractiveComponentSize()
                                        .testTag("grant_camera_permission_button")
                                ) {
                                    Text("Enable Camera Scanner")
                                }
                            }
                        }
                    }
                }

                SectionCard {
                    Text("Manual Entry Fallback", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                    Spacer(modifier = Modifier.height(8.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        OutlinedTextField(
                            value = manualCode,
                            onValueChange = { manualCode = it },
                            placeholder = { Text("Enter IMEI or QR code") },
                            shape = RoundedCornerShape(14.dp),
                            singleLine = true,
                            modifier = Modifier
                                .weight(1f)
                                .testTag("manual_scanner_input")
                        )
                        Button(
                            onClick = {
                                if (manualCode.trim().isNotEmpty()) {
                                    onCodeScanned(manualCode.trim())
                                }
                            },
                            shape = RoundedCornerShape(14.dp),
                            modifier = Modifier
                                .height(54.dp)
                                .minimumInteractiveComponentSize()
                                .testTag("apply_manual_scan_button")
                        ) {
                            Icon(Icons.Filled.QrCodeScanner, contentDescription = null)
                            Spacer(modifier = Modifier.width(6.dp))
                            Text("Use")
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun WebPagesScreen(
    initialPage: String,
    user: ShopUser?,
    summary: ShopReportSummary,
    phones: List<Phone>,
    sales: List<Sale>,
    repairs: List<RepairJob>,
    expenses: List<Expense>,
    onBack: () -> Unit
) {
    BackHandler(onBack = onBack)
    val context = LocalContext.current
    val webPages = listOf("index", "reset_pw", "backup_export", "404")
    var activeRoute by remember(initialPage) { mutableStateOf(initialPage.ifBlank { "index" }) }
    var customRouteInput by remember(initialPage) { mutableStateOf(activeRoute) }

    val resolvedPage = when (activeRoute.trim().lowercase().removePrefix("/")) {
        "index", "" -> "index"
        "reset_pw" -> "reset_pw"
        "backup_export" -> "backup_export"
        else -> activeRoute.trim().lowercase().removePrefix("/")
    }

    val htmlContent = remember(resolvedPage, user, summary, phones, sales, repairs, expenses) {
        BackupAndWebExporter.renderWebPageHtml(
            pageId = resolvedPage,
            user = user,
            summary = summary,
            phones = phones,
            sales = sales,
            repairs = repairs,
            expenses = expenses
        )
    }

    val createHtmlLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.CreateDocument("text/html")
    ) { uri ->
        if (uri != null) {
            try {
                context.contentResolver.openOutputStream(uri)?.use { out ->
                    out.write(htmlContent.toByteArray(Charsets.UTF_8))
                }
            } catch (_: Exception) {
            }
        }
    }

    Scaffold(
        topBar = {
            ShopTopBar(
                title = "Web Side (4 Pages)",
                subtitle = "/$resolvedPage",
                onBack = onBack,
                actions = {
                    IconButton(
                        onClick = {
                            createHtmlLauncher.launch("katawazai_${resolvedPage}_${ShopFormatters.todayIso()}.html")
                        },
                        modifier = Modifier
                            .minimumInteractiveComponentSize()
                            .testTag("export_web_html_button")
                    ) {
                        Icon(Icons.Filled.Download, contentDescription = "Export HTML page")
                    }
                    IconButton(
                        onClick = {
                            val shareIntent = Intent(Intent.ACTION_SEND).apply {
                                type = "text/html"
                                putExtra(Intent.EXTRA_SUBJECT, "Katawazai GSM /$resolvedPage")
                                putExtra(Intent.EXTRA_TEXT, htmlContent)
                            }
                            context.startActivity(Intent.createChooser(shareIntent, "Share Web Page HTML"))
                        },
                        modifier = Modifier.minimumInteractiveComponentSize()
                    ) {
                        Icon(Icons.Filled.Share, contentDescription = "Share HTML")
                    }
                }
            )
        }
    ) { innerPadding ->
        ResponsiveScreenContainer(modifier = Modifier.padding(innerPadding)) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(12.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    webPages.forEach { page ->
                        FilterChip(
                            selected = resolvedPage == page,
                            onClick = {
                                activeRoute = page
                                customRouteInput = page
                            },
                            label = { Text("/$page") },
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = MaterialTheme.colorScheme.primaryContainer,
                                selectedLabelColor = MaterialTheme.colorScheme.onPrimaryContainer
                            ),
                            modifier = Modifier
                                .minimumInteractiveComponentSize()
                                .testTag("web_tab_$page")
                        )
                    }
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    OutlinedTextField(
                        value = customRouteInput,
                        onValueChange = { customRouteInput = it },
                        label = { Text("Test web route") },
                        shape = RoundedCornerShape(14.dp),
                        singleLine = true,
                        modifier = Modifier
                            .weight(1f)
                            .testTag("web_route_input")
                    )
                    Button(
                        onClick = { activeRoute = customRouteInput },
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier
                            .height(54.dp)
                            .minimumInteractiveComponentSize()
                    ) {
                        Text("Open")
                    }
                }

                Surface(
                    shape = RoundedCornerShape(16.dp),
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.3f)),
                    modifier = Modifier
                        .fillMaxWidth()
                        .weight(1f)
                ) {
                    AndroidView(
                        factory = { ctx ->
                            WebView(ctx).apply {
                                settings.javaScriptEnabled = false
                            }
                        },
                        update = { webView ->
                            webView.loadDataWithBaseURL(
                                "https://katawazai.local/",
                                htmlContent,
                                "text/html",
                                "utf-8",
                                null
                            )
                        },
                        modifier = Modifier.fillMaxSize()
                    )
                }
            }
        }
    }
}
