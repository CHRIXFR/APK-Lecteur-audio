package com.chjeu.lecteuraudio.speech

sealed interface SpeechPlaybackState {
    data object Idle : SpeechPlaybackState
    data class Playing(val utterance: String) : SpeechPlaybackState
    data class Paused(val utterance: String) : SpeechPlaybackState
    data class Error(val message: String) : SpeechPlaybackState
}

fun SpeechPlaybackState.playing(utterance: String): SpeechPlaybackState =
    SpeechPlaybackState.Playing(utterance)

fun SpeechPlaybackState.paused(): SpeechPlaybackState =
    when (this) {
        is SpeechPlaybackState.Playing -> SpeechPlaybackState.Paused(utterance)
        else -> this
    }

fun SpeechPlaybackState.stopped(): SpeechPlaybackState = SpeechPlaybackState.Idle

enum class SpeechCommand {
    Play,
    Pause,
    Stop,
    Next,
    Previous,
}
