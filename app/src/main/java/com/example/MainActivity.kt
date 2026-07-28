package com.example

import android.os.Bundle
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.ui.ReadingViewModel
import com.example.ui.components.TopBarNavigation
import com.example.ui.screens.LibraryScreen
import com.example.ui.screens.NotesFeedScreen
import com.example.ui.screens.PdfReaderScreen
import com.example.ui.theme.MyApplicationTheme
import kotlinx.coroutines.flow.collectLatest

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            MyApplicationTheme {
                CadernoLeituraApp()
            }
        }
    }
}

@Composable
fun CadernoLeituraApp(viewModel: ReadingViewModel = viewModel()) {
    val selectedTab by viewModel.selectedTab.collectAsStateWithLifecycle()
    val books by viewModel.books.collectAsStateWithLifecycle()
    val notes by viewModel.rawNotes.collectAsStateWithLifecycle()
    val filteredNotes by viewModel.filteredNotes.collectAsStateWithLifecycle()
    val currentBook by viewModel.currentBook.collectAsStateWithLifecycle()
    val isReaderOpen by viewModel.isReaderOpen.collectAsStateWithLifecycle()

    // Reader state
    val readerPage by viewModel.readerPage.collectAsStateWithLifecycle()
    val readerZoom by viewModel.readerZoom.collectAsStateWithLifecycle()
    val readerViewMode by viewModel.readerViewMode.collectAsStateWithLifecycle()
    val activeTool by viewModel.activeTool.collectAsStateWithLifecycle()

    // Form state
    val chapter by viewModel.formChapter.collectAsStateWithLifecycle()
    val directQuote by viewModel.formDirectQuote.collectAsStateWithLifecycle()
    val summary by viewModel.formSummary.collectAsStateWithLifecycle()
    val practicalApplication by viewModel.formPracticalApplication.collectAsStateWithLifecycle()
    val isApplied by viewModel.formIsApplied.collectAsStateWithLifecycle()
    val selectedTags by viewModel.formSelectedTags.collectAsStateWithLifecycle()

    // Feed Search state
    val searchQuery by viewModel.searchQuery.collectAsStateWithLifecycle()
    val selectedTagFilter by viewModel.selectedTagFilter.collectAsStateWithLifecycle()

    val snackbarHostState = remember { SnackbarHostState() }

    // User feedback messages
    LaunchedEffect(Unit) {
        viewModel.userMessage.collectLatest { message ->
            snackbarHostState.showSnackbar(message)
        }
    }

    val context = androidx.compose.ui.platform.LocalContext.current

    Scaffold(
        modifier = Modifier.fillMaxSize(),
        snackbarHost = { SnackbarHost(snackbarHostState) },
        topBar = {
            if (!isReaderOpen) {
                TopBarNavigation(
                    selectedTab = selectedTab,
                    onTabSelected = { viewModel.selectTab(it) },
                    bookCount = books.size,
                    noteCount = notes.size
                )
            }
        }
    ) { innerPadding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
        ) {
            if (isReaderOpen && currentBook != null) {
                // TELA 2: LEITOR DE PDF E FORMULÁRIO DE LEITURA ATIVA
                PdfReaderScreen(
                    book = currentBook!!,
                    currentPage = readerPage,
                    zoomScale = readerZoom,
                    viewMode = readerViewMode,
                    activeTool = activeTool,
                    onPageChange = { viewModel.setReaderPage(it) },
                    onZoomIn = { viewModel.zoomIn() },
                    onZoomOut = { viewModel.zoomOut() },
                    onResetZoom = { viewModel.resetZoom() },
                    onToggleViewMode = { viewModel.toggleViewMode() },
                    onSelectTool = { viewModel.setActiveTool(it) },
                    onExtractQuote = { viewModel.extractQuoteFromCurrentPage() },
                    onCloseReader = { viewModel.closeReader() },
                    chapter = chapter,
                    onChapterChange = { viewModel.updateFormChapter(it) },
                    directQuote = directQuote,
                    onDirectQuoteChange = { viewModel.updateFormDirectQuote(it) },
                    summary = summary,
                    onSummaryChange = { viewModel.updateFormSummary(it) },
                    practicalApplication = practicalApplication,
                    onPracticalApplicationChange = { viewModel.updateFormPracticalApplication(it) },
                    isApplied = isApplied,
                    onToggleIsApplied = { viewModel.toggleFormIsApplied() },
                    selectedTags = selectedTags,
                    onToggleTag = { viewModel.toggleFormTag(it) },
                    onAddCustomTag = { viewModel.addCustomTagToForm(it) },
                    onSaveNote = { viewModel.saveCurrentNote() }
                )
            } else {
                AnimatedContent(
                    targetState = selectedTab,
                    transitionSpec = { fadeIn() togetherWith fadeOut() },
                    label = "TabTransition"
                ) { targetTab ->
                    when (targetTab) {
                        0 -> {
                            // TELA 1: BIBLIOTECA (Aba "Drive PDF / Meus Livros")
                            LibraryScreen(
                                books = books,
                                onOpenBook = { viewModel.openBookForReading(it) },
                                onImportPdf = { viewModel.importPdfFile(it) },
                                onExportBookPdf = { book, uri -> viewModel.exportBookPdf(context, book, uri) },
                                onExportNotesReport = { uri -> viewModel.exportNotesReport(context, uri) },
                                onDeleteBook = { id, title -> viewModel.deleteBook(id, title) }
                            )
                        }
                        1 -> {
                            // TELA 3: FEED DE NOTAS (Aba "Caderno / Feed")
                            NotesFeedScreen(
                                notes = filteredNotes,
                                searchQuery = searchQuery,
                                selectedTagFilter = selectedTagFilter,
                                onSearchQueryChange = { viewModel.setSearchQuery(it) },
                                onTagFilterSelected = { viewModel.setTagFilter(it) },
                                onToggleApplied = { viewModel.toggleNoteAppliedStatus(it) },
                                onEditNote = { viewModel.editNote(it) },
                                onDeleteNote = { viewModel.deleteNote(it) },
                                onNavigateToPdfPage = { bookId, bookTitle, pageNumber ->
                                    viewModel.navigateToPdfPage(bookId, bookTitle, pageNumber)
                                },
                                onExportNotesReport = { uri -> viewModel.exportNotesReport(context, uri) }
                            )
                        }
                    }
                }
            }
        }
    }
}
