package com.chjeu.lecteuraudio

import android.app.Application
import android.net.Uri
import android.provider.OpenableColumns
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.chjeu.lecteuraudio.epub.EpubTextExtractor
import com.chjeu.lecteuraudio.library.EpubImportPolicy
import com.chjeu.lecteuraudio.library.ImportedBook
import com.chjeu.lecteuraudio.library.PersistedBook
import com.chjeu.lecteuraudio.library.UnsupportedImportReason
import com.chjeu.lecteuraudio.settings.SettingsRepository
import com.chjeu.lecteuraudio.speech.NativeSpeechController
import com.chjeu.lecteuraudio.speech.SpeechPlaybackState
import com.chjeu.lecteuraudio.speech.SpeechPreferences
import com.chjeu.lecteuraudio.speech.SpeechVoice
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

class MainViewModel(application: Application) : AndroidViewModel(application) {
    private val resolver = application.contentResolver
    private val importPolicy = EpubImportPolicy()
    private val extractor = EpubTextExtractor()
    private val settingsRepository = SettingsRepository(application)
    private val speechController = NativeSpeechController(application)

    private val libraryState = MutableStateFlow(LibraryUiState())
    private val preferences = MutableStateFlow(SpeechPreferences())

    val uiState: StateFlow<ReaderUiState> = combine(
        libraryState,
        speechController.state,
        speechController.voices,
        preferences,
    ) { library, playback, voices, speechPreferences ->
        ReaderUiState(
            books = library.books,
            selectedBook = library.books.firstOrNull { it.id == library.selectedBookId },
            playbackState = playback,
            voices = voices,
            preferences = speechPreferences,
            errorMessage = library.errorMessage,
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000),
        initialValue = ReaderUiState(),
    )

    init {
        viewModelScope.launch {
            settingsRepository.speechPreferences.collect {
                preferences.value = it
                speechController.applyPreferences(it)
            }
        }

        viewModelScope.launch {
            combine(settingsRepository.persistedBooks, settingsRepository.selectedBookId) { books, selectedId ->
                books to selectedId
            }.collect { (books, selectedId) ->
                restorePersistedBooks(books, selectedId)
            }
        }

        viewModelScope.launch {
            speechController.progress
                .collect { progress ->
                    val selectedBookId = libraryState.value.selectedBookId ?: return@collect
                    settingsRepository.saveBookPosition(selectedBookId, progress.utteranceIndex)
                    libraryState.update { state ->
                        state.copy(
                            books = state.books.map { book ->
                                if (book.id == selectedBookId) {
                                    book.copy(positionIndex = progress.utteranceIndex)
                                } else {
                                    book
                                }
                            },
                        )
                    }
                }
        }
    }

    fun importBook(uri: Uri) {
        viewModelScope.launch {
            val displayName = uri.displayName() ?: "Livre EPUB"
            val mimeType = resolver.getType(uri)
            val reason = importPolicy.unsupportedReason(mimeType, displayName)
            if (reason != null) {
                libraryState.update { it.copy(errorMessage = reason.toUserMessage()) }
                return@launch
            }

            runCatching { resolver.takePersistableUriPermission(uri, android.content.Intent.FLAG_GRANT_READ_URI_PERMISSION) }

            val text = resolver.openInputStream(uri)?.use(extractor::extract).orEmpty()
            if (text.isBlank()) {
                libraryState.update { it.copy(errorMessage = "Aucun texte lisible n'a été trouvé dans cet EPUB.") }
                return@launch
            }

            val book = ImportedBook(
                id = uri.toString(),
                title = displayName.removeSuffix(".epub"),
                uri = uri,
                textPreview = text.take(260),
                fullText = text,
                positionIndex = 0,
            )

            libraryState.update {
                it.copy(
                    books = (it.books.filterNot { existing -> existing.id == book.id } + book),
                    selectedBookId = book.id,
                    errorMessage = null,
                )
            }
            settingsRepository.saveBook(PersistedBook(id = book.id, title = book.title, positionIndex = 0))
        }
    }

    fun selectBook(id: String) {
        libraryState.update { it.copy(selectedBookId = id, errorMessage = null) }
        viewModelScope.launch {
            settingsRepository.saveSelectedBookId(id)
        }
    }

    fun playSelectedBook() {
        uiState.value.selectedBook?.let { speechController.speak(it.fullText, startIndex = it.positionIndex) }
    }

    fun pause() = speechController.pause()
    fun stop() = speechController.stop()
    fun next() = speechController.next()
    fun previous() = speechController.previous()
    fun requestInstallVoiceData() = speechController.requestInstallVoiceData()

    fun updateSpeed(speed: Float) {
        savePreferences(preferences.value.copy(speed = speed))
    }

    fun updatePitch(pitch: Float) {
        savePreferences(preferences.value.copy(pitch = pitch))
    }

    fun updateVoice(voiceId: String?) {
        savePreferences(preferences.value.copy(voiceId = voiceId))
    }

    private fun savePreferences(next: SpeechPreferences) {
        viewModelScope.launch {
            settingsRepository.saveSpeechPreferences(next)
        }
    }

    private fun restorePersistedBooks(persistedBooks: List<PersistedBook>, selectedId: String?) {
        viewModelScope.launch {
            val restored = persistedBooks.mapNotNull { persisted ->
                val uri = Uri.parse(persisted.id)
                val text = runCatching {
                    resolver.openInputStream(uri)?.use(extractor::extract).orEmpty()
                }.getOrNull().orEmpty()

                if (text.isBlank()) {
                    null
                } else {
                    ImportedBook(
                        id = persisted.id,
                        title = persisted.title,
                        uri = uri,
                        textPreview = text.take(260),
                        fullText = text,
                        positionIndex = persisted.positionIndex,
                    )
                }
            }

            libraryState.update { state ->
                state.copy(
                    books = restored,
                    selectedBookId = selectedId ?: restored.firstOrNull()?.id ?: state.selectedBookId,
                    errorMessage = state.errorMessage,
                )
            }
        }
    }

    private fun Uri.displayName(): String? {
        return resolver.query(this, arrayOf(OpenableColumns.DISPLAY_NAME), null, null, null)?.use { cursor ->
            if (cursor.moveToFirst()) cursor.getString(0) else null
        }
    }

    override fun onCleared() {
        speechController.shutdown()
    }
}

data class ReaderUiState(
    val books: List<ImportedBook> = emptyList(),
    val selectedBook: ImportedBook? = null,
    val playbackState: SpeechPlaybackState = SpeechPlaybackState.Idle,
    val voices: List<SpeechVoice> = emptyList(),
    val preferences: SpeechPreferences = SpeechPreferences(),
    val errorMessage: String? = null,
)

private data class LibraryUiState(
    val books: List<ImportedBook> = emptyList(),
    val selectedBookId: String? = null,
    val errorMessage: String? = null,
)

private fun UnsupportedImportReason.toUserMessage(): String =
    when (this) {
        UnsupportedImportReason.PdfDeferred -> "Le PDF est prévu en phase 2. Pour ce MVP, importe un fichier EPUB."
        UnsupportedImportReason.UnsupportedFormat -> "Format non pris en charge. Le MVP accepte uniquement les EPUB."
    }
