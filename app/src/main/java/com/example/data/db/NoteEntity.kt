package com.example.data.db

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "reading_notes")
data class NoteEntity(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0,
    val bookId: Long,
    val bookTitle: String,
    val chapter: String,
    val pageNumber: Int,
    val directQuote: String,
    val summary: String,
    val practicalApplication: String,
    val isApplied: Boolean = false,
    val tags: String, // Comma separated, e.g. "#filosofia,#produtividade"
    val createdTimestamp: Long = System.currentTimeMillis()
)
