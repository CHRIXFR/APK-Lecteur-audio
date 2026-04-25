package com.chjeu.lecteuraudio.library

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class PersistedBookCodecTest {
    @Test
    fun roundTripsBookWithUriCharacters() {
        val book = PersistedBook(
            id = "content://provider/book?id=12|title",
            title = "L'affaire Blaireau",
            positionIndex = 42,
        )

        assertEquals(book, PersistedBookCodec.decode(PersistedBookCodec.encode(book)))
    }

    @Test
    fun rejectsMalformedValue() {
        assertNull(PersistedBookCodec.decode("content://only-one-field"))
    }
}
