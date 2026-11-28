package com.example.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Compare
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Visibility
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.example.model.CapturedBiometric
import com.example.model.EnhancementPreviewMode

@Composable
fun EnhancementModal(
  biometric: CapturedBiometric,
  onAccept: () -> Unit,
  onRetake: () -> Unit,
) {
  var viewMode by remember { mutableStateOf(EnhancementPreviewMode.ENHANCED) }

  Dialog(
    onDismissRequest = onRetake,
    properties = DialogProperties(usePlatformDefaultWidth = false),
  ) {
    Surface(
      modifier = Modifier.fillMaxWidth().padding(14.dp),
      shape = RoundedCornerShape(28.dp),
      color = MaterialTheme.colorScheme.surface,
      border = BorderStroke(2.dp, MaterialTheme.colorScheme.secondary),
      tonalElevation = 8.dp,
    ) {
      Column(
        modifier =
          Modifier.fillMaxWidth()
            .verticalScroll(rememberScrollState())
            .padding(20.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp),
      ) {
        // Header Badge & Clarity Score
        Row(
          modifier = Modifier.fillMaxWidth(),
          horizontalArrangement = Arrangement.SpaceBetween,
          verticalAlignment = Alignment.CenterVertically,
        ) {
          Column(modifier = Modifier.weight(1f)) {
            Surface(
              shape = RoundedCornerShape(20.dp),
              color = MaterialTheme.colorScheme.secondaryContainer,
            ) {
              Row(
                modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp),
                verticalAlignment = Alignment.CenterVertically,
              ) {
                Icon(
                  imageVector = Icons.Default.CheckCircle,
                  contentDescription = null,
                  tint = MaterialTheme.colorScheme.secondary,
                  modifier = Modifier.size(16.dp),
                )
                Spacer(modifier = Modifier.width(6.dp))
                Text(
                  text = "CERTIFIED CLEAR",
                  style = MaterialTheme.typography.labelMedium,
                  fontWeight = FontWeight.ExtraBold,
                  color = MaterialTheme.colorScheme.onSecondaryContainer,
                )
              }
            }
            Spacer(modifier = Modifier.height(6.dp))
            Text(
              text = "${biometric.fingerName} Enhanced",
              style = MaterialTheme.typography.headlineMedium,
              color = MaterialTheme.colorScheme.onSurface,
            )
          }

          Column(horizontalAlignment = Alignment.End) {
            Text(
              text = "Ridge Clarity",
              style = MaterialTheme.typography.labelMedium,
              color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
            Text(
              text = "${biometric.quality.ridgeClarityScore}%",
              style = MaterialTheme.typography.headlineLarge,
              color = MaterialTheme.colorScheme.secondary,
            )
          }
        }

        // Inspection Mode Switcher
        Row(
          modifier = Modifier.fillMaxWidth(),
          horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
          PreviewModeTab(
            label = "Enhanced",
            icon = Icons.Default.AutoAwesome,
            selected = viewMode == EnhancementPreviewMode.ENHANCED,
            onClick = { viewMode = EnhancementPreviewMode.ENHANCED },
            modifier = Modifier.weight(1f).testTag("tab_preview_enhanced"),
          )
          PreviewModeTab(
            label = "Before/After",
            icon = Icons.Default.Compare,
            selected = viewMode == EnhancementPreviewMode.SPLIT,
            onClick = { viewMode = EnhancementPreviewMode.SPLIT },
            modifier = Modifier.weight(1f).testTag("tab_preview_split"),
          )
          PreviewModeTab(
            label = "Forensic",
            icon = Icons.Default.Visibility,
            selected = viewMode == EnhancementPreviewMode.SKELETON,
            onClick = { viewMode = EnhancementPreviewMode.SKELETON },
            modifier = Modifier.weight(1f).testTag("tab_preview_skeleton"),
          )
        }

        // Preview Canvas Box
        Box(
          modifier =
            Modifier.fillMaxWidth()
              .height(250.dp)
              .clip(RoundedCornerShape(20.dp))
              .background(Color(0xFF0A101D))
              .padding(12.dp),
          contentAlignment = Alignment.Center,
        ) {
          when (viewMode) {
            EnhancementPreviewMode.ENHANCED -> {
              Image(
                bitmap = biometric.enhancedBitmap.asImageBitmap(),
                contentDescription = "Enhanced fingerprint ridges",
                contentScale = ContentScale.Fit,
                modifier = Modifier.height(220.dp).clip(RoundedCornerShape(12.dp)),
              )
            }
            EnhancementPreviewMode.SKELETON -> {
              Image(
                bitmap = biometric.skeletonBitmap.asImageBitmap(),
                contentDescription = "Forensic binarized minutiae skeleton",
                contentScale = ContentScale.Fit,
                modifier = Modifier.height(220.dp).clip(RoundedCornerShape(12.dp)),
              )
            }
            EnhancementPreviewMode.SPLIT -> {
              Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp),
                verticalAlignment = Alignment.CenterVertically,
              ) {
                Column(
                  modifier = Modifier.weight(1f),
                  horizontalAlignment = Alignment.CenterHorizontally,
                ) {
                  Text(
                    text = "Before (Raw)",
                    style = MaterialTheme.typography.labelMedium,
                    color = Color(0xFF94A3B8),
                  )
                  Spacer(modifier = Modifier.height(4.dp))
                  Image(
                    bitmap = biometric.originalBitmap.asImageBitmap(),
                    contentDescription = "Raw fingerprint capture",
                    contentScale = ContentScale.Fit,
                    modifier = Modifier.height(190.dp).clip(RoundedCornerShape(10.dp)),
                  )
                }
                Column(
                  modifier = Modifier.weight(1f),
                  horizontalAlignment = Alignment.CenterHorizontally,
                ) {
                  Text(
                    text = "After (Repaired)",
                    style = MaterialTheme.typography.labelMedium,
                    color = Color(0xFF34D399),
                  )
                  Spacer(modifier = Modifier.height(4.dp))
                  Image(
                    bitmap = biometric.enhancedBitmap.asImageBitmap(),
                    contentDescription = "Cleaned and repaired fingerprint",
                    contentScale = ContentScale.Fit,
                    modifier = Modifier.height(190.dp).clip(RoundedCornerShape(10.dp)),
                  )
                }
              }
            }
          }
        }

        // Senior Corrections Summary
        Surface(
          shape = RoundedCornerShape(18.dp),
          color = MaterialTheme.colorScheme.surfaceVariant,
        ) {
          Column(
            modifier = Modifier.fillMaxWidth().padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(6.dp),
          ) {
            Text(
              text = "AUTOMATIC SENIOR CORRECTIONS APPLIED",
              style = MaterialTheme.typography.labelMedium,
              color = MaterialTheme.colorScheme.primary,
              fontWeight = FontWeight.Bold,
            )
            CorrectionRow("Dry skin micro-gaps closed (${biometric.quality.drySkinRepairPct}%)")
            CorrectionRow("Faint ridge contrast amplified (${biometric.quality.contrastGain}x)")
            CorrectionRow("Formatted to 500 DPI ANSI/NIST standard")
            CorrectionRow("SHA-256: ${biometric.hashSha256.take(16)}…")
          }
        }

        // Giant Accept Button & Retake Button
        Button(
          onClick = onAccept,
          modifier =
            Modifier.fillMaxWidth().height(64.dp).testTag("accept_enhanced_button"),
          shape = RoundedCornerShape(18.dp),
          colors =
            ButtonDefaults.buttonColors(
              containerColor = MaterialTheme.colorScheme.secondary,
              contentColor = MaterialTheme.colorScheme.onSecondary,
            ),
        ) {
          Icon(
            imageVector = Icons.Default.CheckCircle,
            contentDescription = null,
            modifier = Modifier.size(26.dp),
          )
          Spacer(modifier = Modifier.width(10.dp))
          Text(
            text = "Accept & Save to Card",
            style = MaterialTheme.typography.titleLarge,
          )
        }

        OutlinedButton(
          onClick = onRetake,
          modifier =
            Modifier.fillMaxWidth()
              .minimumInteractiveComponentSize()
              .height(52.dp)
              .testTag("retake_scan_button"),
          shape = RoundedCornerShape(16.dp),
        ) {
          Icon(imageVector = Icons.Default.Refresh, contentDescription = null)
          Spacer(modifier = Modifier.width(8.dp))
          Text(text = "Retake Scan", style = MaterialTheme.typography.labelLarge)
        }
      }
    }
  }
}

@Composable
private fun PreviewModeTab(
  label: String,
  icon: androidx.compose.ui.graphics.vector.ImageVector,
  selected: Boolean,
  onClick: () -> Unit,
  modifier: Modifier = Modifier,
) {
  Surface(
    onClick = onClick,
    modifier = modifier.minimumInteractiveComponentSize(),
    shape = RoundedCornerShape(12.dp),
    color =
      if (selected) MaterialTheme.colorScheme.primary
      else MaterialTheme.colorScheme.surfaceVariant,
  ) {
    Row(
      modifier = Modifier.padding(horizontal = 8.dp, vertical = 10.dp),
      verticalAlignment = Alignment.CenterVertically,
      horizontalArrangement = Arrangement.Center,
    ) {
      Icon(
        imageVector = icon,
        contentDescription = label,
        tint =
          if (selected) MaterialTheme.colorScheme.onPrimary
          else MaterialTheme.colorScheme.onSurfaceVariant,
        modifier = Modifier.size(16.dp),
      )
      Spacer(modifier = Modifier.width(4.dp))
      Text(
        text = label,
        style = MaterialTheme.typography.labelMedium,
        fontWeight = FontWeight.Bold,
        color =
          if (selected) MaterialTheme.colorScheme.onPrimary
          else MaterialTheme.colorScheme.onSurface,
      )
    }
  }
}

@Composable
private fun CorrectionRow(text: String) {
  Row(verticalAlignment = Alignment.CenterVertically) {
    Icon(
      imageVector = Icons.Default.Check,
      contentDescription = null,
      tint = MaterialTheme.colorScheme.secondary,
      modifier = Modifier.size(18.dp),
    )
    Spacer(modifier = Modifier.width(8.dp))
    Text(
      text = text,
      style = MaterialTheme.typography.bodyMedium,
      color = MaterialTheme.colorScheme.onSurface,
      fontWeight = FontWeight.SemiBold,
    )
  }
}
