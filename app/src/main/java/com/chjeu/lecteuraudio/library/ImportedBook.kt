package com.chjeu.lecteuraudio.library

import android.net.Uri

data class ImportedBook(
    val id: String,
    val title: String,
    val uri: Uri,
    val textPreview: String,
    val fullText: String,
    val positionIndex: Int = 0,
)
