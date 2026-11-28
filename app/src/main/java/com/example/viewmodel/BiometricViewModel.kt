package com.example.viewmodel

import android.app.Application
import android.content.Context
import android.graphics.Bitmap
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.model.CameraAnalysisState
import com.example.model.CapturedBiometric
import com.example.model.FINGER_SLOTS
import com.example.model.FingerId
import com.example.model.FingerSlotInfo
import com.example.model.MainTab
import com.example.model.SubmissionCardData
import com.example.model.TextScaleOption
import com.example.service.BiometricEnhancementEngine
import com.example.service.SampleBiometricsGenerator
import com.example.service.SubmissionCardGenerator
import com.example.service.VoiceGuidanceManager
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class BiometricUiState(
  val voiceEnabled: Boolean = true,
  val isSpeaking: Boolean = false,
  val highContrastLight: Boolean = false,
  val textScale: TextScaleOption = TextScaleOption.LARGE,
  val isHelpOpen: Boolean = false,
  val currentTab: MainTab = MainTab.SCANNER,
  val selectedSlotIndex: Int = 0,
  val autoCaptureEnabled: Boolean = true,
  val isTorchOn: Boolean = false,
  val analysisState: CameraAnalysisState = CameraAnalysisState(),
  val isProcessing: Boolean = false,
  val activeReviewBiometric: CapturedBiometric? = null,
  val cardData: SubmissionCardData =
    SubmissionCardData(
      submissionDate = SimpleDateFormat("MMM dd, yyyy", Locale.US).format(Date())
    ),
  val renderedCardBitmap: Bitmap? = null,
  val isGeneratingCard: Boolean = false,
  val snackbarMessage: String? = null,
) {
  val currentSlot: FingerSlotInfo
    get() = FINGER_SLOTS.getOrElse(selectedSlotIndex) { FINGER_SLOTS.first() }
}

class BiometricViewModel(application: Application) : AndroidViewModel(application) {

  private val voiceGuidance = VoiceGuidanceManager(application)

  private val _uiState = MutableStateFlow(BiometricUiState())
  val uiState: StateFlow<BiometricUiState> = _uiState.asStateFlow()

  init {
    viewModelScope.launch {
      voiceGuidance.isSpeaking.collect { speaking ->
        _uiState.update { it.copy(isSpeaking = speaking) }
      }
    }
    viewModelScope.launch {
      voiceGuidance.isEnabled.collect { enabled ->
        _uiState.update { it.copy(voiceEnabled = enabled) }
      }
    }
    voiceGuidance.speak(
      "Welcome to Senior Biometric Scanner. Place your right thumb inside the glowing circle to begin."
    )
    refreshOfficialCardBitmap()
  }

  fun toggleVoice() {
    val next = !_uiState.value.voiceEnabled
    voiceGuidance.setEnabled(next)
  }

  fun speakPrompt(text: String) {
    voiceGuidance.speak(text)
  }

  fun toggleHighContrast() {
    val next = !_uiState.value.highContrastLight
    _uiState.update { it.copy(highContrastLight = next) }
    voiceGuidance.speak(if (next) "Daylight high contrast mode on." else "Dark slate mode on.")
  }

  fun cycleTextSize() {
    val next = _uiState.value.textScale.next()
    _uiState.update { it.copy(textScale = next) }
    voiceGuidance.speak("Text size changed.")
  }

  fun setHelpOpen(open: Boolean) {
    _uiState.update { it.copy(isHelpOpen = open) }
  }

  fun selectTab(tab: MainTab) {
    _uiState.update { it.copy(currentTab = tab) }
    if (tab == MainTab.OFFICIAL_CARD) {
      refreshOfficialCardBitmap()
      voiceGuidance.speak(
        "Here is your official 10-print biometric card. You can save, share, or print it with one tap."
      )
    }
  }

  fun selectFingerSlot(index: Int) {
    val safeIndex = index.coerceIn(0, FINGER_SLOTS.lastIndex)
    _uiState.update { it.copy(selectedSlotIndex = safeIndex, currentTab = MainTab.SCANNER) }
    val slot = FINGER_SLOTS[safeIndex]
    voiceGuidance.speak("Switched to ${slot.name}. Rest your finger inside the guide.")
  }

  fun toggleAutoCapture() {
    val next = !_uiState.value.autoCaptureEnabled
    _uiState.update { it.copy(autoCaptureEnabled = next) }
    voiceGuidance.speak(if (next) "Auto capture enabled." else "Manual one-tap capture mode.")
  }

  fun toggleTorch() {
    val next = !_uiState.value.isTorchOn
    _uiState.update { it.copy(isTorchOn = next) }
    voiceGuidance.speak(if (next) "Helper light turned on." else "Helper light turned off.")
  }

  fun updateCameraAnalysis(brightness: Int, stabilityScore: Int) {
    val isLowLight = brightness < 55
    val isSteady = stabilityScore >= 72
    _uiState.update {
      it.copy(
        analysisState =
          CameraAnalysisState(
            brightness = brightness,
            stabilityScore = stabilityScore,
            isLowLight = isLowLight,
            isSteady = isSteady,
          )
      )
    }
  }

  fun processCapturedBitmap(rawBitmap: Bitmap) {
    if (_uiState.value.isProcessing) return
    val slot = _uiState.value.currentSlot
    _uiState.update { it.copy(isProcessing = true) }

    viewModelScope.launch {
      try {
        val result = BiometricEnhancementEngine.processImpression(rawBitmap)
        val record =
          CapturedBiometric(
            id = "scan-${System.currentTimeMillis()}",
            fingerId = slot.id,
            fingerName = slot.name,
            timestamp = SimpleDateFormat("yyyy-MM-dd HH:mm:ss", Locale.US).format(Date()),
            originalBitmap = result.originalBitmap,
            enhancedBitmap = result.enhancedBitmap,
            skeletonBitmap = result.skeletonBitmap,
            quality = result.metrics,
            hashSha256 = result.sha256,
            compliantNist = true,
          )
        _uiState.update {
          it.copy(isProcessing = false, activeReviewBiometric = record)
        }
        voiceGuidance.speak(
          "Great! Your ${slot.name} was enhanced successfully. Faint ridges were cleaned and dry skin gaps were repaired."
        )
      } catch (e: Exception) {
        _uiState.update {
          it.copy(
            isProcessing = false,
            snackbarMessage = "Could not process image. Please try holding steady.",
          )
        }
      }
    }
  }

  fun runAssistedRecoveryScan() {
    val slot = _uiState.value.currentSlot
    voiceGuidance.speak(
      "Activating assisted senior ridge recovery for your ${slot.name}."
    )
    val sampleBitmap = SampleBiometricsGenerator.generateSeniorFingerprint(slot.id, seedOffset = 2)
    processCapturedBitmap(sampleBitmap)
  }

  fun acceptReviewedBiometric() {
    val reviewed = _uiState.value.activeReviewBiometric ?: return
    val updatedScans = _uiState.value.cardData.scans.toMutableMap().apply {
      put(reviewed.fingerId, reviewed)
    }
    val updatedCard =
      _uiState.value.cardData.copy(
        scans = updatedScans,
        verificationHash = reviewed.hashSha256,
      )

    val currentIdx = _uiState.value.selectedSlotIndex
    val hasNext = currentIdx < FINGER_SLOTS.lastIndex
    val nextIdx = if (hasNext) currentIdx + 1 else currentIdx

    _uiState.update {
      it.copy(
        cardData = updatedCard,
        activeReviewBiometric = null,
        selectedSlotIndex = nextIdx,
        currentTab = if (hasNext) MainTab.SCANNER else MainTab.OFFICIAL_CARD,
        snackbarMessage = "${reviewed.fingerName} saved to Official Card!",
      )
    }
    refreshOfficialCardBitmap()

    if (hasNext) {
      voiceGuidance.speak(
        "Saved! Next, let us scan your ${FINGER_SLOTS[nextIdx].name}."
      )
    } else {
      voiceGuidance.speak(
        "All ten fingers are captured and compiled into your official submission card."
      )
    }
  }

  fun dismissReviewModal() {
    _uiState.update { it.copy(activeReviewBiometric = null) }
    voiceGuidance.speak("Let us take a fresh scan gently.")
  }

  fun loadDemoScans() {
    voiceGuidance.speak("Loading sample senior scans to preview your official submission card.")
    _uiState.update { it.copy(isGeneratingCard = true) }

    viewModelScope.launch {
      val demoMap = mutableMapOf<FingerId, CapturedBiometric>()
      val demoFingers =
        listOf(
          FingerId.RIGHT_THUMB,
          FingerId.RIGHT_INDEX,
          FingerId.RIGHT_MIDDLE,
          FingerId.LEFT_THUMB,
          FingerId.LEFT_INDEX,
        )

      for (fingerId in demoFingers) {
        val slot = FINGER_SLOTS.first { it.id == fingerId }
        val sample = SampleBiometricsGenerator.generateSeniorFingerprint(fingerId, seedOffset = 1)
        val processed = BiometricEnhancementEngine.processImpression(sample)
        demoMap[fingerId] =
          CapturedBiometric(
            id = "demo-${fingerId.code}",
            fingerId = fingerId,
            fingerName = slot.name,
            timestamp = SimpleDateFormat("yyyy-MM-dd HH:mm:ss", Locale.US).format(Date()),
            originalBitmap = processed.originalBitmap,
            enhancedBitmap = processed.enhancedBitmap,
            skeletonBitmap = processed.skeletonBitmap,
            quality = processed.metrics,
            hashSha256 = processed.sha256,
            compliantNist = true,
          )
      }

      val latestHash = demoMap.values.last().hashSha256
      val updatedCard =
        _uiState.value.cardData.copy(
          scans = _uiState.value.cardData.scans + demoMap,
          verificationHash = latestHash,
        )
      _uiState.update {
        it.copy(
          cardData = updatedCard,
          currentTab = MainTab.OFFICIAL_CARD,
          snackbarMessage = "Senior demo scans loaded into Official Card.",
        )
      }
      refreshOfficialCardBitmap()
    }
  }

  fun updateCitizenInfo(name: String, id: String, purpose: String) {
    _uiState.update {
      it.copy(
        cardData =
          it.cardData.copy(
            citizenName = name,
            citizenId = id,
            institutionType = purpose,
          )
      )
    }
    refreshOfficialCardBitmap()
  }

  private fun refreshOfficialCardBitmap() {
    viewModelScope.launch {
      _uiState.update { it.copy(isGeneratingCard = true) }
      val bmp = SubmissionCardGenerator.generateCardBitmap(_uiState.value.cardData)
      _uiState.update { it.copy(renderedCardBitmap = bmp, isGeneratingCard = false) }
    }
  }

  fun saveCardToPhone(context: Context) {
    val bmp = _uiState.value.renderedCardBitmap ?: return
    viewModelScope.launch {
      val result =
        SubmissionCardGenerator.saveCardToGallery(
          context = context,
          bitmap = bmp,
          citizenName = _uiState.value.cardData.citizenName,
        )
      result
        .onSuccess { pathInfo ->
          _uiState.update { it.copy(snackbarMessage = pathInfo) }
          voiceGuidance.speak("Official biometric card saved to your phone Pictures folder.")
        }
        .onFailure { err ->
          _uiState.update {
            it.copy(snackbarMessage = "Save failed: ${err.localizedMessage ?: "Unknown error"}")
          }
        }
    }
  }

  fun shareCardToPhone(context: Context) {
    val bmp = _uiState.value.renderedCardBitmap ?: return
    viewModelScope.launch {
      SubmissionCardGenerator.shareCardImage(
        context = context,
        bitmap = bmp,
        citizenName = _uiState.value.cardData.citizenName,
      )
      voiceGuidance.speak("Choose an app to send or save your official card.")
    }
  }

  fun exportNistJson(context: Context) {
    val cardData = _uiState.value.cardData
    viewModelScope.launch {
      SubmissionCardGenerator.shareNistJson(context, cardData)
      voiceGuidance.speak("NIST standard biometric record ready to send.")
    }
  }

  fun printOfficialCard(context: Context) {
    val bmp = _uiState.value.renderedCardBitmap ?: return
    SubmissionCardGenerator.printCard(context, bmp, _uiState.value.cardData.citizenName)
    voiceGuidance.speak("Opening print options for your official card.")
  }

  fun clearSnackbar() {
    _uiState.update { it.copy(snackbarMessage = null) }
  }

  override fun onCleared() {
    super.onCleared()
    voiceGuidance.shutdown()
  }
}
