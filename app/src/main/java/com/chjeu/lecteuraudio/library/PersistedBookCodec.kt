package com.chjeu.lecteuraudio.library

import java.net.URLDecoder
import java.net.URLEncoder
import java.nio.charset.StandardCharsets

object PersistedBookCodec {
    fun encode(book: PersistedBook): String =
        listOf(
            book.id.encodeField(),
            book.title.encodeField(),
            book.positionIndex.toString(),
        ).joinToString(separator = SEPARATOR)

    fun decode(value: String): PersistedBook? {
        val parts = value.split(SEPARATOR)
        if (parts.size != 3) return null

        val id = parts[0].decodeField().takeIf { it.isNotBlank() } ?: return null
        val title = parts[1].decodeField().takeIf { it.isNotBlank() } ?: return null
        val positionIndex = parts[2].toIntOrNull()?.coerceAtLeast(0) ?: return null

        return PersistedBook(id = id, title = title, positionIndex = positionIndex)
    }

    private const val SEPARATOR = "|"

    private fun String.encodeField(): String = URLEncoder.encode(this, StandardCharsets.UTF_8.name())

    private fun String.decodeField(): String = URLDecoder.decode(this, StandardCharsets.UTF_8.name())
}

data class PersistedBook(
    val id: String,
    val title: String,
    val positionIndex: Int = 0,
)
