package com.chjeu.lecteuraudio.speech

data class SpeechPreferences(
    val languageTag: String = "fr-FR",
    val voiceId: String? = null,
    val speed: Float = 1.0f,
    val pitch: Float = 1.0f,
) {
    fun normalized(): SpeechPreferences = copy(
        speed = speed.coerceIn(MIN_RATE, MAX_RATE),
        pitch = pitch.coerceIn(MIN_PITCH, MAX_PITCH),
    )

    companion object {
        const val MIN_RATE = 0.5f
        const val MAX_RATE = 2.0f
        const val MIN_PITCH = 0.5f
        const val MAX_PITCH = 2.0f
    }
}
