package com.example.simplenotes.data
import androidx.room.*
import kotlinx.coroutines.flow.Flow

// Room generates implementations for these database operations.
@Dao
interface NoteDao {
    @Query("SELECT * FROM notes ORDER BY id DESC")
    fun getAll(): Flow<List<Note>>
    @Insert
    suspend fun insert(note: Note)
    @Delete
    suspend fun delete(note: Note)
}
