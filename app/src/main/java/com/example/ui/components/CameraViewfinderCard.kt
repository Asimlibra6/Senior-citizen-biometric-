package com.example.ui.components

import android.Manifest
import android.content.Context
import android.content.pm.PackageManager
import android.graphics.Bitmap
import android.graphics.Matrix
import android.util.Log
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.camera.core.Camera
import androidx.camera.core.CameraSelector
import androidx.camera.core.ImageAnalysis
import androidx.camera.core.ImageCapture
import androidx.camera.core.ImageCaptureException
import androidx.camera.core.ImageProxy
import androidx.camera.core.Preview
import androidx.camera.lifecycle.ProcessCameraProvider
import androidx.camera.view.PreviewView
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AutoFixHigh
import androidx.compose.material.icons.filled.CameraAlt
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.FlashlightOff
import androidx.compose.material.icons.filled.FlashlightOn
import androidx.compose.material.icons.filled.Timer
import androidx.compose.material.icons.filled.WbSunny
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.core.content.ContextCompat
import androidx.lifecycle.compose.LocalLifecycleOwner
import com.example.R
import com.example.model.CameraAnalysisState
import com.example.model.FingerSlotInfo
import java.util.concurrent.Executors
import kotlin.math.abs
import kotlinx.coroutines.delay

@Composable
fun CameraViewfinderCard(
  currentSlot: FingerSlotInfo,
  analysisState: CameraAnalysisState,
  autoCaptureEnabled: Boolean,
  isTorchOn: Boolean,
  isProcessing: Boolean,
  onAnalysisUpdate: (brightness: Int, stabilityScore: Int) -> Unit,
  onToggleAutoCapture: () -> Unit,
  onToggleTorch: () -> Unit,
  onBitmapCaptured: (Bitmap) -> Unit,
  onAssistedRecovery: () -> Unit,
  modifier: Modifier = Modifier,
) {
  val context = LocalContext.current
  var hasCameraPermission by remember {
    mutableStateOf(
      ContextCompat.checkSelfPermission(context, Manifest.permission.CAMERA) ==
        PackageManager.PERMISSION_GRANTED
    )
  }

  val permissionLauncher =
    rememberLauncherForActivityResult(ActivityResultContracts.RequestPermission()) { granted ->
      hasCameraPermission = granted
    }

  LaunchedEffect(Unit) {
    if (!hasCameraPermission) {
      permissionLauncher.launch(Manifest.permission.CAMERA)
    }
  }

  var cameraRef by remember { mutableStateOf<Camera?>(null) }
  var imageCaptureRef by remember { mutableStateOf<ImageCapture?>(null) }
  var autoCountdown by remember { mutableIntStateOf(0) }

  // Sync flashlight torch with CameraX
  LaunchedEffect(isTorchOn, cameraRef) {
    cameraRef?.cameraControl?.enableTorch(isTorchOn)
  }

  // Hands-free tremor-stabilized auto-capture countdown
  LaunchedEffect(
    autoCaptureEnabled,
    hasCameraPermission,
    analysisState.isSteady,
    isProcessing,
    currentSlot.id,
  ) {
    if (autoCaptureEnabled && hasCameraPermission && analysisState.isSteady && !isProcessing) {
      autoCountdown = 3
      delay(900)
      autoCountdown = 2
      delay(900)
      autoCountdown = 1
      delay(900)
      autoCountdown = 0
      val capture = imageCaptureRef
      if (capture != null) {
        captureFromCameraX(context, capture, onBitmapCaptured)
      }
    } else {
      autoCountdown = 0
    }
  }

  Surface(
    modifier = modifier.fillMaxWidth(),
    shape = RoundedCornerShape(26.dp),
    color = MaterialTheme.colorScheme.surface,
    border = BorderStroke(2.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.65f)),
    tonalElevation = 3.dp,
  ) {
    Column(
      modifier = Modifier.fillMaxWidth().padding(16.dp),
      verticalArrangement = Arrangement.spacedBy(14.dp),
    ) {
      // Top Finger Target Banner
      Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween,
      ) {
        Column(modifier = Modifier.weight(1f)) {
          Text(
            text = "Scanning Slot ${currentSlot.order} of 10",
            style = MaterialTheme.typography.labelMedium,
            color = MaterialTheme.colorScheme.primary,
          )
          Text(
            text = currentSlot.name,
            style = MaterialTheme.typography.headlineMedium,
            color = MaterialTheme.colorScheme.onSurface,
          )
        }

        // Torch Button
        OutlinedButton(
          onClick = onToggleTorch,
          modifier = Modifier.minimumInteractiveComponentSize().testTag("toggle_torch_button"),
          shape = RoundedCornerShape(14.dp),
          border =
            BorderStroke(
              1.5.dp,
              if (isTorchOn) MaterialTheme.colorScheme.tertiary
              else MaterialTheme.colorScheme.outline,
            ),
        ) {
          Icon(
            imageVector =
              if (isTorchOn) Icons.Default.FlashlightOn else Icons.Default.FlashlightOff,
            contentDescription = "Toggle helper flashlight",
            tint =
              if (isTorchOn) MaterialTheme.colorScheme.tertiary
              else MaterialTheme.colorScheme.onSurface,
          )
          Spacer(modifier = Modifier.width(6.dp))
          Text(
            text = if (isTorchOn) "Light On" else "Light",
            style = MaterialTheme.typography.labelLarge,
          )
        }
      }

      // Live CameraX Preview + Illuminated Guide Box
      Box(
        modifier =
          Modifier.fillMaxWidth()
            .height(310.dp)
            .clip(RoundedCornerShape(22.dp))
            .background(Color(0xFF060B16)),
        contentAlignment = Alignment.Center,
      ) {
        if (hasCameraPermission) {
          CameraXPreviewSurface(
            onCameraReady = { cam, cap ->
              cameraRef = cam
              imageCaptureRef = cap
            },
            onFrameAnalyzed = onAnalysisUpdate,
          )

          // Glowing Fingerprint Target Guide + Laser Sweep
          FingerprintTargetOverlay(
            isSteady = analysisState.isSteady,
            autoCountdown = autoCountdown,
          )
        } else {
          // Friendly Permission Rationale
          Column(
            modifier = Modifier.fillMaxSize().padding(20.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center,
          ) {
            Icon(
              imageVector = Icons.Default.CameraAlt,
              contentDescription = null,
              tint = MaterialTheme.colorScheme.primary,
              modifier = Modifier.size(48.dp),
            )
            Spacer(modifier = Modifier.height(10.dp))
            Text(
              text = stringResource(R.string.camera_permission_title),
              style = MaterialTheme.typography.titleLarge,
              color = Color.White,
              textAlign = TextAlign.Center,
            )
            Spacer(modifier = Modifier.height(6.dp))
            Text(
              text = stringResource(R.string.camera_permission_desc),
              style = MaterialTheme.typography.bodyMedium,
              color = Color(0xFFCBD5E1),
              textAlign = TextAlign.Center,
            )
            Spacer(modifier = Modifier.height(14.dp))
            Button(
              onClick = { permissionLauncher.launch(Manifest.permission.CAMERA) },
              modifier = Modifier.minimumInteractiveComponentSize().testTag("allow_camera_button"),
              shape = RoundedCornerShape(14.dp),
            ) {
              Text(text = stringResource(R.string.allow_camera_button))
            }
          }
        }

        if (isProcessing) {
          Box(
            modifier = Modifier.fillMaxSize().background(Color.Black.copy(alpha = 0.72f)),
            contentAlignment = Alignment.Center,
          ) {
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
              CircularProgressIndicator(color = MaterialTheme.colorScheme.secondary)
              Spacer(modifier = Modifier.height(12.dp))
              Text(
                text = "Cleaning faint ridges & sealing dry skin gaps…",
                style = MaterialTheme.typography.titleMedium,
                color = Color.White,
                textAlign = TextAlign.Center,
                modifier = Modifier.padding(horizontal = 24.dp),
              )
            }
          }
        }
      }

      // Sensor Quality Status Row
      Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
      ) {
        StatusIndicatorBadge(
          label =
            if (analysisState.isSteady) stringResource(R.string.steady_indicator)
            else stringResource(R.string.hold_still_indicator),
          detail = "${analysisState.stabilityScore}% lock",
          isGood = analysisState.isSteady,
          icon = Icons.Default.CheckCircle,
          modifier = Modifier.weight(1f),
        )
        StatusIndicatorBadge(
          label =
            if (analysisState.isLowLight) stringResource(R.string.lighting_low)
            else stringResource(R.string.lighting_good),
          detail = "${analysisState.brightness} lux",
          isGood = !analysisState.isLowLight,
          icon = Icons.Default.WbSunny,
          modifier = Modifier.weight(1f),
        )
        Surface(
          onClick = onToggleAutoCapture,
          modifier = Modifier.weight(1f).minimumInteractiveComponentSize().testTag("toggle_autocapture_button"),
          shape = RoundedCornerShape(14.dp),
          color =
            if (autoCaptureEnabled) MaterialTheme.colorScheme.primaryContainer
            else MaterialTheme.colorScheme.surfaceVariant,
          border =
            BorderStroke(
              1.dp,
              if (autoCaptureEnabled) MaterialTheme.colorScheme.primary
              else MaterialTheme.colorScheme.outline,
            ),
        ) {
          Row(
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.Center,
          ) {
            Icon(
              imageVector = Icons.Default.Timer,
              contentDescription = "Auto capture toggle",
              tint =
                if (autoCaptureEnabled) MaterialTheme.colorScheme.onPrimaryContainer
                else MaterialTheme.colorScheme.onSurfaceVariant,
              modifier = Modifier.size(18.dp),
            )
            Spacer(modifier = Modifier.width(6.dp))
            Text(
              text = if (autoCaptureEnabled) "Auto On" else "Manual",
              style = MaterialTheme.typography.labelLarge,
              color =
                if (autoCaptureEnabled) MaterialTheme.colorScheme.onPrimaryContainer
                else MaterialTheme.colorScheme.onSurface,
            )
          }
        }
      }

      // Giant Senior-Friendly Capture Button (68dp)
      Button(
        onClick = {
          val capture = imageCaptureRef
          if (hasCameraPermission && capture != null) {
            captureFromCameraX(context, capture, onBitmapCaptured)
          } else {
            onAssistedRecovery()
          }
        },
        enabled = !isProcessing,
        modifier =
          Modifier.fillMaxWidth().height(68.dp).testTag("capture_scan_button"),
        shape = RoundedCornerShape(18.dp),
        colors =
          ButtonDefaults.buttonColors(
            containerColor = MaterialTheme.colorScheme.primary,
            contentColor = MaterialTheme.colorScheme.onPrimary,
          ),
      ) {
        Icon(
          imageVector = Icons.Default.CameraAlt,
          contentDescription = null,
          modifier = Modifier.size(28.dp),
        )
        Spacer(modifier = Modifier.width(12.dp))
        Text(
          text = stringResource(R.string.tap_to_capture),
          style = MaterialTheme.typography.titleLarge,
        )
      }

      // Assisted Ridge Recovery (1-Tap Fallback for Worn Skin or Emulator Testing)
      OutlinedButton(
        onClick = onAssistedRecovery,
        enabled = !isProcessing,
        modifier =
          Modifier.fillMaxWidth()
            .minimumInteractiveComponentSize()
            .height(54.dp)
            .testTag("assisted_recovery_button"),
        shape = RoundedCornerShape(16.dp),
        border = BorderStroke(1.5.dp, MaterialTheme.colorScheme.secondary),
      ) {
        Icon(
          imageVector = Icons.Default.AutoFixHigh,
          contentDescription = null,
          tint = MaterialTheme.colorScheme.secondary,
          modifier = Modifier.size(22.dp),
        )
        Spacer(modifier = Modifier.width(10.dp))
        Text(
          text = stringResource(R.string.assisted_recovery_label),
          style = MaterialTheme.typography.labelLarge,
          color = MaterialTheme.colorScheme.secondary,
        )
      }
    }
  }
}

@Composable
private fun CameraXPreviewSurface(
  onCameraReady: (Camera, ImageCapture) -> Unit,
  onFrameAnalyzed: (brightness: Int, stabilityScore: Int) -> Unit,
) {
  val context = LocalContext.current
  val lifecycleOwner = LocalLifecycleOwner.current
  val analysisExecutor = remember { Executors.newSingleThreadExecutor() }

  DisposableEffect(Unit) {
    onDispose { analysisExecutor.shutdown() }
  }

  AndroidView(
    modifier = Modifier.fillMaxSize(),
    factory = { ctx ->
      val previewView = PreviewView(ctx).apply {
        scaleType = PreviewView.ScaleType.FILL_CENTER
      }
      val cameraProviderFuture = ProcessCameraProvider.getInstance(ctx)
      cameraProviderFuture.addListener(
        {
          try {
            val cameraProvider = cameraProviderFuture.get()
            val preview = Preview.Builder().build().also {
              it.surfaceProvider = previewView.surfaceProvider
            }
            val imageCapture =
              ImageCapture.Builder()
                .setCaptureMode(ImageCapture.CAPTURE_MODE_MINIMIZE_LATENCY)
                .build()

            var prevMean = -1f
            val imageAnalysis =
              ImageAnalysis.Builder()
                .setBackpressureStrategy(ImageAnalysis.STRATEGY_KEEP_ONLY_LATEST)
                .build()
                .apply {
                  setAnalyzer(analysisExecutor) { image ->
                    val buffer = image.planes[0].buffer
                    val step = 24
                    var sum = 0L
                    var count = 0
                    var i = 0
                    val limit = buffer.remaining()
                    while (i < limit) {
                      sum += (buffer.get(i).toInt() and 0xFF)
                      count++
                      i += step
                    }
                    val meanLuma = if (count > 0) sum.toFloat() / count else 120f
                    val delta = if (prevMean < 0f) 0f else abs(meanLuma - prevMean)
                    prevMean = meanLuma
                    val stability = (100 - delta * 6f).toInt().coerceIn(45, 99)
                    ContextCompat.getMainExecutor(ctx).execute {
                      onFrameAnalyzed(meanLuma.toInt().coerceIn(0, 255), stability)
                    }
                    image.close()
                  }
                }

            val selector =
              if (cameraProvider.hasCamera(CameraSelector.DEFAULT_BACK_CAMERA)) {
                CameraSelector.DEFAULT_BACK_CAMERA
              } else {
                CameraSelector.DEFAULT_FRONT_CAMERA
              }

            cameraProvider.unbindAll()
            val camera =
              cameraProvider.bindToLifecycle(
                lifecycleOwner,
                selector,
                preview,
                imageCapture,
                imageAnalysis,
              )
            onCameraReady(camera, imageCapture)
          } catch (e: Exception) {
            Log.w("CameraViewfinderCard", "CameraX unavailable: ${e.message}")
          }
        },
        ContextCompat.getMainExecutor(ctx),
      )
      previewView
    },
  )
}

@Composable
private fun FingerprintTargetOverlay(
  isSteady: Boolean,
  autoCountdown: Int,
) {
  val transition = rememberInfiniteTransition(label = "laser_scan")
  val scanProgress by
    transition.animateFloat(
      initialValue = 0f,
      targetValue = 1f,
      animationSpec =
        infiniteRepeatable(
          animation = tween(1900, easing = LinearEasing),
          repeatMode = RepeatMode.Reverse,
        ),
      label = "scan_line",
    )

  val ringColor = if (isSteady) Color(0xFF10B981) else Color(0xFFF59E0B)

  Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
    Canvas(modifier = Modifier.size(190.dp, 240.dp)) {
      val corner = CornerRadius(95f, 95f)
      drawRoundRect(
        color = ringColor.copy(alpha = 0.14f),
        cornerRadius = corner,
      )
      drawRoundRect(
        color = ringColor,
        cornerRadius = corner,
        style =
          Stroke(
            width = 7f,
            pathEffect = PathEffect.dashPathEffect(floatArrayOf(22f, 12f), 0f),
          ),
      )
      val yPos = 24f + (size.height - 48f) * scanProgress
      drawLine(
        brush =
          Brush.horizontalGradient(
            listOf(Color.Transparent, ringColor, Color.Transparent)
          ),
        start = Offset(16f, yPos),
        end = Offset(size.width - 16f, yPos),
        strokeWidth = 5f,
      )
    }

    Surface(
      shape = RoundedCornerShape(12.dp),
      color = Color.Black.copy(alpha = 0.65f),
      modifier = Modifier.align(Alignment.BottomCenter).padding(bottom = 12.dp),
    ) {
      Text(
        text =
          if (autoCountdown > 0) "Holding steady… capturing in $autoCountdown"
          else stringResource(R.string.scan_finger_guide),
        style = MaterialTheme.typography.labelLarge,
        color = Color.White,
        modifier = Modifier.padding(horizontal = 14.dp, vertical = 6.dp),
      )
    }
  }
}

@Composable
private fun StatusIndicatorBadge(
  label: String,
  detail: String,
  isGood: Boolean,
  icon: androidx.compose.ui.graphics.vector.ImageVector,
  modifier: Modifier = Modifier,
) {
  val bg =
    if (isGood) MaterialTheme.colorScheme.secondaryContainer
    else MaterialTheme.colorScheme.tertiaryContainer
  val fg =
    if (isGood) MaterialTheme.colorScheme.onSecondaryContainer
    else MaterialTheme.colorScheme.onTertiaryContainer

  Surface(
    modifier = modifier,
    shape = RoundedCornerShape(14.dp),
    color = bg,
  ) {
    Row(
      modifier = Modifier.padding(horizontal = 10.dp, vertical = 8.dp),
      verticalAlignment = Alignment.CenterVertically,
    ) {
      Icon(
        imageVector = icon,
        contentDescription = label,
        tint = fg,
        modifier = Modifier.size(18.dp),
      )
      Spacer(modifier = Modifier.width(6.dp))
      Column {
        Text(
          text = label,
          style = MaterialTheme.typography.labelMedium,
          fontWeight = FontWeight.Bold,
          color = fg,
        )
        Text(
          text = detail,
          style = MaterialTheme.typography.labelMedium,
          color = fg.copy(alpha = 0.85f),
        )
      }
    }
  }
}

private fun captureFromCameraX(
  context: Context,
  imageCapture: ImageCapture,
  onBitmapCaptured: (Bitmap) -> Unit,
) {
  imageCapture.takePicture(
    ContextCompat.getMainExecutor(context),
    object : ImageCapture.OnImageCapturedCallback() {
      override fun onCaptureSuccess(image: ImageProxy) {
        try {
          val raw = image.toBitmap()
          val rotation = image.imageInfo.rotationDegrees.toFloat()
          val rotated =
            if (rotation != 0f) {
              val matrix = Matrix().apply { postRotate(rotation) }
              Bitmap.createBitmap(raw, 0, 0, raw.width, raw.height, matrix, true)
            } else {
              raw
            }
          onBitmapCaptured(rotated)
        } finally {
          image.close()
        }
      }

      override fun onError(exception: ImageCaptureException) {
        Log.e("CameraViewfinderCard", "ImageCapture failed: ${exception.message}", exception)
      }
    },
  )
}
