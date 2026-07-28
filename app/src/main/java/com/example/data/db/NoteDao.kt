package com.example.data.db

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import kotlinx.coroutines.flow.Flow

@Dao
interface NoteDao {
    @Query("SELECT * FROM reading_notes ORDER BY createdTimestamp DESC")
    fun getAllNotes(): Flow<List<NoteEntity>>

    @Query("SELECT * FROM reading_notes WHERE bookId = :bookId ORDER BY pageNumber ASC")
    fun getNotesForBook(bookId: Long): Flow<List<NoteEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertNote(note: NoteEntity): Long

    @Update
    suspend fun updateNote(note: NoteEntity)

    @Query("UPDATE reading_notes SET isApplied = :isApplied WHERE id = :id")
    suspend fun updateAppliedStatus(id: Long, isApplied: Boolean)

    @Query("DELETE FROM reading_notes WHERE id = :id")
    suspend fun deleteNoteById(id: Long)

    @Query("DELETE FROM reading_notes WHERE bookId = :bookId")
    suspend fun deleteNotesByBookId(bookId: Long)

    @Query("SELECT COUNT(*) FROM reading_notes")
    suspend fun getNoteCount(): Int
}
