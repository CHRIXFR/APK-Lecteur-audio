package com.chjeu.lecteuraudio

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.compose.setContent
import androidx.activity.result.contract.ActivityResultContracts
import androidx.activity.viewModels
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Slider
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.chjeu.lecteuraudio.library.ImportedBook
import com.chjeu.lecteuraudio.speech.SpeechPlaybackState
import com.chjeu.lecteuraudio.speech.SpeechPreferences
import com.chjeu.lecteuraudio.speech.SpeechVoice
import com.chjeu.lecteuraudio.speech.VoiceFilters

class MainActivity : ComponentActivity() {
    private val viewModel: MainViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        setContent {
            val uiState by viewModel.uiState.collectAsStateWithLifecycle()
            val picker = rememberLauncherForActivityResult(ActivityResultContracts.OpenDocument()) { uri ->
                if (uri != null) viewModel.importBook(uri)
            }

            LecteurAudioApp(
                uiState = uiState,
                onImport = { picker.launch(arrayOf("application/epub+zip")) },
                onSelectBook = viewModel::selectBook,
                onPlay = viewModel::playSelectedBook,
                onPause = viewModel::pause,
                onStop = viewModel::stop,
                onNext = viewModel::next,
                onPrevious = viewModel::previous,
                onInstallVoice = viewModel::requestInstallVoiceData,
                onSpeedChange = viewModel::updateSpeed,
                onPitchChange = viewModel::updatePitch,
                onVoiceSelected = viewModel::updateVoice,
            )
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun LecteurAudioApp(
    uiState: ReaderUiState,
    onImport: () -> Unit,
    onSelectBook: (String) -> Unit,
    onPlay: () -> Unit,
    onPause: () -> Unit,
    onStop: () -> Unit,
    onNext: () -> Unit,
    onPrevious: () -> Unit,
    onInstallVoice: () -> Unit,
    onSpeedChange: (Float) -> Unit,
    onPitchChange: (Float) -> Unit,
    onVoiceSelected: (String?) -> Unit,
) {
    var screen by rememberSaveable { mutableStateOf(AppScreen.Reader) }

    MaterialTheme {
        Surface(modifier = Modifier.fillMaxSize(), color = MaterialTheme.colorScheme.background) {
            Scaffold(
                topBar = {
                    TopAppBar(
                        title = { Text(if (screen == AppScreen.Reader) "Lecteur audio EPUB" else "Paramètres") },
                        actions = {
                            if (screen == AppScreen.Reader) {
                                TextButton(onClick = { screen = AppScreen.Settings }) {
                                    Text("Paramètres")
                                }
                                TextButton(onClick = onImport) {
                                    Text("Importer")
                                }
                            } else {
                                TextButton(onClick = { screen = AppScreen.Reader }) {
                                    Text("Retour")
                                }
                            }
                        },
                    )
                },
                bottomBar = {
                    PlaybackBar(
                        state = uiState.playbackState,
                        hasBook = uiState.selectedBook != null,
                        onPlay = onPlay,
                        onPause = onPause,
                        onStop = onStop,
                        onNext = onNext,
                        onPrevious = onPrevious,
                    )
                },
            ) { padding ->
                if (screen == AppScreen.Reader) {
                    ReaderHome(
                        modifier = Modifier.padding(padding),
                        uiState = uiState,
                        onImport = onImport,
                        onSelectBook = onSelectBook,
                    )
                } else {
                    SpeechSettingsScreen(
                        modifier = Modifier.padding(padding),
                            preferences = uiState.preferences,
                            voices = uiState.voices,
                            onSpeedChange = onSpeedChange,
                            onPitchChange = onPitchChange,
                            onVoiceSelected = onVoiceSelected,
                            onInstallVoice = onInstallVoice,
                        )
                }
            }
        }
    }
}

private enum class AppScreen {
    Reader,
    Settings,
}

@Composable
private fun ReaderHome(
    modifier: Modifier,
    uiState: ReaderUiState,
    onImport: () -> Unit,
    onSelectBook: (String) -> Unit,
) {
    LazyColumn(
        modifier = modifier
            .fillMaxSize()
            .padding(horizontal = 16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        item {
            Spacer(modifier = Modifier.height(4.dp))
            if (uiState.errorMessage != null) {
                MessageCard(title = "Import impossible", body = uiState.errorMessage)
            }
        }

        item {
            LibrarySection(
                books = uiState.books,
                selectedBook = uiState.selectedBook,
                onImport = onImport,
                onSelectBook = onSelectBook,
            )
        }

        item {
            ReaderSection(selectedBook = uiState.selectedBook)
        }
    }
}

@Composable
private fun LibrarySection(
    books: List<ImportedBook>,
    selectedBook: ImportedBook?,
    onImport: () -> Unit,
    onSelectBook: (String) -> Unit,
) {
    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        SectionTitle("Bibliothèque")
        if (books.isEmpty()) {
            MessageCard(
                title = "Aucun EPUB importé",
                body = "Choisis un fichier EPUB local pour démarrer une lecture vocale hors ligne.",
            )
            Button(onClick = onImport) {
                Text("Choisir un EPUB")
            }
        } else {
            books.forEach { book ->
                Card(
                    onClick = { onSelectBook(book.id) },
                    colors = CardDefaults.cardColors(
                        containerColor = if (book.id == selectedBook?.id) {
                            MaterialTheme.colorScheme.primaryContainer
                        } else {
                            MaterialTheme.colorScheme.surfaceVariant
                        },
                    ),
                ) {
                    Column(modifier = Modifier.padding(14.dp)) {
                        Text(book.title, fontWeight = FontWeight.SemiBold, maxLines = 1, overflow = TextOverflow.Ellipsis)
                        Text(book.textPreview, maxLines = 2, overflow = TextOverflow.Ellipsis)
                    }
                }
            }
        }
    }
}

@Composable
private fun ReaderSection(selectedBook: ImportedBook?) {
    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        SectionTitle("Lecteur")
        MessageCard(
            title = selectedBook?.title ?: "En attente d'un livre",
            body = selectedBook?.textPreview
                ?: "Le MVP lit les EPUB textuels avec le moteur vocal Android installé sur le téléphone.",
        )
    }
}

@Composable
private fun SpeechSettingsScreen(
    modifier: Modifier,
    preferences: SpeechPreferences,
    voices: List<SpeechVoice>,
    onSpeedChange: (Float) -> Unit,
    onPitchChange: (Float) -> Unit,
    onVoiceSelected: (String?) -> Unit,
    onInstallVoice: () -> Unit,
) {
    val languages = VoiceFilters.languageOptions(voices)
    var selectedLanguage by rememberSaveable(voices.size) {
        mutableStateOf(preferences.languageTag.substringBefore("-").ifBlank { languages.firstOrNull()?.languageTag.orEmpty() })
    }
    val filteredVoices = VoiceFilters.forLanguage(voices, selectedLanguage)

    LazyColumn(
        modifier = modifier
            .fillMaxSize()
            .padding(horizontal = 16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp),
    ) {
        item {
            Spacer(modifier = Modifier.height(4.dp))
            SectionTitle("Voix native")
        }

        item {
            Text("Vitesse ${"%.1f".format(preferences.speed)}x")
            Slider(value = preferences.speed, onValueChange = onSpeedChange, valueRange = 0.5f..2.0f)
        }

        item {
            Text("Ton ${"%.1f".format(preferences.pitch)}x")
            Slider(value = preferences.pitch, onValueChange = onPitchChange, valueRange = 0.5f..2.0f)
        }

        item {
            Text("Langues disponibles (${languages.size})")
            LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                items(languages) { language ->
                    FilterChip(
                        selected = selectedLanguage == language.languageTag,
                        onClick = { selectedLanguage = language.languageTag },
                        label = { Text("${language.label} (${language.voiceCount})") },
                    )
                }
            }
        }

        item {
            Text("Voix hors ligne ${if (selectedLanguage.isBlank()) "" else selectedLanguage}: ${filteredVoices.size}")
        }

        items(filteredVoices) { voice ->
            OutlinedButton(
                onClick = { onVoiceSelected(voice.id) },
                modifier = Modifier.fillMaxWidth(),
            ) {
                Text("${voice.languageTag} - ${voice.label}", maxLines = 1, overflow = TextOverflow.Ellipsis)
            }
        }

        item {
            OutlinedButton(onClick = onInstallVoice, modifier = Modifier.fillMaxWidth()) {
                Text("Installer des voix système")
            }
        }
    }
}

@Composable
private fun PlaybackBar(
    state: SpeechPlaybackState,
    hasBook: Boolean,
    onPlay: () -> Unit,
    onPause: () -> Unit,
    onStop: () -> Unit,
    onNext: () -> Unit,
    onPrevious: () -> Unit,
) {
    Surface(shadowElevation = 8.dp, modifier = Modifier.navigationBarsPadding()) {
        Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Text(
                text = when (state) {
                    SpeechPlaybackState.Idle -> "Prêt"
                    is SpeechPlaybackState.Playing -> "Lecture: ${state.utterance}"
                    is SpeechPlaybackState.Paused -> "Pause: ${state.utterance}"
                    is SpeechPlaybackState.Error -> state.message
                },
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
            Row(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                modifier = Modifier.fillMaxWidth(),
            ) {
                PlaybackIconButton(symbol = "⏮", label = "Chapitre précédent", enabled = hasBook, onClick = onPrevious, modifier = Modifier.weight(1f))
                PlaybackIconButton(symbol = "▶", label = "Lire", enabled = hasBook, onClick = onPlay, modifier = Modifier.weight(1f))
                PlaybackIconButton(symbol = "⏸", label = "Pause", enabled = hasBook, onClick = onPause, modifier = Modifier.weight(1f))
                PlaybackIconButton(symbol = "■", label = "Stop", enabled = hasBook, onClick = onStop, modifier = Modifier.weight(1f))
                PlaybackIconButton(symbol = "⏭", label = "Chapitre suivant", enabled = hasBook, onClick = onNext, modifier = Modifier.weight(1f))
            }
        }
    }
}

@Composable
private fun PlaybackIconButton(
    symbol: String,
    label: String,
    enabled: Boolean,
    modifier: Modifier = Modifier,
    onClick: () -> Unit,
) {
    OutlinedButton(
        onClick = onClick,
        enabled = enabled,
        contentPadding = PaddingValues(horizontal = 0.dp, vertical = 0.dp),
        modifier = modifier
            .height(44.dp)
            .defaultMinSize(minWidth = 0.dp, minHeight = 44.dp)
            .semantics { contentDescription = label },
    ) {
        Text(symbol, style = MaterialTheme.typography.titleLarge)
    }
}

@Composable
private fun SectionTitle(text: String) {
    Text(text = text, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
    HorizontalDivider()
}

@Composable
private fun MessageCard(title: String, body: String) {
    Card(colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant)) {
        Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
            Text(title, fontWeight = FontWeight.SemiBold)
            Text(body)
        }
    }
}
