package com.example.simplenotes.data
import androidx.room.Entity
import androidx.room.PrimaryKey

// Defines the notes table. Each property becomes a column.
@Entity(tableName = "notes")
data class Note(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val title: String,
    val text: String,
    val category: String
)
