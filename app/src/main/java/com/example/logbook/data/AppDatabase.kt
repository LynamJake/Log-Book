package com.example.simplenotes.data
import androidx.room.Database
import androidx.room.RoomDatabase

// Registers the table and provides its DAO.
@Database(entities = [Note::class], version = 1, exportSchema = false)
abstract class AppDatabase : RoomDatabase() {
    abstract fun noteDao(): NoteDao
}
