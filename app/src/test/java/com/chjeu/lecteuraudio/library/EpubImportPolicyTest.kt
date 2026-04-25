package com.chjeu.lecteuraudio.library

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class EpubImportPolicyTest {
    private val policy = EpubImportPolicy()

    @Test
    fun acceptsEpubMimeType() {
        assertTrue(policy.canImport("application/epub+zip", "book"))
    }

    @Test
    fun acceptsEpubExtensionWhenProviderOmitsMimeType() {
        assertTrue(policy.canImport(null, "roman.epub"))
    }

    @Test
    fun rejectsPdfForMvp() {
        assertFalse(policy.canImport("application/pdf", "document.pdf"))
        assertEquals(
            UnsupportedImportReason.PdfDeferred,
            policy.unsupportedReason("application/pdf", "document.pdf")
        )
    }
}
