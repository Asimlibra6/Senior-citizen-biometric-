package com.example.ui.components

import android.graphics.Bitmap
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Download
import androidx.compose.material.icons.filled.Print
import androidx.compose.material.icons.filled.Share
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExposedDropdownMenuBox
import androidx.compose.material3.ExposedDropdownMenuDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.MenuAnchorType
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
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
import com.example.model.FINGER_SLOTS
import com.example.model.SubmissionCardData

private val PURPOSES =
  listOf(
    "Pension & Social Security",
    "National Passport & Travel",
    "Banking & Senior KYC",
    "Healthcare & Medicare Portal",
  )

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
fun OfficialCardScreen(
  cardData: SubmissionCardData,
  renderedCardBitmap: Bitmap?,
  isGeneratingCard: Boolean,
  onBackToScanner: () -> Unit,
  onSelectSlotToScan: (Int) -> Unit,
  onUpdateCitizenInfo: (name: String, id: String, purpose: String) -> Unit,
  onSaveToGallery: () -> Unit,
  onShareCard: () -> Unit,
  onPrintCard: () -> Unit,
  onExportNistJson: () -> Unit,
  modifier: Modifier = Modifier,
) {
  var purposeExpanded by remember { mutableStateOf(false) }
  val capturedCount = cardData.scans.size

  Column(
    modifier = modifier.fillMaxWidth(),
    verticalArrangement = Arrangement.spacedBy(16.dp),
  ) {
    // Top Back + Counter Bar
    Row(
      modifier = Modifier.fillMaxWidth(),
      horizontalArrangement = Arrangement.SpaceBetween,
      verticalAlignment = Alignment.CenterVertically,
    ) {
      OutlinedButton(
        onClick = onBackToScanner,
        modifier = Modifier.minimumInteractiveComponentSize().testTag("back_to_scanner_button"),
        shape = RoundedCornerShape(14.dp),
      ) {
        Icon(imageVector = Icons.AutoMirrored.Filled.ArrowBack, contentDescription = null)
        Spacer(modifier = Modifier.width(6.dp))
        Text("Back to Scanner", style = MaterialTheme.typography.labelLarge)
      }

      Surface(
        shape = RoundedCornerShape(20.dp),
        color = MaterialTheme.colorScheme.secondaryContainer,
      ) {
        Row(
          modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
          verticalAlignment = Alignment.CenterVertically,
        ) {
          Icon(
            imageVector = Icons.Default.CheckCircle,
            contentDescription = null,
            tint = MaterialTheme.colorScheme.secondary,
            modifier = Modifier.size(18.dp),
          )
          Spacer(modifier = Modifier.width(6.dp))
          Text(
            text = "$capturedCount / 10 Fingers",
            style = MaterialTheme.typography.labelLarge,
            color = MaterialTheme.colorScheme.onSecondaryContainer,
          )
        }
      }
    }

    // Applicant Details Form
    Surface(
      shape = RoundedCornerShape(24.dp),
      color = MaterialTheme.colorScheme.surface,
      border = BorderStroke(1.5.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.5f)),
    ) {
      Column(
        modifier = Modifier.fillMaxWidth().padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
      ) {
        Text(
          text = "Applicant & Submission Details",
          style = MaterialTheme.typography.titleLarge,
          color = MaterialTheme.colorScheme.onSurface,
        )

        OutlinedTextField(
          value = cardData.citizenName,
          onValueChange = {
            onUpdateCitizenInfo(it, cardData.citizenId, cardData.institutionType)
          },
          label = { Text("Senior Citizen Name") },
          singleLine = true,
          modifier = Modifier.fillMaxWidth().testTag("citizen_name_input"),
          shape = RoundedCornerShape(14.dp),
        )

        OutlinedTextField(
          value = cardData.citizenId,
          onValueChange = {
            onUpdateCitizenInfo(cardData.citizenName, it, cardData.institutionType)
          },
          label = { Text("Benefit / Citizen ID") },
          singleLine = true,
          modifier = Modifier.fillMaxWidth().testTag("citizen_id_input"),
          shape = RoundedCornerShape(14.dp),
        )

        ExposedDropdownMenuBox(
          expanded = purposeExpanded,
          onExpandedChange = { purposeExpanded = it },
        ) {
          OutlinedTextField(
            value = cardData.institutionType,
            onValueChange = {},
            readOnly = true,
            label = { Text("Submission Purpose") },
            trailingIcon = {
              ExposedDropdownMenuDefaults.TrailingIcon(expanded = purposeExpanded)
            },
            modifier =
              Modifier.menuAnchor(MenuAnchorType.PrimaryNotEditable)
                .fillMaxWidth()
                .testTag("purpose_dropdown"),
            shape = RoundedCornerShape(14.dp),
          )

          ExposedDropdownMenu(
            expanded = purposeExpanded,
            onDismissRequest = { purposeExpanded = false },
          ) {
            PURPOSES.forEach { purpose ->
              DropdownMenuItem(
                text = { Text(purpose, style = MaterialTheme.typography.bodyLarge) },
                onClick = {
                  onUpdateCitizenInfo(cardData.citizenName, cardData.citizenId, purpose)
                  purposeExpanded = false
                },
              )
            }
          }
        }
      }
    }

    // Official 10-Print Card Preview
    Surface(
      shape = RoundedCornerShape(24.dp),
      color = MaterialTheme.colorScheme.surface,
      border = BorderStroke(2.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.7f)),
    ) {
      Column(
        modifier = Modifier.fillMaxWidth().padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp),
      ) {
        Text(
          text = "OFFICIAL 500 DPI FD-258 / ANSI-NIST CARD",
          style = MaterialTheme.typography.labelMedium,
          color = MaterialTheme.colorScheme.secondary,
          fontWeight = FontWeight.ExtraBold,
        )
        Text(
          text = "Official 10-Print Submission Card",
          style = MaterialTheme.typography.titleLarge,
          color = MaterialTheme.colorScheme.onSurface,
        )

        Box(
          modifier =
            Modifier.fillMaxWidth()
              .clip(RoundedCornerShape(16.dp))
              .background(Color(0xFF0A101D))
              .padding(8.dp),
          contentAlignment = Alignment.Center,
        ) {
          if (isGeneratingCard || renderedCardBitmap == null) {
            Box(
              modifier = Modifier.fillMaxWidth().height(210.dp),
              contentAlignment = Alignment.Center,
            ) {
              CircularProgressIndicator(color = MaterialTheme.colorScheme.primary)
            }
          } else {
            Image(
              bitmap = renderedCardBitmap.asImageBitmap(),
              contentDescription = "Official 10-print biometric card preview",
              contentScale = ContentScale.FillWidth,
              modifier = Modifier.fillMaxWidth().clip(RoundedCornerShape(10.dp)),
            )
          }
        }
      }
    }

    // Primary Phone Save & Share Actions
    Button(
      onClick = onSaveToGallery,
      enabled = renderedCardBitmap != null,
      modifier = Modifier.fillMaxWidth().height(64.dp).testTag("save_card_gallery_button"),
      shape = RoundedCornerShape(18.dp),
      colors =
        ButtonDefaults.buttonColors(
          containerColor = MaterialTheme.colorScheme.primary,
          contentColor = MaterialTheme.colorScheme.onPrimary,
        ),
    ) {
      Icon(
        imageVector = Icons.Default.Download,
        contentDescription = null,
        modifier = Modifier.size(26.dp),
      )
      Spacer(modifier = Modifier.width(10.dp))
      Text(
        text = "Save Card to Phone (PNG)",
        style = MaterialTheme.typography.titleLarge,
      )
    }

    Row(
      modifier = Modifier.fillMaxWidth(),
      horizontalArrangement = Arrangement.spacedBy(10.dp),
    ) {
      OutlinedButton(
        onClick = onShareCard,
        enabled = renderedCardBitmap != null,
        modifier =
          Modifier.weight(1f)
            .minimumInteractiveComponentSize()
            .height(56.dp)
            .testTag("share_card_button"),
        shape = RoundedCornerShape(16.dp),
      ) {
        Icon(imageVector = Icons.Default.Share, contentDescription = null)
        Spacer(modifier = Modifier.width(6.dp))
        Text("Share", style = MaterialTheme.typography.labelLarge)
      }

      OutlinedButton(
        onClick = onPrintCard,
        enabled = renderedCardBitmap != null,
        modifier =
          Modifier.weight(1f)
            .minimumInteractiveComponentSize()
            .height(56.dp)
            .testTag("print_card_button"),
        shape = RoundedCornerShape(16.dp),
      ) {
        Icon(imageVector = Icons.Default.Print, contentDescription = null)
        Spacer(modifier = Modifier.width(6.dp))
        Text("Print / PDF", style = MaterialTheme.typography.labelLarge)
      }
    }

    OutlinedButton(
      onClick = onExportNistJson,
      modifier =
        Modifier.fillMaxWidth()
          .minimumInteractiveComponentSize()
          .height(54.dp)
          .testTag("export_nist_json_button"),
      shape = RoundedCornerShape(16.dp),
      border = BorderStroke(1.5.dp, MaterialTheme.colorScheme.secondary),
    ) {
      Icon(
        imageVector = Icons.Default.Share,
        contentDescription = null,
        tint = MaterialTheme.colorScheme.secondary,
      )
      Spacer(modifier = Modifier.width(8.dp))
      Text(
        text = "Export ANSI/NIST JSON Record",
        style = MaterialTheme.typography.labelLarge,
        color = MaterialTheme.colorScheme.secondary,
      )
    }

    // Individual Finger Slot Tap Grid
    Surface(
      shape = RoundedCornerShape(24.dp),
      color = MaterialTheme.colorScheme.surface,
      border = BorderStroke(1.5.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.5f)),
    ) {
      Column(
        modifier = Modifier.fillMaxWidth().padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp),
      ) {
        Text(
          text = "Tap Any Finger to Scan or Retake",
          style = MaterialTheme.typography.titleMedium,
          color = MaterialTheme.colorScheme.onSurface,
        )

        FlowRow(
          modifier = Modifier.fillMaxWidth(),
          horizontalArrangement = Arrangement.spacedBy(8.dp),
          verticalArrangement = Arrangement.spacedBy(8.dp),
          maxItemsInEachRow = 2,
        ) {
          FINGER_SLOTS.forEachIndexed { index, slot ->
            val captured = cardData.scans[slot.id] != null
            Surface(
              onClick = { onSelectSlotToScan(index) },
              modifier =
                Modifier.weight(1f)
                  .minimumInteractiveComponentSize()
                  .testTag("card_slot_${slot.id.code}"),
              shape = RoundedCornerShape(14.dp),
              color =
                if (captured) MaterialTheme.colorScheme.secondaryContainer
                else MaterialTheme.colorScheme.surfaceVariant,
              border =
                BorderStroke(
                  1.5.dp,
                  if (captured) MaterialTheme.colorScheme.secondary
                  else MaterialTheme.colorScheme.outline.copy(alpha = 0.4f),
                ),
            ) {
              Row(
                modifier = Modifier.padding(horizontal = 12.dp, vertical = 12.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
              ) {
                Column(modifier = Modifier.weight(1f)) {
                  Text(
                    text = "${slot.order}. ${slot.shortName}",
                    style = MaterialTheme.typography.labelLarge,
                    color =
                      if (captured) MaterialTheme.colorScheme.onSecondaryContainer
                      else MaterialTheme.colorScheme.onSurface,
                  )
                  Text(
                    text = if (captured) "Captured & Cleaned" else "Tap to scan",
                    style = MaterialTheme.typography.labelMedium,
                    color =
                      if (captured) MaterialTheme.colorScheme.secondary
                      else MaterialTheme.colorScheme.onSurfaceVariant,
                  )
                }
                if (captured) {
                  Icon(
                    imageVector = Icons.Default.CheckCircle,
                    contentDescription = "Captured",
                    tint = MaterialTheme.colorScheme.secondary,
                    modifier = Modifier.size(20.dp),
                  )
                }
              }
            }
          }
        }
      }
    }
  }
}
