package com.example.data.repository

import android.content.Context
import android.net.Uri
import com.example.data.db.AppDatabase
import com.example.data.db.BookEntity
import com.example.data.db.NoteEntity
import com.example.data.util.PdfUtils
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.withContext
import java.io.File

class ReadingRepository(private val context: Context) {

    private val db = AppDatabase.getInstance(context)
    private val bookDao = db.bookDao()
    private val noteDao = db.noteDao()

    val allBooks: Flow<List<BookEntity>> = bookDao.getAllBooks()
    val allNotes: Flow<List<NoteEntity>> = noteDao.getAllNotes()

    suspend fun initializeDefaultDataIfNeeded() = withContext(Dispatchers.IO) {
        if (bookDao.getBookCount() == 0) {
            val samples = PdfUtils.createSamplePdfsIfNeeded(context)
            for ((book, notes) in samples) {
                val bookId = bookDao.insertBook(book)
                for (note in notes) {
                    noteDao.insertNote(note.copy(bookId = bookId))
                }
            }
        }
    }

    suspend fun getBookById(id: Long): BookEntity? = withContext(Dispatchers.IO) {
        bookDao.getBookById(id)
    }

    suspend fun importPdf(uri: Uri): BookEntity? = withContext(Dispatchers.IO) {
        val newBook = PdfUtils.importPdfFromUri(context, uri)
        if (newBook != null) {
            val id = bookDao.insertBook(newBook)
            newBook.copy(id = id)
        } else {
            null
        }
    }

    suspend fun deleteBook(bookId: Long) = withContext(Dispatchers.IO) {
        val book = bookDao.getBookById(bookId)
        if (book != null) {
            val file = File(book.filePath)
            if (file.exists()) {
                file.delete()
            }
        }
        noteDao.deleteNotesByBookId(bookId)
        bookDao.deleteBookById(bookId)
    }

    suspend fun saveNote(note: NoteEntity): Long = withContext(Dispatchers.IO) {
        if (note.id > 0) {
            noteDao.updateNote(note)
            note.id
        } else {
            noteDao.insertNote(note)
        }
    }

    suspend fun toggleAppliedStatus(noteId: Long, currentStatus: Boolean) = withContext(Dispatchers.IO) {
        noteDao.updateAppliedStatus(noteId, !currentStatus)
    }

    suspend fun deleteNote(noteId: Long) = withContext(Dispatchers.IO) {
        noteDao.deleteNoteById(noteId)
    }
}
