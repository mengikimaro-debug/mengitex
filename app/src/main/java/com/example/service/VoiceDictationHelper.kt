package com.example.service

import android.Manifest
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Bundle
import android.os.Handler
import android.os.Looper
import android.speech.RecognitionListener
import android.speech.RecognizerIntent
import android.speech.SpeechRecognizer
import androidx.core.content.ContextCompat
import com.example.ui.i18n.AppLanguage
import java.util.Locale

/**
 * Reliable Android SpeechRecognizer controller for hands-free SMS voice-to-text dictation.
 * - Preserves partial transcripts so tapping Stop commits spoken words instead of discarding them.
 * - Automatically retries with device default / English if sw-TZ isn't installed on the device.
 * - Exposes [onRequestSystemFallback] so screens can launch Android's built-in voice popup
 *   (ACTION_RECOGNIZE_SPEECH) whenever inline recognition is unavailable or fails.
 */
class VoiceDictationHelper(
    private val context: Context,
    private val onListeningChanged: (Boolean) -> Unit,
    private val onRmsLevelChanged: (Float) -> Unit,
    private val onPartialTranscript: (String) -> Unit,
    private val onFinalTranscript: (String) -> Unit,
    private val onError: (String) -> Unit,
    private val onRequestSystemFallback: (() -> Unit)? = null
) {
    private val mainHandler = Handler(Looper.getMainLooper())
    private var recognizer: SpeechRecognizer? = null
    private var lastPartialTranscript: String = ""
    private var committedThisSession: Boolean = false
    private var triedLocaleFallback: Boolean = false
    private var activeLanguage: AppLanguage = AppLanguage.SW
    private var pendingCommitRunnable: Runnable? = null

    fun startListening(language: AppLanguage) {
        activeLanguage = language
        triedLocaleFallback = false
        lastPartialTranscript = ""
        committedThisSession = false

        if (!hasMicrophonePermission(context)) {
            onError(
                if (language == AppLanguage.EN) "Microphone permission is required for voice-to-text."
                else "Ruhusa ya Maikrofoni (Mic) inahitajika kubadilisha sauti kuwa SMS."
            )
            return
        }

        if (!SpeechRecognizer.isRecognitionAvailable(context)) {
            if (onRequestSystemFallback != null) {
                onRequestSystemFallback.invoke()
            } else {
                onError(
                    if (language == AppLanguage.EN) "Speech recognition service is unavailable on this device."
                    else "Huduma ya kutambua sauti haipatikani kwenye simu hii."
                )
            }
            return
        }

        startWithLocale(primaryLocaleFor(language), language)
    }

    private fun primaryLocaleFor(language: AppLanguage): String {
        return if (language == AppLanguage.SW) "sw-TZ" else "en-US"
    }

    private fun startWithLocale(localeTag: String, language: AppLanguage) {
        cancelInternal(notifyStopped = false)
        clearPendingCommit()

        val sr = runCatching { SpeechRecognizer.createSpeechRecognizer(context) }.getOrNull()
        if (sr == null) {
            onListeningChanged(false)
            onRmsLevelChanged(0f)
            if (onRequestSystemFallback != null) {
                onRequestSystemFallback.invoke()
            } else {
                onError(
                    if (language == AppLanguage.EN) "Could not start microphone recognition."
                    else "Imeshindwa kuanzisha maikrofoni. Jaribu tena."
                )
            }
            return
        }

        recognizer = sr
        sr.setRecognitionListener(object : RecognitionListener {
            override fun onReadyForSpeech(params: Bundle?) {
                onListeningChanged(true)
            }

            override fun onBeginningOfSpeech() {
                onListeningChanged(true)
            }

            override fun onRmsChanged(rmsdB: Float) {
                val normalized = ((rmsdB + 2f) / 12f).coerceIn(0.08f, 1f)
                onRmsLevelChanged(normalized)
            }

            override fun onBufferReceived(buffer: ByteArray?) = Unit

            override fun onEndOfSpeech() {
                // Keep listening state briefly off only after RMS resets; wait for onResults.
                onRmsLevelChanged(0f)
            }

            override fun onError(error: Int) {
                clearPendingCommit()
                onListeningChanged(false)
                onRmsLevelChanged(0f)

                // If user already spoke words before timeout/no-match, keep them!
                if (lastPartialTranscript.isNotBlank() && !committedThisSession) {
                    commitTranscript(lastPartialTranscript)
                    destroyRecognizerOnly()
                    return
                }

                // Auto-retry with device default locale if sw-TZ isn't supported/downloaded
                if ((error == SpeechRecognizer.ERROR_LANGUAGE_NOT_SUPPORTED ||
                        error == SpeechRecognizer.ERROR_LANGUAGE_UNAVAILABLE) &&
                    !triedLocaleFallback
                ) {
                    triedLocaleFallback = true
                    val fallbackLocale = Locale.getDefault().toLanguageTag().ifBlank { "en-US" }
                    val retryTag = if (fallbackLocale.equals(localeTag, ignoreCase = true)) "en-US" else fallbackLocale
                    startWithLocale(retryTag, language)
                    return
                }

                destroyRecognizerOnly()

                when (error) {
                    SpeechRecognizer.ERROR_NO_MATCH,
                    SpeechRecognizer.ERROR_SPEECH_TIMEOUT -> {
                        onError(
                            if (language == AppLanguage.EN) "No speech heard. Tap Mic and speak clearly."
                            else "Hakuna sauti iliyosikika. Gusa Mic na ongea kwa sauti ya wazi."
                        )
                    }
                    SpeechRecognizer.ERROR_NETWORK,
                    SpeechRecognizer.ERROR_NETWORK_TIMEOUT -> {
                        if (onRequestSystemFallback != null) {
                            onRequestSystemFallback.invoke()
                        } else {
                            onError(
                                if (language == AppLanguage.EN) "Internet connection needed for voice recognition."
                                else "Mtandao unahitajika ili kutambua sauti."
                            )
                        }
                    }
                    SpeechRecognizer.ERROR_INSUFFICIENT_PERMISSIONS -> {
                        onError(
                            if (language == AppLanguage.EN) "Please allow Microphone permission in Settings."
                            else "Tafadhali ruhusu Maikrofoni kwenye Mipangilio."
                        )
                    }
                    SpeechRecognizer.ERROR_RECOGNIZER_BUSY,
                    SpeechRecognizer.ERROR_AUDIO,
                    SpeechRecognizer.ERROR_SERVER,
                    SpeechRecognizer.ERROR_LANGUAGE_NOT_SUPPORTED,
                    SpeechRecognizer.ERROR_LANGUAGE_UNAVAILABLE -> {
                        if (onRequestSystemFallback != null) {
                            onRequestSystemFallback.invoke()
                        } else {
                            onError(
                                if (language == AppLanguage.EN) "Voice service busy or unavailable (code $error)."
                                else "Huduma ya sauti haipatikani sasa (msimbo $error)."
                            )
                        }
                    }
                    SpeechRecognizer.ERROR_CLIENT -> Unit
                    else -> {
                        onError(
                            if (language == AppLanguage.EN) "Voice recognition stopped (code $error)."
                            else "Utambuzi wa sauti umesimama (msimbo $error)."
                        )
                    }
                }
            }

            override fun onResults(results: Bundle?) {
                clearPendingCommit()
                onListeningChanged(false)
                onRmsLevelChanged(0f)
                val matches = results?.getStringArrayList(SpeechRecognizer.RESULTS_RECOGNITION)
                val best = matches?.firstOrNull()?.trim().orEmpty().ifBlank { lastPartialTranscript }
                if (best.isNotEmpty()) {
                    commitTranscript(best)
                }
                destroyRecognizerOnly()
            }

            override fun onPartialResults(partialResults: Bundle?) {
                val partial = partialResults
                    ?.getStringArrayList(SpeechRecognizer.RESULTS_RECOGNITION)
                    ?.firstOrNull()
                    ?.trim()
                    .orEmpty()
                if (partial.isNotEmpty()) {
                    lastPartialTranscript = partial
                    onPartialTranscript(partial)
                }
            }

            override fun onEvent(eventType: Int, params: Bundle?) = Unit
        })

        val intent = Intent(RecognizerIntent.ACTION_RECOGNIZE_SPEECH).apply {
            putExtra(RecognizerIntent.EXTRA_LANGUAGE_MODEL, RecognizerIntent.LANGUAGE_MODEL_FREE_FORM)
            putExtra(RecognizerIntent.EXTRA_LANGUAGE, localeTag)
            putExtra(RecognizerIntent.EXTRA_LANGUAGE_PREFERENCE, localeTag)
            putExtra(RecognizerIntent.EXTRA_PARTIAL_RESULTS, true)
            putExtra(RecognizerIntent.EXTRA_MAX_RESULTS, 3)
            putExtra(RecognizerIntent.EXTRA_PREFER_OFFLINE, false)
            putExtra(RecognizerIntent.EXTRA_SPEECH_INPUT_COMPLETE_SILENCE_LENGTH_MILLIS, 2200L)
            putExtra(RecognizerIntent.EXTRA_SPEECH_INPUT_POSSIBLY_COMPLETE_SILENCE_LENGTH_MILLIS, 1600L)
        }

        val started = runCatching {
            onListeningChanged(true)
            sr.startListening(intent)
        }.isSuccess

        if (!started) {
            destroyRecognizerOnly()
            onListeningChanged(false)
            onRmsLevelChanged(0f)
            if (onRequestSystemFallback != null) {
                onRequestSystemFallback.invoke()
            } else {
                onError(
                    if (language == AppLanguage.EN) "Failed to open microphone dictation."
                    else "Imeshindwa kufungua maikrofoni."
                )
            }
        }
    }

    /**
     * Gracefully finishes dictation WITHOUT aborting recognition, committing any captured speech.
     */
    fun finishListening() {
        val sr = recognizer
        if (sr == null) {
            if (lastPartialTranscript.isNotBlank() && !committedThisSession) {
                commitTranscript(lastPartialTranscript)
            }
            onListeningChanged(false)
            onRmsLevelChanged(0f)
            return
        }

        runCatching { sr.stopListening() }
        onListeningChanged(false)
        onRmsLevelChanged(0f)

        // Safety commit if the engine does not emit onResults within 900ms after stopListening()
        clearPendingCommit()
        val fallbackText = lastPartialTranscript
        val commitTask = Runnable {
            if (!committedThisSession && fallbackText.isNotBlank()) {
                commitTranscript(fallbackText)
            }
            destroyRecognizerOnly()
        }
        pendingCommitRunnable = commitTask
        mainHandler.postDelayed(commitTask, 900L)
    }

    /**
     * Hard cancel (e.g., user dismissed the screen or left the conversation).
     */
    fun stopListening() {
        cancelInternal(notifyStopped = true)
    }

    private fun cancelInternal(notifyStopped: Boolean) {
        clearPendingCommit()
        runCatching {
            recognizer?.cancel()
            recognizer?.destroy()
        }
        recognizer = null
        lastPartialTranscript = ""
        if (notifyStopped) {
            onListeningChanged(false)
            onRmsLevelChanged(0f)
        }
    }

    private fun destroyRecognizerOnly() {
        runCatching { recognizer?.destroy() }
        recognizer = null
    }

    private fun clearPendingCommit() {
        pendingCommitRunnable?.let { mainHandler.removeCallbacks(it) }
        pendingCommitRunnable = null
    }

    private fun commitTranscript(text: String) {
        val clean = text.trim()
        if (clean.isEmpty() || committedThisSession) return
        committedThisSession = true
        lastPartialTranscript = ""
        onPartialTranscript("")
        onFinalTranscript(clean)
    }

    companion object {
        fun hasMicrophonePermission(context: Context): Boolean {
            return ContextCompat.checkSelfPermission(
                context,
                Manifest.permission.RECORD_AUDIO
            ) == PackageManager.PERMISSION_GRANTED
        }

        fun buildSystemVoiceIntent(language: AppLanguage): Intent {
            val localeTag = if (language == AppLanguage.SW) "sw-TZ" else "en-US"
            return Intent(RecognizerIntent.ACTION_RECOGNIZE_SPEECH).apply {
                putExtra(RecognizerIntent.EXTRA_LANGUAGE_MODEL, RecognizerIntent.LANGUAGE_MODEL_FREE_FORM)
                putExtra(RecognizerIntent.EXTRA_LANGUAGE, localeTag)
                putExtra(RecognizerIntent.EXTRA_LANGUAGE_PREFERENCE, localeTag)
                putExtra(
                    RecognizerIntent.EXTRA_PROMPT,
                    if (language == AppLanguage.SW) "Ongea ujumbe wa SMS…" else "Speak your SMS message…"
                )
            }
        }
    }
}
