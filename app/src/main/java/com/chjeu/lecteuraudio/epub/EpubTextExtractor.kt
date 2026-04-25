package com.chjeu.lecteuraudio.epub

import java.io.InputStream
import java.util.zip.ZipInputStream

class EpubTextExtractor {
    fun extract(inputStream: InputStream): String {
        val chunks = mutableListOf<String>()

        ZipInputStream(inputStream.buffered()).use { zip ->
            generateSequence { zip.nextEntry }
                .filter { entry -> !entry.isDirectory && entry.name.isReadableContentEntry() }
                .forEach {
                    val content = zip.readBytes().toString(Charsets.UTF_8)
                    val text = content
                        .replace(SCRIPT_OR_STYLE, " ")
                        .replace(TAG, " ")
                        .replace(HTML_ENTITY, " ")
                        .replace(WHITESPACE, " ")
                        .trim()

                    if (text.length >= MIN_TEXT_CHUNK) {
                        chunks += text
                    }
                }
        }

        return chunks.joinToString(separator = "\n\n").trim()
    }

    private fun String.isReadableContentEntry(): Boolean {
        val lower = lowercase()
        return lower.endsWith(".xhtml") ||
            lower.endsWith(".html") ||
            lower.endsWith(".htm")
    }

    private companion object {
        const val MIN_TEXT_CHUNK = 24
        val SCRIPT_OR_STYLE = Regex("<(script|style)[^>]*>.*?</\\1>", setOf(RegexOption.IGNORE_CASE, RegexOption.DOT_MATCHES_ALL))
        val TAG = Regex("<[^>]+>")
        val HTML_ENTITY = Regex("&[a-zA-Z0-9#]+;")
        val WHITESPACE = Regex("\\s+")
    }
}
