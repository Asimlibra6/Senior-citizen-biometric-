package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.BackHandler
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.Badge
import androidx.compose.material.icons.filled.CameraAlt
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Shield
import androidx.compose.material3.Badge
import androidx.compose.material3.BadgedBox
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationRail
import androidx.compose.material3.NavigationRailItem
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.model.FINGER_SLOTS
import com.example.model.FingerId
import com.example.model.MainTab
import com.example.ui.components.CameraViewfinderCard
import com.example.ui.components.EnhancementModal
import com.example.ui.components.OfficialCardScreen
import com.example.ui.components.SeniorGuideDialog
import com.example.ui.components.SeniorHeader
import com.example.ui.theme.SeniorBiometricTheme
import com.example.viewmodel.BiometricUiState
import com.example.viewmodel.BiometricViewModel

class MainActivity : ComponentActivity() {
  override fun onCreate(savedInstanceState: Bundle?) {
    super.onCreate(savedInstanceState)
    enableEdgeToEdge()
    setContent {
      val viewModel: BiometricViewModel = viewModel()
      val state by viewModel.uiState.collectAsStateWithLifecycle()

      SeniorBiometricTheme(
        highContrastLight = state.highContrastLight,
        textScaleMultiplier = state.textScale.multiplier,
      ) {
        SeniorBiometricAppScreen(
          state = state,
          onToggleVoice = viewModel::toggleVoice,
          onToggleContrast = viewModel::toggleHighContrast,
          onCycleTextSize = viewModel::cycleTextSize,
          onOpenHelp = { viewModel.setHelpOpen(true) },
          onCloseHelp = { viewModel.setHelpOpen(false) },
          onListenGuide = {
            viewModel.speakPrompt(
              "Three easy comfort tips: First, rest your wrist flat on a table to stay steady. Second, rub dry fingertips together for five seconds before scanning. Third, take your time, our app repairs faint lines automatically."
            )
          },
          onSelectTab = viewModel::selectTab,
          onSelectSlot = viewModel::selectFingerSlot,
          onAnalysisUpdate = viewModel::updateCameraAnalysis,
          onToggleAutoCapture = viewModel::toggleAutoCapture,
          onToggleTorch = viewModel::toggleTorch,
          onBitmapCaptured = viewModel::processCapturedBitmap,
          onAssistedRecovery = viewModel::runAssistedRecoveryScan,
          onAcceptEnhanced = viewModel::acceptReviewedBiometric,
          onDismissReview = viewModel::dismissReviewModal,
          onLoadDemoScans = viewModel::loadDemoScans,
          onUpdateCitizenInfo = viewModel::updateCitizenInfo,
          onClearSnackbar = viewModel::clearSnackbar,
          onSaveCardToPhone = viewModel::saveCardToPhone,
          onShareCardToPhone = viewModel::shareCardToPhone,
          onPrintCard = viewModel::printOfficialCard,
          onExportNistJson = viewModel::exportNistJson,
        )
      }
    }
  }
}

@Composable
fun SeniorBiometricAppScreen(
  state: BiometricUiState,
  onToggleVoice: () -> Unit,
  onToggleContrast: () -> Unit,
  onCycleTextSize: () -> Unit,
  onOpenHelp: () -> Unit,
  onCloseHelp: () -> Unit,
  onListenGuide: () -> Unit,
  onSelectTab: (MainTab) -> Unit,
  onSelectSlot: (Int) -> Unit,
  onAnalysisUpdate: (Int, Int) -> Unit,
  onToggleAutoCapture: () -> Unit,
  onToggleTorch: () -> Unit,
  onBitmapCaptured: (android.graphics.Bitmap) -> Unit,
  onAssistedRecovery: () -> Unit,
  onAcceptEnhanced: () -> Unit,
  onDismissReview: () -> Unit,
  onLoadDemoScans: () -> Unit,
  onUpdateCitizenInfo: (String, String, String) -> Unit,
  onClearSnackbar: () -> Unit,
  onSaveCardToPhone: (android.content.Context) -> Unit,
  onShareCardToPhone: (android.content.Context) -> Unit,
  onPrintCard: (android.content.Context) -> Unit,
  onExportNistJson: (android.content.Context) -> Unit,
) {
  val context = LocalContext.current
  val snackbarHostState = remember { SnackbarHostState() }

  LaunchedEffect(state.snackbarMessage) {
    val msg = state.snackbarMessage
    if (msg != null) {
      snackbarHostState.showSnackbar(msg)
      onClearSnackbar()
    }
  }

  // Handle back press when on Official Card tab or dialog
  BackHandler(enabled = state.currentTab == MainTab.OFFICIAL_CARD) {
    onSelectTab(MainTab.SCANNER)
  }

  val capturedCount = state.cardData.scans.size

  BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
    val isExpandedScreen = maxWidth >= 840.dp

    Scaffold(
      containerColor = MaterialTheme.colorScheme.background,
      snackbarHost = { SnackbarHost(hostState = snackbarHostState) },
      topBar = {
        SeniorHeader(
          voiceEnabled = state.voiceEnabled,
          isSpeaking = state.isSpeaking,
          highContrastLight = state.highContrastLight,
          textScale = state.textScale,
          onToggleVoice = onToggleVoice,
          onToggleContrast = onToggleContrast,
          onCycleTextSize = onCycleTextSize,
          onOpenHelp = onOpenHelp,
        )
      },
      bottomBar = {
        if (!isExpandedScreen) {
          NavigationBar(
            windowInsets = WindowInsets.navigationBars,
            containerColor = MaterialTheme.colorScheme.surface,
          ) {
            NavigationBarItem(
              selected = state.currentTab == MainTab.SCANNER,
              onClick = { onSelectTab(MainTab.SCANNER) },
              icon = {
                Icon(
                  imageVector = Icons.Default.CameraAlt,
                  contentDescription = stringResource(R.string.tab_scanner),
                )
              },
              label = {
                Text(
                  text = stringResource(R.string.tab_scanner),
                  style = MaterialTheme.typography.labelLarge,
                )
              },
              modifier = Modifier.testTag("nav_scanner_tab"),
            )

            NavigationBarItem(
              selected = state.currentTab == MainTab.OFFICIAL_CARD,
              onClick = { onSelectTab(MainTab.OFFICIAL_CARD) },
              icon = {
                BadgedBox(
                  badge = {
                    if (capturedCount > 0) {
                      Badge { Text("$capturedCount") }
                    }
                  }
                ) {
                  Icon(
                    imageVector = Icons.Default.Badge,
                    contentDescription = stringResource(R.string.tab_official_card),
                  )
                }
              },
              label = {
                Text(
                  text = stringResource(R.string.tab_official_card),
                  style = MaterialTheme.typography.labelLarge,
                )
              },
              modifier = Modifier.testTag("nav_official_card_tab"),
            )
          }
        }
      },
    ) { innerPadding ->
      Row(
        modifier = Modifier.fillMaxSize().padding(innerPadding)
      ) {
        if (isExpandedScreen) {
          NavigationRail(
            modifier = Modifier.fillMaxHeight(),
            containerColor = MaterialTheme.colorScheme.surface,
          ) {
            NavigationRailItem(
              selected = state.currentTab == MainTab.SCANNER,
              onClick = { onSelectTab(MainTab.SCANNER) },
              icon = {
                Icon(
                  imageVector = Icons.Default.CameraAlt,
                  contentDescription = stringResource(R.string.tab_scanner),
                )
              },
              label = { Text(stringResource(R.string.tab_scanner)) },
              modifier = Modifier.testTag("rail_scanner_tab"),
            )
            NavigationRailItem(
              selected = state.currentTab == MainTab.OFFICIAL_CARD,
              onClick = { onSelectTab(MainTab.OFFICIAL_CARD) },
              icon = {
                BadgedBox(
                  badge = {
                    if (capturedCount > 0) {
                      Badge { Text("$capturedCount") }
                    }
                  }
                ) {
                  Icon(
                    imageVector = Icons.Default.Badge,
                    contentDescription = stringResource(R.string.tab_official_card),
                  )
                }
              },
              label = { Text(stringResource(R.string.tab_official_card)) },
              modifier = Modifier.testTag("rail_official_card_tab"),
            )
          }
        }

        Box(
          modifier =
            Modifier.weight(1f)
              .fillMaxHeight()
              .verticalScroll(rememberScrollState())
              .padding(16.dp),
          contentAlignment = Alignment.TopCenter,
        ) {
          Column(
            modifier = Modifier.fillMaxWidth().widthIn(max = 680.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp),
          ) {
            when (state.currentTab) {
              MainTab.SCANNER -> {
                ScannerTabContent(
                  state = state,
                  onSelectSlot = onSelectSlot,
                  onAnalysisUpdate = onAnalysisUpdate,
                  onToggleAutoCapture = onToggleAutoCapture,
                  onToggleTorch = onToggleTorch,
                  onBitmapCaptured = onBitmapCaptured,
                  onAssistedRecovery = onAssistedRecovery,
                  onLoadDemoScans = onLoadDemoScans,
                )
              }
              MainTab.OFFICIAL_CARD -> {
                OfficialCardScreen(
                  cardData = state.cardData,
                  renderedCardBitmap = state.renderedCardBitmap,
                  isGeneratingCard = state.isGeneratingCard,
                  onBackToScanner = { onSelectTab(MainTab.SCANNER) },
                  onSelectSlotToScan = onSelectSlot,
                  onUpdateCitizenInfo = onUpdateCitizenInfo,
                  onSaveToGallery = { onSaveCardToPhone(context) },
                  onShareCard = { onShareCardToPhone(context) },
                  onPrintCard = { onPrintCard(context) },
                  onExportNistJson = { onExportNistJson(context) },
                )
              }
            }
          }
        }
      }
    }
  }

  state.activeReviewBiometric?.let { reviewed ->
    EnhancementModal(
      biometric = reviewed,
      onAccept = onAcceptEnhanced,
      onRetake = onDismissReview,
    )
  }

  if (state.isHelpOpen) {
    SeniorGuideDialog(
      onDismiss = onCloseHelp,
      onListenGuide = onListenGuide,
    )
  }
}

@Composable
private fun ScannerTabContent(
  state: BiometricUiState,
  onSelectSlot: (Int) -> Unit,
  onAnalysisUpdate: (Int, Int) -> Unit,
  onToggleAutoCapture: () -> Unit,
  onToggleTorch: () -> Unit,
  onBitmapCaptured: (android.graphics.Bitmap) -> Unit,
  onAssistedRecovery: () -> Unit,
  onLoadDemoScans: () -> Unit,
) {
  // Quick Demo Pre-seed Button
  OutlinedButton(
    onClick = onLoadDemoScans,
    modifier =
      Modifier.fillMaxWidth()
        .minimumInteractiveComponentSize()
        .testTag("load_demo_scans_button"),
    shape = RoundedCornerShape(16.dp),
    border = BorderStroke(1.5.dp, MaterialTheme.colorScheme.tertiary),
  ) {
    Icon(
      imageVector = Icons.Default.AutoAwesome,
      contentDescription = null,
      tint = MaterialTheme.colorScheme.tertiary,
      modifier = Modifier.size(20.dp),
    )
    Spacer(modifier = Modifier.width(8.dp))
    Text(
      text = "Load Senior Demo Scans (Preview 10-Print Card)",
      style = MaterialTheme.typography.labelLarge,
      color = MaterialTheme.colorScheme.tertiary,
    )
  }

  // Finger Selector Carousel
  Surface(
    shape = RoundedCornerShape(22.dp),
    color = MaterialTheme.colorScheme.surface,
    border = BorderStroke(1.5.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.5f)),
  ) {
    Column(
      modifier = Modifier.fillMaxWidth().padding(14.dp),
      verticalArrangement = Arrangement.spacedBy(10.dp),
    ) {
      Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
      ) {
        Text(
          text = "SELECT FINGER TO SCAN",
          style = MaterialTheme.typography.labelMedium,
          color = MaterialTheme.colorScheme.onSurfaceVariant,
          fontWeight = FontWeight.Bold,
        )
        Text(
          text = "Slot ${state.selectedSlotIndex + 1} of 10",
          style = MaterialTheme.typography.labelMedium,
          color = MaterialTheme.colorScheme.primary,
          fontWeight = FontWeight.Bold,
        )
      }

      LazyRow(
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        contentPadding = PaddingValues(horizontal = 2.dp),
      ) {
        itemsIndexed(FINGER_SLOTS) { index, slot ->
          val isCurrent = index == state.selectedSlotIndex
          val isDone = state.cardData.scans.containsKey(slot.id)
          FingerSlotChip(
            shortName = slot.shortName,
            fingerId = slot.id,
            isCurrent = isCurrent,
            isDone = isDone,
            onClick = { onSelectSlot(index) },
          )
        }
      }
    }
  }

  // CameraX Guided Viewfinder
  CameraViewfinderCard(
    currentSlot = state.currentSlot,
    analysisState = state.analysisState,
    autoCaptureEnabled = state.autoCaptureEnabled,
    isTorchOn = state.isTorchOn,
    isProcessing = state.isProcessing,
    onAnalysisUpdate = onAnalysisUpdate,
    onToggleAutoCapture = onToggleAutoCapture,
    onToggleTorch = onToggleTorch,
    onBitmapCaptured = onBitmapCaptured,
    onAssistedRecovery = onAssistedRecovery,
  )

  // Local Privacy Shield Card
  Surface(
    shape = RoundedCornerShape(20.dp),
    color = MaterialTheme.colorScheme.secondaryContainer,
  ) {
    Row(
      modifier = Modifier.fillMaxWidth().padding(14.dp),
      verticalAlignment = Alignment.CenterVertically,
      horizontalArrangement = Arrangement.spacedBy(12.dp),
    ) {
      Icon(
        imageVector = Icons.Default.Shield,
        contentDescription = null,
        tint = MaterialTheme.colorScheme.secondary,
        modifier = Modifier.size(28.dp),
      )
      Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
        Text(
          text = stringResource(R.string.privacy_shield_title),
          style = MaterialTheme.typography.titleMedium,
          color = MaterialTheme.colorScheme.onSecondaryContainer,
        )
        Text(
          text = stringResource(R.string.privacy_shield_body),
          style = MaterialTheme.typography.bodyMedium,
          color = MaterialTheme.colorScheme.onSecondaryContainer.copy(alpha = 0.9f),
        )
      }
    }
  }
}

@Composable
private fun FingerSlotChip(
  shortName: String,
  fingerId: FingerId,
  isCurrent: Boolean,
  isDone: Boolean,
  onClick: () -> Unit,
) {
  val bgColor =
    when {
      isCurrent -> MaterialTheme.colorScheme.primary
      isDone -> MaterialTheme.colorScheme.secondaryContainer
      else -> MaterialTheme.colorScheme.surfaceVariant
    }
  val contentColor =
    when {
      isCurrent -> MaterialTheme.colorScheme.onPrimary
      isDone -> MaterialTheme.colorScheme.onSecondaryContainer
      else -> MaterialTheme.colorScheme.onSurface
    }
  val borderColor =
    when {
      isCurrent -> MaterialTheme.colorScheme.primary
      isDone -> MaterialTheme.colorScheme.secondary
      else -> MaterialTheme.colorScheme.outline.copy(alpha = 0.4f)
    }

  Surface(
    onClick = onClick,
    modifier = Modifier.minimumInteractiveComponentSize().testTag("finger_chip_${fingerId.code}"),
    shape = RoundedCornerShape(14.dp),
    color = bgColor,
    border = BorderStroke(1.5.dp, borderColor),
  ) {
    Column(
      modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp),
      horizontalAlignment = Alignment.CenterHorizontally,
    ) {
      Row(verticalAlignment = Alignment.CenterVertically) {
        Text(
          text = shortName,
          style = MaterialTheme.typography.labelLarge,
          color = contentColor,
        )
        if (isDone) {
          Spacer(modifier = Modifier.width(4.dp))
          Icon(
            imageVector = Icons.Default.CheckCircle,
            contentDescription = "Captured",
            tint = if (isCurrent) contentColor else MaterialTheme.colorScheme.secondary,
            modifier = Modifier.size(16.dp),
          )
        }
      }
      Text(
        text = if (isDone) "Captured" else "Ready",
        style = MaterialTheme.typography.labelMedium,
        color = contentColor.copy(alpha = 0.85f),
      )
    }
  }
}
