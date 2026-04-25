package com.chjeu.lecteuraudio.speech

object VoiceFilters {
    fun languageOptions(voices: List<SpeechVoice>): List<VoiceLanguageOption> =
        voices
            .groupBy { it.languageTag.primaryLanguageTag() }
            .map { (tag, matchingVoices) ->
                VoiceLanguageOption(
                    languageTag = tag,
                    label = tag,
                    voiceCount = matchingVoices.size,
                )
            }
            .sortedBy { it.languageTag }

    fun forLanguage(voices: List<SpeechVoice>, languageTag: String?): List<SpeechVoice> {
        if (languageTag.isNullOrBlank()) return voices
        return voices.filter { it.languageTag.primaryLanguageTag() == languageTag }
    }

    private fun String.primaryLanguageTag(): String = substringBefore("-").ifBlank { this }
}

data class VoiceLanguageOption(
    val languageTag: String,
    val label: String,
    val voiceCount: Int,
)
