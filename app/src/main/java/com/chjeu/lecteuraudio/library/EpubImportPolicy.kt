package com.chjeu.lecteuraudio.library

class EpubImportPolicy {
    fun canImport(mimeType: String?, displayName: String?): Boolean =
        unsupportedReason(mimeType, displayName) == null

    fun unsupportedReason(mimeType: String?, displayName: String?): UnsupportedImportReason? {
        val normalizedMime = mimeType?.lowercase()
        val normalizedName = displayName?.lowercase().orEmpty()

        return when {
            normalizedMime == EPUB_MIME -> null
            normalizedName.endsWith(".epub") -> null
            normalizedMime == PDF_MIME || normalizedName.endsWith(".pdf") -> UnsupportedImportReason.PdfDeferred
            else -> UnsupportedImportReason.UnsupportedFormat
        }
    }

    private companion object {
        const val EPUB_MIME = "application/epub+zip"
        const val PDF_MIME = "application/pdf"
    }
}

enum class UnsupportedImportReason {
    PdfDeferred,
    UnsupportedFormat,
}
