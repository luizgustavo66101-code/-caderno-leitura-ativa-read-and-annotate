package com.example.ui

import android.app.Application
import android.net.Uri
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.db.BookEntity
import com.example.data.db.NoteEntity
import com.example.data.repository.ReadingRepository
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.launchIn
import kotlinx.coroutines.flow.onEach
import kotlinx.coroutines.launch

enum class ReaderViewMode { CANVAS, NATIVE }
enum class ReaderTool { NONE, HIGHLIGHT, SELECT_TEXT, EXTRACT_QUOTE, QUICK_NOTE }

class ReadingViewModel(application: Application) : AndroidViewModel(application) {

    private val repository = ReadingRepository(application)

    // Navigation & Tabs: 0 = "Drive PDF / Meus Livros", 1 = "Caderno / Feed"
    private val _selectedTab = MutableStateFlow(0)
    val selectedTab: StateFlow<Int> = _selectedTab.asStateFlow()

    val books: StateFlow<List<BookEntity>> = repository.allBooks.stateInViewModel(emptyList())
    val rawNotes: StateFlow<List<NoteEntity>> = repository.allNotes.stateInViewModel(emptyList())

    // Currently opened book for reading
    private val _currentBook = MutableStateFlow<BookEntity?>(null)
    val currentBook: StateFlow<BookEntity?> = _currentBook.asStateFlow()

    private val _isReaderOpen = MutableStateFlow(false)
    val isReaderOpen: StateFlow<Boolean> = _isReaderOpen.asStateFlow()

    // PDF Reader State
    private val _readerPage = MutableStateFlow(1)
    val readerPage: StateFlow<Int> = _readerPage.asStateFlow()

    private val _readerZoom = MutableStateFlow(1.0f)
    val readerZoom: StateFlow<Float> = _readerZoom.asStateFlow()

    private val _readerViewMode = MutableStateFlow(ReaderViewMode.CANVAS)
    val readerViewMode: StateFlow<ReaderViewMode> = _readerViewMode.asStateFlow()

    private val _activeTool = MutableStateFlow(ReaderTool.NONE)
    val activeTool: StateFlow<ReaderTool> = _activeTool.asStateFlow()

    // Active Reading Annotation Form State
    private val _formChapter = MutableStateFlow("Capítulo 1")
    val formChapter: StateFlow<String> = _formChapter.asStateFlow()

    private val _formPageNumber = MutableStateFlow(1)
    val formPageNumber: StateFlow<Int> = _formPageNumber.asStateFlow()

    private val _formDirectQuote = MutableStateFlow("")
    val formDirectQuote: StateFlow<String> = _formDirectQuote.asStateFlow()

    private val _formSummary = MutableStateFlow("")
    val formSummary: StateFlow<String> = _formSummary.asStateFlow()

    private val _formPracticalApplication = MutableStateFlow("")
    val formPracticalApplication: StateFlow<String> = _formPracticalApplication.asStateFlow()

    private val _formIsApplied = MutableStateFlow(false)
    val formIsApplied: StateFlow<Boolean> = _formIsApplied.asStateFlow()

    private val _formSelectedTags = MutableStateFlow(setOf("#leitura_ativa", "#reflexao"))
    val formSelectedTags: StateFlow<Set<String>> = _formSelectedTags.asStateFlow()

    private val _editingNoteId = MutableStateFlow<Long?>(null)
    val editingNoteId: StateFlow<Long?> = _editingNoteId.asStateFlow()

    // Feed Search & Filter
    private val _searchQuery = MutableStateFlow("")
    val searchQuery: StateFlow<String> = _searchQuery.asStateFlow()

    private val _selectedTagFilter = MutableStateFlow<String?>(null)
    val selectedTagFilter: StateFlow<String?> = _selectedTagFilter.asStateFlow()

    // UI Message Events
    private val _userMessage = MutableSharedFlow<String>()
    val userMessage: SharedFlow<String> = _userMessage.asSharedFlow()

    // Filtered Feed Notes
    val filteredNotes: StateFlow<List<NoteEntity>> = combine(
        rawNotes,
        _searchQuery,
        _selectedTagFilter
    ) { notesList, query, tag ->
        notesList.filter { note ->
            val matchesQuery = query.isBlank() ||
                    note.bookTitle.contains(query, ignoreCase = true) ||
                    note.chapter.contains(query, ignoreCase = true) ||
                    note.directQuote.contains(query, ignoreCase = true) ||
                    note.summary.contains(query, ignoreCase = true) ||
                    note.practicalApplication.contains(query, ignoreCase = true) ||
                    note.tags.contains(query, ignoreCase = true)

            val matchesTag = tag == null || note.tags.split(",").map { it.trim() }.contains(tag)

            matchesQuery && matchesTag
        }
    }.stateInViewModel(emptyList())

    init {
        viewModelScope.launch {
            repository.initializeDefaultDataIfNeeded()
        }
    }

    fun selectTab(index: Int) {
        _selectedTab.value = index
    }

    fun openBookForReading(book: BookEntity) {
        _currentBook.value = book
        _readerPage.value = 1
        _formPageNumber.value = 1
        _readerZoom.value = 1.0f
        _isReaderOpen.value = true
        _editingNoteId.value = null
        resetAnnotationForm()
        // Default chapter estimation
        _formChapter.value = "Capítulo 1"
    }

    fun closeReader() {
        _isReaderOpen.value = false
    }

    fun setReaderPage(page: Int) {
        val maxPages = _currentBook.value?.pageCount ?: 1
        val validPage = page.coerceIn(1, maxPages)
        _readerPage.value = validPage
        _formPageNumber.value = validPage
        _formChapter.value = "Capítulo ${(validPage + 1) / 2}"
    }

    fun nextPage() {
        setReaderPage(_readerPage.value + 1)
    }

    fun previousPage() {
        setReaderPage(_readerPage.value - 1)
    }

    fun zoomIn() {
        if (_readerZoom.value < 2.5f) {
            _readerZoom.value += 0.25f
        }
    }

    fun zoomOut() {
        if (_readerZoom.value > 0.75f) {
            _readerZoom.value -= 0.25f
        }
    }

    fun resetZoom() {
        _readerZoom.value = 1.0f
    }

    fun toggleViewMode() {
        _readerViewMode.value = if (_readerViewMode.value == ReaderViewMode.CANVAS) {
            ReaderViewMode.NATIVE
        } else {
            ReaderViewMode.CANVAS
        }
    }

    fun setActiveTool(tool: ReaderTool) {
        if (_activeTool.value == tool) {
            _activeTool.value = ReaderTool.NONE
        } else {
            _activeTool.value = tool
            if (tool == ReaderTool.EXTRACT_QUOTE || tool == ReaderTool.SELECT_TEXT) {
                extractQuoteFromCurrentPage()
            }
        }
    }

    fun extractQuoteFromCurrentPage() {
        val book = _currentBook.value ?: return
        val page = _readerPage.value
        // Simulate extracting crisp highlighted quote from the current PDF page
        val sampleQuotes = mapOf(
            "Sobre a Brevidade da Vida" to listOf(
                "A maioria dos mortais queixa-se da maldade da natureza, porque fomos gerados para uma vida curta.",
                "Não temos um tempo curto, mas perdemos muito dele. A vida é suficientemente longa e nos foi dada em abundância.",
                "Por que nos queixamos da natureza? Ela se portou generosamente: a vida, se souberes usá-la, é longa.",
                "Conversar com os grandes sábios diariamente é adquirir a imortalidade."
            ),
            "Hábitos Atômicos - Guia Prático" to listOf(
                "Mudanças que parecem pequenas e sem importância se somam em resultados notáveis no longo prazo.",
                "O verdadeiro motivo pelo qual é tão difícil mudar seus hábitos é porque não mudou quem você é.",
                "Reduza o atrito associado a bons comportamentos. Quando o atrito é baixo, os hábitos se formam.",
                "Acompanhar seu progresso diário é a forma mais satisfatória de manter a consistência."
            ),
            "O Monge e o Executivo - Liderança" to listOf(
                "Liderança é a habilidade de influenciar pessoas para trabalharem entusiasticamente pelo bem comum.",
                "Liderar é servir. O líder de sucesso satisfaz as necessidades legítimas de seus liderados.",
                "Amor é um comportamento intencional baseado em compromisso, paciência e humildade."
            )
        )

        val quotesForBook = sampleQuotes[book.title] ?: listOf(
            "Texto selecionado do documento ${book.title} na página $page para fichamento de leitura ativa."
        )
        val extracted = quotesForBook.getOrElse((page - 1) % quotesForBook.size) { quotesForBook.first() }
        _formDirectQuote.value = extracted
        emitUserMessage("Citação da página $page copiada automaticamente para o formulário!")
    }

    // Form Handlers
    fun updateFormChapter(text: String) { _formChapter.value = text }
    fun updateFormPageNumber(page: Int) { _formPageNumber.value = page }
    fun updateFormDirectQuote(quote: String) { _formDirectQuote.value = quote }
    fun updateFormSummary(summary: String) { _formSummary.value = summary }
    fun updateFormPracticalApplication(app: String) { _formPracticalApplication.value = app }
    fun toggleFormIsApplied() { _formIsApplied.value = !_formIsApplied.value }

    fun toggleFormTag(tag: String) {
        val current = _formSelectedTags.value.toMutableSet()
        if (current.contains(tag)) {
            current.remove(tag)
        } else {
            current.add(tag)
        }
        _formSelectedTags.value = current
    }

    fun addCustomTagToForm(tagInput: String) {
        val clean = if (tagInput.startsWith("#")) tagInput.lowercase().trim() else "#${tagInput.lowercase().trim()}"
        if (clean.length > 1) {
            val current = _formSelectedTags.value.toMutableSet()
            current.add(clean)
            _formSelectedTags.value = current
        }
    }

    fun resetAnnotationForm() {
        _formDirectQuote.value = ""
        _formSummary.value = ""
        _formPracticalApplication.value = ""
        _formIsApplied.value = false
        _formSelectedTags.value = setOf("#leitura_ativa", "#reflexao")
        _editingNoteId.value = null
    }

    fun saveCurrentNote() {
        val book = _currentBook.value ?: return
        val quote = _formDirectQuote.value.trim()
        val summary = _formSummary.value.trim()
        val application = _formPracticalApplication.value.trim()

        if (quote.isEmpty() && summary.isEmpty()) {
            emitUserMessage("Preencha a citação ou o resumo antes de salvar!")
            return
        }

        val tagsString = _formSelectedTags.value.joinToString(",")

        val note = NoteEntity(
            id = _editingNoteId.value ?: 0,
            bookId = book.id,
            bookTitle = book.title,
            chapter = _formChapter.value.ifBlank { "Capítulo 1" },
            pageNumber = _formPageNumber.value,
            directQuote = quote,
            summary = summary,
            practicalApplication = application,
            isApplied = _formIsApplied.value,
            tags = if (tagsString.isBlank()) "#leitura_ativa" else tagsString
        )

        viewModelScope.launch {
            repository.saveNote(note)
            resetAnnotationForm()
            emitUserMessage("Nota de Leitura salva no Caderno com sucesso! 📝")
        }
    }

    fun editNote(note: NoteEntity) {
        _editingNoteId.value = note.id
        _formChapter.value = note.chapter
        _formPageNumber.value = note.pageNumber
        _formDirectQuote.value = note.directQuote
        _formSummary.value = note.summary
        _formPracticalApplication.value = note.practicalApplication
        _formIsApplied.value = note.isApplied
        _formSelectedTags.value = note.tags.split(",").map { it.trim() }.toSet()

        // Find book and open reader if available
        val book = books.value.find { it.id == note.bookId }
        if (book != null) {
            _currentBook.value = book
            setReaderPage(note.pageNumber)
            _isReaderOpen.value = true
        } else {
            _selectedTab.value = 0 // Switch to library or show edit dialog
        }
    }

    fun toggleNoteAppliedStatus(note: NoteEntity) {
        viewModelScope.launch {
            repository.toggleAppliedStatus(note.id, note.isApplied)
            val newStatusStr = if (!note.isApplied) "concluída ✓" else "pendente ⏳"
            emitUserMessage("Aplicação prática marcada como $newStatusStr")
        }
    }

    fun deleteNote(noteId: Long) {
        viewModelScope.launch {
            repository.deleteNote(noteId)
            emitUserMessage("Nota removida do Caderno.")
        }
    }

    fun importPdfFile(uri: Uri) {
        viewModelScope.launch {
            val book = repository.importPdf(uri)
            if (book != null) {
                emitUserMessage("Livro '${book.title}' importado com sucesso! 📚")
            } else {
                emitUserMessage("Erro ao importar o arquivo PDF. Tente novamente.")
            }
        }
    }

    fun deleteBook(bookId: Long, bookTitle: String) {
        viewModelScope.launch {
            repository.deleteBook(bookId)
            if (_currentBook.value?.id == bookId) {
                _currentBook.value = null
                _isReaderOpen.value = false
            }
            emitUserMessage("Livro '$bookTitle' e suas notas foram excluídos.")
        }
    }

    fun setSearchQuery(query: String) {
        _searchQuery.value = query
    }

    fun setTagFilter(tag: String?) {
        if (_selectedTagFilter.value == tag) {
            _selectedTagFilter.value = null
        } else {
            _selectedTagFilter.value = tag
        }
    }

    /**
     * Bidirectional link: Open reader and jump directly to exact page from note
     */
    fun navigateToPdfPage(bookId: Long, bookTitle: String, pageNumber: Int) {
        var book = books.value.find { it.id == bookId }
        if (book == null) {
            book = books.value.find { it.title.equals(bookTitle, ignoreCase = true) }
        }

        if (book != null) {
            _currentBook.value = book
            setReaderPage(pageNumber)
            _isReaderOpen.value = true
            emitUserMessage("Página $pageNumber do livro '${book.title}' aberta no Leitor 📖")
        } else {
            emitUserMessage("Livro '$bookTitle' não encontrado na biblioteca.")
        }
    }

    /**
     * Export book PDF to target Uri selected by user
     */
    fun exportBookPdf(context: android.content.Context, book: BookEntity, targetUri: Uri) {
        viewModelScope.launch {
            val success = com.example.data.util.PdfUtils.exportFileToUri(context, book.filePath, targetUri)
            if (success) {
                emitUserMessage("PDF '${book.title}' exportado com sucesso! 📥")
            } else {
                emitUserMessage("Falha ao exportar o PDF. Verifique as permissões.")
            }
        }
    }

    /**
     * Export Caderno de Notas report to target Uri selected by user
     */
    fun exportNotesReport(context: android.content.Context, targetUri: Uri) {
        viewModelScope.launch {
            val success = com.example.data.util.PdfUtils.exportNotesReportToUri(context, rawNotes.value, targetUri)
            if (success) {
                emitUserMessage("Relatório do Caderno de Notas exportado com sucesso! 📄")
            } else {
                emitUserMessage("Falha ao exportar relatório de notas.")
            }
        }
    }

    private fun emitUserMessage(msg: String) {
        viewModelScope.launch {
            _userMessage.emit(msg)
        }
    }

    private fun <T> kotlinx.coroutines.flow.Flow<T>.stateInViewModel(initial: T): StateFlow<T> {
        val state = MutableStateFlow(initial)
        this.onEach { state.value = it }.launchIn(viewModelScope)
        return state.asStateFlow()
    }
}
