package com.chjeu.lecteuraudio.settings

import android.content.Context
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.floatPreferencesKey
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.core.stringSetPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.chjeu.lecteuraudio.library.PersistedBook
import com.chjeu.lecteuraudio.library.PersistedBookCodec
import com.chjeu.lecteuraudio.speech.SpeechPreferences
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map

private val Context.dataStore by preferencesDataStore(name = "reader_settings")

class SettingsRepository(private val context: Context) {
    val speechPreferences: Flow<SpeechPreferences> = context.dataStore.data.map { preferences ->
        SpeechPreferences(
            languageTag = preferences[LANGUAGE] ?: "fr-FR",
            voiceId = preferences[VOICE],
            speed = preferences[SPEED] ?: 1.0f,
            pitch = preferences[PITCH] ?: 1.0f,
        ).normalized()
    }

    val persistedBooks: Flow<List<PersistedBook>> = context.dataStore.data.map { preferences ->
        preferences[BOOKS]
            .orEmpty()
            .mapNotNull(PersistedBookCodec::decode)
            .sortedBy { it.title.lowercase() }
    }

    val selectedBookId: Flow<String?> = context.dataStore.data.map { preferences ->
        preferences[SELECTED_BOOK_ID]
    }

    suspend fun saveSpeechPreferences(preferences: SpeechPreferences) {
        val normalized = preferences.normalized()
        context.dataStore.edit {
            it[LANGUAGE] = normalized.languageTag
            it[SPEED] = normalized.speed
            it[PITCH] = normalized.pitch
            normalized.voiceId?.let { voice -> it[VOICE] = voice } ?: it.remove(VOICE)
        }
    }

    suspend fun saveBook(book: PersistedBook) {
        context.dataStore.edit { preferences ->
            val books = preferences[BOOKS]
                .orEmpty()
                .mapNotNull(PersistedBookCodec::decode)
                .filterNot { it.id == book.id } + book

            preferences[BOOKS] = books.map(PersistedBookCodec::encode).toSet()
            preferences[SELECTED_BOOK_ID] = book.id
        }
    }

    suspend fun saveSelectedBookId(bookId: String) {
        context.dataStore.edit { preferences ->
            preferences[SELECTED_BOOK_ID] = bookId
        }
    }

    suspend fun saveBookPosition(bookId: String, positionIndex: Int) {
        context.dataStore.edit { preferences ->
            preferences[intPreferencesKey(POSITION_PREFIX + bookId)] = positionIndex.coerceAtLeast(0)
            val books = preferences[BOOKS]
                .orEmpty()
                .mapNotNull(PersistedBookCodec::decode)
                .map { book ->
                    if (book.id == bookId) book.copy(positionIndex = positionIndex.coerceAtLeast(0)) else book
                }
            preferences[BOOKS] = books.map(PersistedBookCodec::encode).toSet()
        }
    }

    suspend fun positionForBook(bookId: String): Int =
        context.dataStore.data
            .map { it[intPreferencesKey(POSITION_PREFIX + bookId)] ?: 0 }
            .map { it.coerceAtLeast(0) }
            .first()

    private companion object {
        val LANGUAGE = stringPreferencesKey("language")
        val VOICE = stringPreferencesKey("voice")
        val SPEED = floatPreferencesKey("speed")
        val PITCH = floatPreferencesKey("pitch")
        val BOOKS = stringSetPreferencesKey("books")
        val SELECTED_BOOK_ID = stringPreferencesKey("selected_book_id")
        const val POSITION_PREFIX = "position:"
    }
}
