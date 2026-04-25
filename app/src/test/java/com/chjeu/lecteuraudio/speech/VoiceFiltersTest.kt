package com.chjeu.lecteuraudio.speech

import org.junit.Assert.assertEquals
import org.junit.Test

class VoiceFiltersTest {
    private val voices = listOf(
        SpeechVoice(id = "fr-local", label = "fr-local", languageTag = "fr-FR"),
        SpeechVoice(id = "fr-ca-local", label = "fr-ca-local", languageTag = "fr-CA"),
        SpeechVoice(id = "en-local", label = "en-local", languageTag = "en-US"),
    )

    @Test
    fun groupsVoicesByPrimaryLanguage() {
        val languages = VoiceFilters.languageOptions(voices)

        assertEquals(listOf("en", "fr"), languages.map { it.languageTag })
        assertEquals(2, languages.first { it.languageTag == "fr" }.voiceCount)
    }

    @Test
    fun filtersVoicesByPrimaryLanguage() {
        val filtered = VoiceFilters.forLanguage(voices, "fr")

        assertEquals(listOf("fr-local", "fr-ca-local"), filtered.map { it.id })
    }
}
