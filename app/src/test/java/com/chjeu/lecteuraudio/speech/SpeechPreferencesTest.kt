package com.chjeu.lecteuraudio.speech

import org.junit.Assert.assertEquals
import org.junit.Test

class SpeechPreferencesTest {
    @Test
    fun clampsSpeedToReadableRange() {
        assertEquals(0.5f, SpeechPreferences(speed = 0.1f).normalized().speed)
        assertEquals(2.0f, SpeechPreferences(speed = 3.5f).normalized().speed)
    }

    @Test
    fun clampsPitchToReadableRange() {
        assertEquals(0.5f, SpeechPreferences(pitch = 0.1f).normalized().pitch)
        assertEquals(2.0f, SpeechPreferences(pitch = 3.0f).normalized().pitch)
    }
}
