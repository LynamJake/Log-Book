package com.example.logbook.data
import androidx.room.Entity
import androidx.room.PrimaryKey

// Defines the notes table. Each property becomes a column.
@Entity(tableName = "books")
data class Book(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val isbn: String? = null,
    val title: String,
    val author: String,
    val genre: String? = null,
    val pages: Int? = null,
    val status: String = "want to read",
    val currentPage: Int? = null,
    val rating: Int? = null,
    val notes: String? = null,
)