package com.example.logbook.screens

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.material3.Card
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextFieldDefaults.contentPadding
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.adaptive.navigationsuite.NavigationSuiteDefaults.verticalArrangement
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.lifecycle.ViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.logbook.model.BookViewModel
import kotlin.collections.emptyList
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CardDefaults
import androidx.compose.ui.graphics.Color
import com.example.logbook.data.Book


@Composable
fun LibraryScreen(viewModel: BookViewModel, modifier: Modifier = Modifier, onBookClick: (Book) -> Unit) {

    val cardColours = listOf(
        Color(0xFFFFF3C4) to Color(0xFF4A3B00),
        Color(0xFFFFDAD6) to Color(0xFF5C0A0A),
        Color(0xFFD6E4FF) to Color(0xFF0A2A5C)
    )

    // Room emits a fresh list when the notes table changes.
    val books by viewModel.allBooks.collectAsStateWithLifecycle(initialValue = emptyList())
    LazyColumn(Modifier.fillMaxSize(),
        contentPadding = PaddingValues(20.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)) {
        item { Text("Saved notes (${books.size})",
            style = MaterialTheme.typography.headlineMedium) }
        if (books.isEmpty()) item { Text("No books yet, add your first book on the log-book screen.") }
        items(books, key = { it.id },) { book ->
            val (background, textColour) = cardColours[book.id % cardColours.size]
            Card(Modifier.fillMaxWidth()
                .clickable { onBookClick(book) },
                colors = CardDefaults.cardColors(
                    containerColor = background,
                    contentColor = textColour),
                ) {
                Column(Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text(book.title, style = MaterialTheme.typography.titleLarge)
                    Text(book.author)
                    Text("Isbn:" + (book.isbn ?: "No ISBN"))
                    Text("Status: " + (book.status))
                    Text("Current Page: " + (book.currentPage ?: "NA"))
                    Text("Genre: " + (book.genre ?: "No Genre"))
                    Text("Rating: " + (book.rating ?: "No Rating"))

                    Button(
                        onClick = { viewModel.deleteBook(book) },
                        colors = ButtonDefaults.buttonColors(
                            containerColor = MaterialTheme.colorScheme.error,
                            contentColor = MaterialTheme.colorScheme.onError
                        )
                    ) {
                        Text("Delete")
                    }
                }
            }
        }
    }
}
