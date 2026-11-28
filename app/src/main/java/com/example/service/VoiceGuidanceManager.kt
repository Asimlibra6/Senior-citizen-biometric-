package com.example.service

import android.content.Context
import android.os.Bundle
import android.speech.tts.TextToSpeech
import android.speech.tts.UtteranceProgressListener
import java.util.Locale
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

class VoiceGuidanceManager(context: Context) {

  private var tts: TextToSpeech? = null
  private var isReady = false
  private var pendingText: String? = null

  private val _isEnabled = MutableStateFlow(true)
  val isEnabled: StateFlow<Boolean> = _isEnabled.asStateFlow()

  private val _isSpeaking = MutableStateFlow(false)
  val isSpeaking: StateFlow<Boolean> = _isSpeaking.asStateFlow()

  init {
    tts =
      TextToSpeech(context.applicationContext) { status ->
        if (status == TextToSpeech.SUCCESS) {
          tts?.language = Locale.US
          tts?.setSpeechRate(0.84f) // Calm, unhurried senior cadence
          tts?.setPitch(1.0f)
          isReady = true
          tts?.setOnUtteranceProgressListener(
            object : UtteranceProgressListener() {
              override fun onStart(utteranceId: String?) {
                _isSpeaking.value = true
              }

              override fun onDone(utteranceId: String?) {
                _isSpeaking.value = false
              }

              @Deprecated("Deprecated in Java")
              override fun onError(utteranceId: String?) {
                _isSpeaking.value = false
              }
            }
          )
          pendingText?.let { text ->
            pendingText = null
            speak(text)
          }
        }
      }
  }

  fun setEnabled(enabled: Boolean) {
    _isEnabled.value = enabled
    if (!enabled) {
      stop()
    } else {
      speak("Voice guide turned on.")
    }
  }

  fun speak(text: String) {
    if (!_isEnabled.value) return
    if (!isReady) {
      pendingText = text
      return
    }
    val params = Bundle()
    tts?.speak(text, TextToSpeech.QUEUE_FLUSH, params, "senior_guide_${System.currentTimeMillis()}")
  }

  fun stop() {
    tts?.stop()
    _isSpeaking.value = false
  }

  fun shutdown() {
    tts?.stop()
    tts?.shutdown()
    tts = null
  }
}
