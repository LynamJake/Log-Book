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
    val totalPages: Int? = null,
    val currentPage: Int = 0,
    val status: String = "WANT_TO_READ",
    val rating: Int? = null,
    val review: String? = null,
    val coverUrl: String? = null,
    val dateFinished: Long? = null

)