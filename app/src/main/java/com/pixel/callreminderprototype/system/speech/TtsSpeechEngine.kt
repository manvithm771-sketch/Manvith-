package com.pixel.callreminderprototype.system.speech

import android.content.Context
import android.media.AudioAttributes
import android.media.Ringtone
import android.media.RingtoneManager
import android.os.Build
import android.speech.tts.TextToSpeech
import android.speech.tts.UtteranceProgressListener
import android.speech.tts.Voice
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import java.util.Locale
import java.util.UUID

class RingtonePlayer(private val context: Context) {
    private var ringtone: Ringtone? = null

    fun start() {
        stop()
        try {
            val uri = RingtoneManager.getDefaultUri(RingtoneManager.TYPE_RINGTONE)
                ?: RingtoneManager.getDefaultUri(RingtoneManager.TYPE_ALARM)
                ?: RingtoneManager.getDefaultUri(RingtoneManager.TYPE_NOTIFICATION)
            ringtone = RingtoneManager.getRingtone(context, uri)?.apply {
                audioAttributes = AudioAttributes.Builder()
                    .setUsage(AudioAttributes.USAGE_ALARM)
                    .setContentType(AudioAttributes.CONTENT_TYPE_SONIFICATION)
                    .build()
                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.P) {
                    isLooping = true
                }
                play()
            }
        } catch (_: Exception) {
            // Ignore ringtone errors on devices without audio output
        }
    }

    fun stop() {
        val active = ringtone
        ringtone = null
        try {
            if (active != null && active.isPlaying) {
                active.stop()
            } else {
                active?.stop()
            }
        } catch (_: Exception) {
        }
    }
}

enum class TtsInitState {
    INITIALIZING,
    READY,
    FAILED,
}

internal data class QueuedSpeechRequest(
    val text: String,
    val preferredVoiceName: String?,
    val onStart: () -> Unit,
    val onDone: () -> Unit,
    val onError: (String) -> Unit,
)

class TtsSpeechEngine(context: Context) {
    private val lock = Any()
    private var tts: TextToSpeech? = null
    private var pendingRequest: QueuedSpeechRequest? = null

    private val _initState = MutableStateFlow(TtsInitState.INITIALIZING)
    val initState: StateFlow<TtsInitState> = _initState.asStateFlow()

    private val _availableVoices = MutableStateFlow<List<Voice>>(emptyList())
    val availableVoices: StateFlow<List<Voice>> = _availableVoices.asStateFlow()

    init {
        try {
            tts = TextToSpeech(context.applicationContext) { status ->
                val toSpeak: QueuedSpeechRequest?
                synchronized(lock) {
                    if (status == TextToSpeech.SUCCESS) {
                        val engine = tts
                        engine?.language = Locale.US
                        engine?.setSpeechRate(0.95f)
                        engine?.setPitch(1.0f)
                        _availableVoices.value = engine?.voices
                            ?.filter { it.locale.language == "en" }
                            ?.sortedBy { it.name }
                            .orEmpty()
                        _initState.value = TtsInitState.READY
                    } else {
                        _availableVoices.value = emptyList()
                        _initState.value = TtsInitState.FAILED
                    }
                    toSpeak = pendingRequest
                    pendingRequest = null
                }
                if (toSpeak != null) {
                    if (_initState.value == TtsInitState.READY) {
                        dispatchSpeak(toSpeak)
                    } else {
                        toSpeak.onError("Text-to-speech engine unavailable on this device.")
                    }
                }
            }
        } catch (_: Throwable) {
            _initState.value = TtsInitState.FAILED
            _availableVoices.value = emptyList()
        }
    }

    fun availableEnglishVoices(): List<Voice> = _availableVoices.value

    fun speak(
        text: String,
        preferredVoiceName: String? = null,
        onStart: () -> Unit = {},
        onDone: () -> Unit = {},
        onError: (String) -> Unit = { onDone() },
    ) {
        val request = QueuedSpeechRequest(
            text = text,
            preferredVoiceName = preferredVoiceName,
            onStart = onStart,
            onDone = onDone,
            onError = onError,
        )
        val shouldDispatchNow: Boolean
        val shouldFailImmediately: Boolean
        synchronized(lock) {
            when (_initState.value) {
                TtsInitState.INITIALIZING -> {
                    pendingRequest = request
                    shouldDispatchNow = false
                    shouldFailImmediately = false
                }
                TtsInitState.FAILED -> {
                    pendingRequest = null
                    shouldDispatchNow = false
                    shouldFailImmediately = true
                }
                TtsInitState.READY -> {
                    pendingRequest = null
                    shouldDispatchNow = tts != null
                    shouldFailImmediately = tts == null
                }
            }
        }
        when {
            shouldFailImmediately -> onError("Text-to-speech engine unavailable on this device.")
            shouldDispatchNow -> dispatchSpeak(request)
        }
    }

    private fun dispatchSpeak(request: QueuedSpeechRequest) {
        val engine = synchronized(lock) { tts }
        if (engine == null) {
            request.onError("Text-to-speech engine unavailable.")
            return
        }
        try {
            if (!request.preferredVoiceName.isNullOrBlank()) {
                engine.voices?.firstOrNull { it.name == request.preferredVoiceName }?.let {
                    engine.voice = it
                }
            }
            engine.setOnUtteranceProgressListener(object : UtteranceProgressListener() {
                override fun onStart(utteranceId: String?) = request.onStart()
                override fun onDone(utteranceId: String?) = request.onDone()
                override fun onError(utteranceId: String?, errorCode: Int) =
                    request.onError("Voice playback failed (code $errorCode).")
                @Deprecated("Deprecated in Java")
                override fun onError(utteranceId: String?) =
                    request.onError("Voice playback failed.")
            })
            val result = engine.speak(
                request.text,
                TextToSpeech.QUEUE_FLUSH,
                null,
                UUID.randomUUID().toString(),
            )
            if (result == TextToSpeech.ERROR) {
                request.onError("Unable to start spoken playback.")
            }
        } catch (_: Throwable) {
            request.onError("Unable to start spoken playback.")
        }
    }

    fun stop() {
        synchronized(lock) {
            pendingRequest = null
        }
        try {
            tts?.stop()
        } catch (_: Exception) {
        }
    }

    fun shutdown() {
        synchronized(lock) {
            pendingRequest = null
            _availableVoices.value = emptyList()
            _initState.value = TtsInitState.FAILED
        }
        try {
            tts?.stop()
            tts?.shutdown()
        } catch (_: Exception) {
        } finally {
            tts = null
        }
    }
}
