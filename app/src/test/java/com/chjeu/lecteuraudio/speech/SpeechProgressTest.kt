package com.chjeu.lecteuraudio.speech

import org.junit.Assert.assertEquals
import org.junit.Test

class SpeechProgressTest {
    @Test
    fun progressIndexNeverNeedsNegativeValues() {
        assertEquals(0, SpeechProgress(utteranceIndex = 0).utteranceIndex)
    }
}
