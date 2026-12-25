package com.example.ui.screens

import android.Manifest
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.net.Uri
import android.provider.Settings
import android.view.MotionEvent
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.camera.core.Camera
import androidx.camera.core.CameraSelector
import androidx.camera.core.FocusMeteringAction
import androidx.camera.core.ImageCapture
import androidx.camera.core.ImageCaptureException
import androidx.camera.core.ImageProxy
import androidx.camera.core.Preview
import androidx.camera.lifecycle.ProcessCameraProvider
import androidx.camera.view.PreviewView
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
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
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.AutoFixHigh
import androidx.compose.material.icons.outlined.CameraAlt
import androidx.compose.material.icons.outlined.FlashOff
import androidx.compose.material.icons.outlined.FlashOn
import androidx.compose.material.icons.outlined.PhotoLibrary
import androidx.compose.material.icons.outlined.Translate
import androidx.compose.material.icons.outlined.WarningAmber
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.geometry.RoundRect
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.ClipOp
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.clipPath
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.core.content.ContextCompat
import androidx.lifecycle.compose.LocalLifecycleOwner
import com.example.R
import com.example.data.preferences.UserPreferences
import com.example.domain.model.ImageIssue
import com.example.domain.model.OcrScript
import com.example.domain.model.ScanPipelinePhase
import com.example.domain.model.TargetLanguage
import com.example.ml.ImageQualityAnalyzer
import com.example.ui.components.LabelReaderIllustration
import com.example.ui.components.OfflineStatusPill
import com.example.ui.components.TargetLanguageToggle
import com.example.ui.localization.AppStrings
import com.example.ui.theme.CautionAmber
import com.example.ui.theme.CautionAmberContainer
import com.example.ui.theme.OnCautionAmberContainer
import com.example.ui.theme.ScannerCornerAccent
import com.example.ui.theme.ScannerFrameWhite
import com.example.ui.theme.ScannerScrim
import com.example.ui.viewmodel.ScanErrorState
import java.nio.ByteBuffer

@Composable
fun ScanScreen(
    preferences: UserPreferences,
    strings: AppStrings,
    pipelinePhase: ScanPipelinePhase,
    scanError: ScanErrorState?,
    isOnline: Boolean,
    isOfflinePackReady: Boolean,
    onSelectTargetLanguage: (TargetLanguage) -> Unit,
    onToggleOcrScript: (OcrScript) -> Unit,
    onToggleContrastBoost: (Boolean) -> Unit,
    onCaptureBitmap: (Bitmap) -> Unit,
    onPickPhotoUri: (Uri) -> Unit,
    onDismissError: () -> Unit,
    onOpenModels: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val context = LocalContext.current
    var hasCameraPermission by remember {
        mutableStateOf(
            ContextCompat.checkSelfPermission(context, Manifest.permission.CAMERA) ==
                PackageManager.PERMISSION_GRANTED
        )
    }
    var permissionRequested by remember { mutableStateOf(false) }

    val cameraPermissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission(),
    ) { granted ->
        hasCameraPermission = granted
        permissionRequested = true
    }

    val photoPickerLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia(),
    ) { uri ->
        if (uri != null) {
            onDismissError()
            onPickPhotoUri(uri)
        }
    }

    LaunchedEffect(Unit) {
        if (!hasCameraPermission && !permissionRequested) {
            cameraPermissionLauncher.launch(Manifest.permission.CAMERA)
        }
    }

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(Color(0xFF0A1417)),
    ) {
        if (hasCameraPermission) {
            CameraScannerViewport(
                preferences = preferences,
                strings = strings,
                pipelinePhase = pipelinePhase,
                scanError = scanError,
                isOnline = isOnline,
                isOfflinePackReady = isOfflinePackReady,
                onSelectTargetLanguage = onSelectTargetLanguage,
                onToggleOcrScript = onToggleOcrScript,
                onToggleContrastBoost = onToggleContrastBoost,
                onCaptureBitmap = onCaptureBitmap,
                onOpenGallery = {
                    photoPickerLauncher.launch(
                        PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
                    )
                },
                onDismissError = onDismissError,
                onOpenModels = onOpenModels,
            )
        } else {
            CameraPermissionFallback(
                strings = strings,
                isOnline = isOnline,
                isOfflinePackReady = isOfflinePackReady,
                selectedTarget = preferences.targetLanguage,
                permissionRequested = permissionRequested,
                onSelectTargetLanguage = onSelectTargetLanguage,
                onRequestPermission = { cameraPermissionLauncher.launch(Manifest.permission.CAMERA) },
                onOpenSettings = {
                    val intent = Intent(Settings.ACTION_APPLICATION_DETAILS_SETTINGS).apply {
                        data = Uri.fromParts("package", context.packageName, null)
                    }
                    runCatching { context.startActivity(intent) }
                },
                onPickPhoto = {
                    photoPickerLauncher.launch(
                        PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
                    )
                },
            )
        }

        // Processing overlay
        AnimatedVisibility(
            visible = pipelinePhase != ScanPipelinePhase.IDLE,
            enter = fadeIn(tween(180)),
            exit = fadeOut(tween(180)),
            modifier = Modifier.fillMaxSize(),
        ) {
            ProcessingOverlay(phase = pipelinePhase, strings = strings)
        }
    }
}

@Composable
private fun CameraScannerViewport(
    preferences: UserPreferences,
    strings: AppStrings,
    pipelinePhase: ScanPipelinePhase,
    scanError: ScanErrorState?,
    isOnline: Boolean,
    isOfflinePackReady: Boolean,
    onSelectTargetLanguage: (TargetLanguage) -> Unit,
    onToggleOcrScript: (OcrScript) -> Unit,
    onToggleContrastBoost: (Boolean) -> Unit,
    onCaptureBitmap: (Bitmap) -> Unit,
    onOpenGallery: () -> Unit,
    onDismissError: () -> Unit,
    onOpenModels: () -> Unit,
) {
    val context = LocalContext.current
    val lifecycleOwner = LocalLifecycleOwner.current

    var flashEnabled by remember { mutableStateOf(false) }
    var zoomRatio by remember { mutableFloatStateOf(1f) }
    var maxZoomRatio by remember { mutableFloatStateOf(4f) }
    var boundCamera by remember { mutableStateOf<Camera?>(null) }
    var cameraError by remember { mutableStateOf<String?>(null) }
    var isCapturing by remember { mutableStateOf(false) }

    val imageCapture = remember {
        ImageCapture.Builder()
            .setCaptureMode(ImageCapture.CAPTURE_MODE_MINIMIZE_LATENCY)
            .build()
    }

    val previewView = remember {
        PreviewView(context).apply {
            implementationMode = PreviewView.ImplementationMode.COMPATIBLE
            scaleType = PreviewView.ScaleType.FILL_CENTER
        }
    }

    DisposableEffect(lifecycleOwner) {
        val executor = ContextCompat.getMainExecutor(context)
        val cameraProviderFuture = ProcessCameraProvider.getInstance(context)
        var provider: ProcessCameraProvider? = null

        cameraProviderFuture.addListener({
            try {
                provider = cameraProviderFuture.get()
                val preview = Preview.Builder().build().also {
                    it.surfaceProvider = previewView.surfaceProvider
                }
                provider?.unbindAll()
                val camera = provider?.bindToLifecycle(
                    lifecycleOwner,
                    CameraSelector.DEFAULT_BACK_CAMERA,
                    preview,
                    imageCapture,
                )
                boundCamera = camera
                maxZoomRatio = camera?.cameraInfo?.zoomState?.value?.maxZoomRatio?.coerceAtMost(6f) ?: 4f
                cameraError = null
            } catch (e: Exception) {
                cameraError = e.localizedMessage ?: "Camera unavailable on this device."
            }
        }, executor)

        onDispose {
            runCatching { provider?.unbindAll() }
        }
    }

    LaunchedEffect(flashEnabled, boundCamera) {
        boundCamera?.cameraControl?.enableTorch(flashEnabled)
    }

    LaunchedEffect(zoomRatio, boundCamera) {
        boundCamera?.cameraControl?.setZoomRatio(zoomRatio)
    }

    Box(modifier = Modifier.fillMaxSize()) {
        // Real CameraX Preview with tap-to-focus
        AndroidView(
            factory = {
                previewView.apply {
                    setOnTouchListener { view, event ->
                        if (event.action == MotionEvent.ACTION_UP) {
                            val factory = meteringPointFactory
                            val point = factory.createPoint(event.x, event.y)
                            val action = FocusMeteringAction.Builder(point).build()
                            boundCamera?.cameraControl?.startFocusAndMetering(action)
                            view.performClick()
                        }
                        true
                    }
                }
            },
            modifier = Modifier
                .fillMaxSize()
                .semantics {
                    contentDescription = context.getString(R.string.cd_camera_preview)
                },
        )

        // Scanner reticle overlay
        ScannerViewfinderOverlay(
            isActive = pipelinePhase != ScanPipelinePhase.IDLE || isCapturing,
            modifier = Modifier.fillMaxSize(),
        )

        // Top controls bar
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .statusBarsPadding()
                .padding(horizontal = 16.dp, vertical = 12.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Surface(
                    shape = RoundedCornerShape(999.dp),
                    color = Color.Black.copy(alpha = 0.56f),
                    border = BorderStroke(1.dp, Color.White.copy(alpha = 0.18f)),
                ) {
                    Text(
                        text = strings.appName,
                        style = MaterialTheme.typography.titleMedium,
                        color = Color.White,
                        modifier = Modifier.padding(horizontal = 14.dp, vertical = 8.dp),
                    )
                }

                OfflineStatusPill(
                    isOnline = isOnline,
                    isOfflinePackReady = isOfflinePackReady,
                    strings = strings,
                    modifier = Modifier.clickable { onOpenModels() },
                )
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.Center,
            ) {
                TargetLanguageToggle(
                    selected = preferences.targetLanguage,
                    onSelect = onSelectTargetLanguage,
                    darkSurface = true,
                )
            }
        }

        // Camera unavailable banner (e.g., emulator without hardware camera)
        if (cameraError != null) {
            Surface(
                shape = MaterialTheme.shapes.medium,
                color = CautionAmberContainer,
                modifier = Modifier
                    .align(Alignment.Center)
                    .padding(24.dp),
            ) {
                Column(
                    modifier = Modifier.padding(18.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(10.dp),
                ) {
                    Icon(
                        imageVector = Icons.Outlined.CameraAlt,
                        contentDescription = null,
                        tint = CautionAmber,
                        modifier = Modifier.size(32.dp),
                    )
                    Text(
                        text = cameraError ?: "",
                        style = MaterialTheme.typography.bodyMedium,
                        color = OnCautionAmberContainer,
                        textAlign = TextAlign.Center,
                    )
                    Button(
                        onClick = onOpenGallery,
                        modifier = Modifier.testTag("camera_error_gallery_button"),
                    ) {
                        Icon(Icons.Outlined.PhotoLibrary, contentDescription = null)
                        Spacer(Modifier.width(8.dp))
                        Text(strings.choosePhotoInstead)
                    }
                }
            }
        }

        // Bottom camera controls deck
        Column(
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .fillMaxWidth()
                .background(Color.Black.copy(alpha = 0.62f))
                .padding(horizontal = 16.dp, vertical = 14.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            // Optional inline scan error card
            AnimatedVisibility(visible = scanError != null) {
                scanError?.let { error ->
                    Surface(
                        shape = MaterialTheme.shapes.medium,
                        color = CautionAmberContainer,
                        modifier = Modifier
                            .fillMaxWidth()
                            .widthIn(max = 520.dp),
                    ) {
                        Row(
                            modifier = Modifier
                                .padding(horizontal = 12.dp, vertical = 10.dp)
                                .clickable { onDismissError() },
                            verticalAlignment = Alignment.Top,
                            horizontalArrangement = Arrangement.spacedBy(10.dp),
                        ) {
                            Icon(
                                imageVector = Icons.Outlined.WarningAmber,
                                contentDescription = null,
                                tint = CautionAmber,
                                modifier = Modifier.size(20.dp),
                            )
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = error.title,
                                    style = MaterialTheme.typography.titleSmall,
                                    color = OnCautionAmberContainer,
                                )
                                val issueHint = error.qualityReport?.issues?.firstOrNull()?.let {
                                    when (it) {
                                        ImageIssue.LOW_LIGHT -> strings.lowLightHint
                                        ImageIssue.HIGH_GLARE -> strings.glareHint
                                        ImageIssue.BLURRY -> strings.blurryHint
                                    }
                                }
                                Text(
                                    text = issueHint ?: error.message,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = OnCautionAmberContainer,
                                )
                            }
                        }
                    }
                }
            }

            // Helpful guidance hint
            Text(
                text = strings.alignLabelHint,
                style = MaterialTheme.typography.bodySmall,
                color = Color.White.copy(alpha = 0.92f),
                textAlign = TextAlign.Center,
            )

            // Quick utility toggles row (Script + Contrast + Zoom)
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .widthIn(max = 520.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                val nextScript = when (preferences.ocrScript) {
                    OcrScript.AUTO -> OcrScript.LATIN
                    OcrScript.LATIN -> OcrScript.DEVANAGARI
                    OcrScript.DEVANAGARI -> OcrScript.AUTO
                }
                val cdScript = stringResource(R.string.cd_toggle_ocr_script)
                Surface(
                    shape = RoundedCornerShape(999.dp),
                    color = Color.White.copy(alpha = 0.16f),
                    border = BorderStroke(1.dp, Color.White.copy(alpha = 0.28f)),
                    modifier = Modifier
                        .minimumInteractiveComponentSize()
                        .clip(RoundedCornerShape(999.dp))
                        .clickable { onToggleOcrScript(nextScript) }
                        .semantics { contentDescription = "$cdScript: ${preferences.ocrScript.shortLabel}" }
                        .testTag("ocr_script_toggle"),
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                    ) {
                        Icon(
                            imageVector = Icons.Outlined.Translate,
                            contentDescription = null,
                            tint = Color.White,
                            modifier = Modifier.size(16.dp),
                        )
                        Text(
                            text = preferences.ocrScript.shortLabel,
                            style = MaterialTheme.typography.labelMedium,
                            color = Color.White,
                        )
                    }
                }

                Surface(
                    shape = RoundedCornerShape(999.dp),
                    color = if (preferences.enhanceContrastBeforeOcr) {
                        MaterialTheme.colorScheme.secondary
                    } else {
                        Color.White.copy(alpha = 0.16f)
                    },
                    border = BorderStroke(1.dp, Color.White.copy(alpha = 0.28f)),
                    modifier = Modifier
                        .minimumInteractiveComponentSize()
                        .clip(RoundedCornerShape(999.dp))
                        .clickable { onToggleContrastBoost(!preferences.enhanceContrastBeforeOcr) }
                        .testTag("contrast_boost_toggle"),
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                    ) {
                        Icon(
                            imageVector = Icons.Outlined.AutoFixHigh,
                            contentDescription = null,
                            tint = Color.White,
                            modifier = Modifier.size(16.dp),
                        )
                        Text(
                            text = strings.contrastBoostShort,
                            style = MaterialTheme.typography.labelMedium,
                            color = Color.White,
                        )
                    }
                }

                if (maxZoomRatio > 1.2f) {
                    Slider(
                        value = zoomRatio,
                        onValueChange = { zoomRatio = it },
                        valueRange = 1f..maxZoomRatio,
                        colors = SliderDefaults.colors(
                            thumbColor = ScannerCornerAccent,
                            activeTrackColor = ScannerCornerAccent,
                            inactiveTrackColor = Color.White.copy(alpha = 0.3f),
                        ),
                        modifier = Modifier.weight(1f),
                    )
                } else {
                    Spacer(Modifier.weight(1f))
                }
            }

            // Primary Capture Row: Gallery | Giant Scan Label Button | Flash
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .widthIn(max = 520.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceEvenly,
            ) {
                // Gallery Photo Picker button
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    IconButton(
                        onClick = onOpenGallery,
                        modifier = Modifier
                            .size(56.dp)
                            .clip(CircleShape)
                            .background(Color.White.copy(alpha = 0.18f))
                            .testTag("gallery_picker_button"),
                    ) {
                        Icon(
                            imageVector = Icons.Outlined.PhotoLibrary,
                            contentDescription = stringResource(R.string.cd_pick_photo),
                            tint = Color.White,
                            modifier = Modifier.size(26.dp),
                        )
                    }
                    Spacer(Modifier.height(4.dp))
                    Text(
                        text = strings.pickPhoto,
                        style = MaterialTheme.typography.labelSmall,
                        color = Color.White.copy(alpha = 0.9f),
                    )
                }

                // Giant Accessible Scan Shutter Button
                val captureCd = stringResource(R.string.cd_capture_label)
                Button(
                    onClick = {
                        if (isCapturing || pipelinePhase != ScanPipelinePhase.IDLE) return@Button
                        isCapturing = true
                        onDismissError()
                        captureImageToBitmap(
                            context = context,
                            imageCapture = imageCapture,
                            onCaptured = { bitmap ->
                                isCapturing = false
                                onCaptureBitmap(bitmap)
                            },
                            onError = {
                                isCapturing = false
                            },
                        )
                    },
                    enabled = pipelinePhase == ScanPipelinePhase.IDLE && !isCapturing,
                    shape = RoundedCornerShape(999.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = MaterialTheme.colorScheme.secondary,
                        contentColor = Color.White,
                    ),
                    modifier = Modifier
                        .height(64.dp)
                        .widthIn(min = 168.dp)
                        .semantics { contentDescription = captureCd }
                        .testTag("capture_label_button"),
                ) {
                    if (isCapturing) {
                        CircularProgressIndicator(
                            color = Color.White,
                            strokeWidth = 2.5.dp,
                            modifier = Modifier.size(24.dp),
                        )
                    } else {
                        Icon(
                            imageVector = Icons.Outlined.CameraAlt,
                            contentDescription = null,
                            modifier = Modifier.size(26.dp),
                        )
                        Spacer(Modifier.width(10.dp))
                        Text(
                            text = strings.captureLabel,
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold,
                            maxLines = 1,
                        )
                    }
                }

                // Flash Toggle
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    IconButton(
                        onClick = { flashEnabled = !flashEnabled },
                        modifier = Modifier
                            .size(56.dp)
                            .clip(CircleShape)
                            .background(
                                if (flashEnabled) ScannerCornerAccent else Color.White.copy(alpha = 0.18f)
                            )
                            .testTag("flash_toggle_button"),
                    ) {
                        Icon(
                            imageVector = if (flashEnabled) Icons.Outlined.FlashOn else Icons.Outlined.FlashOff,
                            contentDescription = stringResource(R.string.cd_toggle_flash),
                            tint = Color.White,
                            modifier = Modifier.size(26.dp),
                        )
                    }
                    Spacer(Modifier.height(4.dp))
                    Text(
                        text = if (flashEnabled) "ON" else "Flash",
                        style = MaterialTheme.typography.labelSmall,
                        color = Color.White.copy(alpha = 0.9f),
                    )
                }
            }
        }
    }
}

@Composable
private fun ScannerViewfinderOverlay(
    isActive: Boolean,
    modifier: Modifier = Modifier,
) {
    val transition = rememberInfiniteTransition(label = "scan_beam")
    val beamFraction by transition.animateFloat(
        initialValue = 0.08f,
        targetValue = 0.92f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 1900, easing = LinearEasing),
            repeatMode = RepeatMode.Reverse,
        ),
        label = "beam_fraction",
    )

    Canvas(modifier = modifier) {
        val frameWidth = (size.width * 0.84f).coerceAtMost(size.height * 0.56f)
        val frameHeight = (frameWidth * 0.72f).coerceAtMost(size.height * 0.42f)
        val left = (size.width - frameWidth) / 2f
        val top = (size.height - frameHeight) * 0.42f
        val cornerRadius = 24.dp.toPx()

        val cutoutPath = Path().apply {
            addRoundRect(
                RoundRect(
                    rect = Rect(left, top, left + frameWidth, top + frameHeight),
                    cornerRadius = CornerRadius(cornerRadius, cornerRadius),
                )
            )
        }

        // Dim outer region so eyes naturally focus on the label window
        clipPath(cutoutPath, clipOp = ClipOp.Difference) {
            drawRect(color = ScannerScrim)
        }

        // Subtle inner white border
        drawRoundRect(
            color = ScannerFrameWhite.copy(alpha = 0.55f),
            topLeft = Offset(left, top),
            size = Size(frameWidth, frameHeight),
            cornerRadius = CornerRadius(cornerRadius, cornerRadius),
            style = Stroke(width = 1.5.dp.toPx()),
        )

        // Bold high-visibility corner brackets
        val bLen = 30.dp.toPx()
        val stroke = Stroke(width = 4.5.dp.toPx(), cap = StrokeCap.Round)
        val accentPath = Path().apply {
            // Top-left
            moveTo(left, top + bLen)
            lineTo(left, top + cornerRadius)
            quadraticTo(left, top, left + cornerRadius, top)
            lineTo(left + bLen, top)
            // Top-right
            moveTo(left + frameWidth - bLen, top)
            lineTo(left + frameWidth - cornerRadius, top)
            quadraticTo(left + frameWidth, top, left + frameWidth, top + cornerRadius)
            lineTo(left + frameWidth, top + bLen)
            // Bottom-left
            moveTo(left, top + frameHeight - bLen)
            lineTo(left, top + frameHeight - cornerRadius)
            quadraticTo(left, top + frameHeight, left + cornerRadius, top + frameHeight)
            lineTo(left + bLen, top + frameHeight)
            // Bottom-right
            moveTo(left + frameWidth - bLen, top + frameHeight)
            lineTo(left + frameWidth - cornerRadius, top + frameHeight)
            quadraticTo(
                left + frameWidth,
                top + frameHeight,
                left + frameWidth,
                top + frameHeight - cornerRadius,
            )
            lineTo(left + frameWidth, top + frameHeight - bLen)
        }
        drawPath(accentPath, color = ScannerCornerAccent, style = stroke)

        if (isActive) {
            val beamY = top + frameHeight * beamFraction
            drawLine(
                color = ScannerCornerAccent,
                start = Offset(left + 14.dp.toPx(), beamY),
                end = Offset(left + frameWidth - 14.dp.toPx(), beamY),
                strokeWidth = 3.dp.toPx(),
                cap = StrokeCap.Round,
            )
        }
    }
}

@Composable
private fun CameraPermissionFallback(
    strings: AppStrings,
    isOnline: Boolean,
    isOfflinePackReady: Boolean,
    selectedTarget: TargetLanguage,
    permissionRequested: Boolean,
    onSelectTargetLanguage: (TargetLanguage) -> Unit,
    onRequestPermission: () -> Unit,
    onOpenSettings: () -> Unit,
    onPickPhoto: () -> Unit,
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .statusBarsPadding()
            .padding(24.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.SpaceBetween,
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Text(
                text = strings.appName,
                style = MaterialTheme.typography.headlineMedium,
                color = MaterialTheme.colorScheme.primary,
            )
            OfflineStatusPill(
                isOnline = isOnline,
                isOfflinePackReady = isOfflinePackReady,
                strings = strings,
            )
        }

        Column(
            modifier = Modifier.widthIn(max = 460.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(16.dp),
        ) {
            LabelReaderIllustration()
            Text(
                text = strings.permissionTitle,
                style = MaterialTheme.typography.headlineSmall,
                color = MaterialTheme.colorScheme.onBackground,
                textAlign = TextAlign.Center,
            )
            Text(
                text = strings.permissionBody,
                style = MaterialTheme.typography.bodyLarge,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                textAlign = TextAlign.Center,
            )
            TargetLanguageToggle(
                selected = selectedTarget,
                onSelect = onSelectTargetLanguage,
            )
        }

        Column(
            modifier = Modifier
                .fillMaxWidth()
                .widthIn(max = 460.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            Button(
                onClick = if (permissionRequested) onOpenSettings else onRequestPermission,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(56.dp)
                    .testTag("grant_camera_permission_button"),
            ) {
                Icon(Icons.Outlined.CameraAlt, contentDescription = null)
                Spacer(Modifier.width(10.dp))
                Text(
                    text = if (permissionRequested) strings.openSettings else strings.grantPermission,
                    style = MaterialTheme.typography.titleMedium,
                )
            }
            OutlinedButton(
                onClick = onPickPhoto,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(54.dp)
                    .testTag("fallback_gallery_button"),
            ) {
                Icon(Icons.Outlined.PhotoLibrary, contentDescription = null)
                Spacer(Modifier.width(10.dp))
                Text(
                    text = strings.choosePhotoInstead,
                    style = MaterialTheme.typography.labelLarge,
                )
            }
        }
    }
}

@Composable
private fun ProcessingOverlay(
    phase: ScanPipelinePhase,
    strings: AppStrings,
) {
    val label = when (phase) {
        ScanPipelinePhase.ANALYZING_IMAGE -> strings.processingImage
        ScanPipelinePhase.RUNNING_OCR -> strings.readingText
        ScanPipelinePhase.IDENTIFYING_LANGUAGE -> strings.identifyingLanguage
        ScanPipelinePhase.TRANSLATING -> strings.translatingLabel
        ScanPipelinePhase.IDLE -> ""
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color.Black.copy(alpha = 0.62f)),
        contentAlignment = Alignment.Center,
    ) {
        Surface(
            shape = MaterialTheme.shapes.large,
            color = MaterialTheme.colorScheme.surface,
            tonalElevation = 8.dp,
            modifier = Modifier.padding(32.dp),
        ) {
            Column(
                modifier = Modifier.padding(horizontal = 32.dp, vertical = 28.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(16.dp),
            ) {
                CircularProgressIndicator(
                    color = MaterialTheme.colorScheme.secondary,
                    strokeWidth = 4.dp,
                    modifier = Modifier.size(44.dp),
                )
                Text(
                    text = label,
                    style = MaterialTheme.typography.titleMedium,
                    color = MaterialTheme.colorScheme.onSurface,
                    textAlign = TextAlign.Center,
                )
            }
        }
    }
}

private fun captureImageToBitmap(
    context: Context,
    imageCapture: ImageCapture,
    onCaptured: (Bitmap) -> Unit,
    onError: () -> Unit,
) {
    val executor = ContextCompat.getMainExecutor(context)
    imageCapture.takePicture(
        executor,
        object : ImageCapture.OnImageCapturedCallback() {
            override fun onCaptureSuccess(image: ImageProxy) {
                val bitmap = imageProxyToRotatedBitmap(image)
                image.close()
                if (bitmap != null) {
                    onCaptured(bitmap)
                } else {
                    onError()
                }
            }

            override fun onError(exception: ImageCaptureException) {
                onError()
            }
        },
    )
}

private fun imageProxyToRotatedBitmap(image: ImageProxy): Bitmap? {
    val rawBitmap = try {
        image.toBitmap()
    } catch (_: Exception) {
        // Fallback JPEG plane decode if needed
        val plane = image.planes.firstOrNull() ?: return null
        val buffer: ByteBuffer = plane.buffer
        val bytes = ByteArray(buffer.remaining())
        buffer.get(bytes)
        BitmapFactory.decodeByteArray(bytes, 0, bytes.size) ?: return null
    }

    val rotated = ImageQualityAnalyzer.rotateBitmapIfNeeded(rawBitmap, image.imageInfo.rotationDegrees)
    if (rotated !== rawBitmap) {
        rawBitmap.recycle()
    }
    return rotated
}
