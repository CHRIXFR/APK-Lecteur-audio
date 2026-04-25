package com.chjeu.lecteuraudio.speech

import android.content.Context
import android.content.Intent
import android.speech.tts.TextToSpeech
import android.speech.tts.UtteranceProgressListener
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import java.util.Locale

class NativeSpeechController(
    private val context: Context,
) {
    private var textToSpeech: TextToSpeech? = null
    private var initialized = false
    private var preferences = SpeechPreferences()
    private var utterances: List<String> = emptyList()
    private var currentIndex = 0

    private val mutableState = MutableStateFlow<SpeechPlaybackState>(SpeechPlaybackState.Idle)
    val state: StateFlow<SpeechPlaybackState> = mutableState.asStateFlow()

    private val mutableVoices = MutableStateFlow<List<SpeechVoice>>(emptyList())
    val voices: StateFlow<List<SpeechVoice>> = mutableVoices.asStateFlow()

    private val mutableProgress = MutableStateFlow(SpeechProgress())
    val progress: StateFlow<SpeechProgress> = mutableProgress.asStateFlow()

    init {
        textToSpeech = TextToSpeech(context.applicationContext) { status -> onTtsInitialized(status) }
    }

    private fun onTtsInitialized(status: Int) {
        initialized = status == TextToSpeech.SUCCESS
        val tts = textToSpeech ?: return
        tts.setOnUtteranceProgressListener(object : UtteranceProgressListener() {
            override fun onStart(utteranceId: String?) = Unit

            override fun onDone(utteranceId: String?) {
                speakNextFromQueue()
            }

            @Deprecated("Deprecated in Android API")
            override fun onError(utteranceId: String?) {
                mutableState.value = SpeechPlaybackState.Error("Erreur du moteur vocal natif.")
            }

            override fun onError(utteranceId: String?, errorCode: Int) {
                mutableState.value = SpeechPlaybackState.Error("Erreur TTS native: $errorCode")
            }
        })
        refreshVoices()
        applyPreferences(preferences)
    }

    fun applyPreferences(next: SpeechPreferences) {
        preferences = next.normalized()
        val tts = textToSpeech ?: return
        tts.setSpeechRate(preferences.speed)
        tts.setPitch(preferences.pitch)
        tts.language = Locale.forLanguageTag(preferences.languageTag)
        val selectedVoice = tts.voices?.firstOrNull { it.name == preferences.voiceId }
        if (selectedVoice != null) {
            tts.voice = selectedVoice
        }
    }

    fun speak(text: String, startIndex: Int = 0) {
        if (!initialized) {
            mutableState.value = SpeechPlaybackState.Error("Le moteur vocal natif n'est pas encore prêt.")
            return
        }

        utterances = text
            .splitToSequence(Regex("(?<=[.!?])\\s+|\\n+"))
            .map { it.trim() }
            .filter { it.isNotBlank() }
            .flatMap { it.chunked(TextToSpeech.getMaxSpeechInputLength().coerceAtMost(MAX_UTTERANCE_LENGTH)) }
            .toList()

        currentIndex = startIndex.coerceIn(0, utterances.lastIndex.coerceAtLeast(0))
        mutableProgress.value = SpeechProgress(currentIndex)
        speakCurrent(flush = true)
    }

    fun pause() {
        textToSpeech?.stop()
        mutableState.value = mutableState.value.paused()
    }

    fun stop() {
        textToSpeech?.stop()
        utterances = emptyList()
        currentIndex = 0
        mutableState.value = SpeechPlaybackState.Idle
    }

    fun next() {
        if (utterances.isEmpty()) return
        currentIndex = (currentIndex + 1).coerceAtMost(utterances.lastIndex)
        mutableProgress.value = SpeechProgress(currentIndex)
        speakCurrent(flush = true)
    }

    fun previous() {
        if (utterances.isEmpty()) return
        currentIndex = (currentIndex - 1).coerceAtLeast(0)
        mutableProgress.value = SpeechProgress(currentIndex)
        speakCurrent(flush = true)
    }

    fun requestInstallVoiceData() {
        runCatching {
            context.startActivity(Intent(TextToSpeech.Engine.ACTION_INSTALL_TTS_DATA).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK))
        }.onFailure {
            mutableState.value = SpeechPlaybackState.Error("Aucun ecran systeme d'installation de voix n'est disponible.")
        }
    }

    fun shutdown() {
        textToSpeech?.stop()
        textToSpeech?.shutdown()
        textToSpeech = null
    }

    private fun speakNextFromQueue() {
        if (currentIndex >= utterances.lastIndex) {
            mutableState.value = SpeechPlaybackState.Idle
            return
        }
        currentIndex += 1
        mutableProgress.value = SpeechProgress(currentIndex)
        speakCurrent(flush = false)
    }

    private fun speakCurrent(flush: Boolean) {
        val tts = textToSpeech ?: return
        val utterance = utterances.getOrNull(currentIndex) ?: return
        mutableProgress.value = SpeechProgress(currentIndex)
        mutableState.value = SpeechPlaybackState.Playing(utterance)
        tts.speak(
            utterance,
            if (flush) TextToSpeech.QUEUE_FLUSH else TextToSpeech.QUEUE_ADD,
            null,
            "epub-$currentIndex",
        )
    }

    private fun refreshVoices() {
        val voices = textToSpeech?.voices.orEmpty()
        mutableVoices.value = voices
            .filterNot { it.isNetworkConnectionRequired }
            .map { SpeechVoice(id = it.name, label = it.name, languageTag = it.locale.toLanguageTag()) }
            .sortedWith(compareBy({ it.languageTag }, { it.label }))
    }

    private companion object {
        const val MAX_UTTERANCE_LENGTH = 3_500
    }
}

data class SpeechVoice(
    val id: String,
    val label: String,
    val languageTag: String,
)
