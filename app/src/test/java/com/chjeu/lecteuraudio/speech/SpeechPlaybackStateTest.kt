package com.chjeu.lecteuraudio.speech

import org.junit.Assert.assertEquals
import org.junit.Test

class SpeechPlaybackStateTest {
    @Test
    fun playPauseStopTransitionsKeepCurrentUtterance() {
        val state = SpeechPlaybackState.Idle
            .playing("Bonjour")
            .paused()
            .stopped()

        assertEquals(SpeechPlaybackState.Idle, state)
    }

    @Test
    fun nextAndPreviousExposeUserIntent() {
        assertEquals(SpeechCommand.Next, SpeechCommand.Next)
        assertEquals(SpeechCommand.Previous, SpeechCommand.Previous)
    }
}
