package com.example.data.db

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "books")
data class BookEntity(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0,
    val title: String,
    val author: String,
    val fileSizeFormatted: String,
    val filePath: String,
    val pageCount: Int,
    val addedTimestamp: Long = System.currentTimeMillis(),
    val coverColorHex: String = "#2563EB"
)
