package com.example.logbook.model
import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.logbook.data.AppDatabase
import com.example.logbook.data.Book
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

class BookViewModel(application: Application) : AndroidViewModel(application) {
    private val dao = AppDatabase.getDatabase(application).bookDao()

    //select
    val allBooks: Flow<List<Book>> = dao.getAllBooks()
    fun booksByStatus(status: String): Flow<List<Book>> = dao.getBooksByStatus(status)
    fun getBook(id: Int): Flow<Book?> = dao.getBookById(id)

    private val _message = MutableStateFlow<String?>(null)
    val message = _message.asStateFlow()

    private val _saving = MutableStateFlow(false)
    val saving = _saving.asStateFlow()

    fun clearMessage() { _message.value = null }

    // INSERT
    fun addBook(title: String, author: String, isbn: String, pages: String, status: String, genre: String, rating: String, notes: String, currentPage: String) {
        if (_saving.value) return
        val cleanTitle = title.trim()
        val cleanAuthor = author.trim()
        val cleanISBN = isbn.trim().ifEmpty { null }
        val cleanPages = pages.trim().toIntOrNull()
        val cleanGenre = genre.trim().ifEmpty { null }
        val cleanStatus = status
        val cleanNotes = notes.trim().ifEmpty { null }
        val cleanRating = rating.trim().toIntOrNull()?.takeIf { it in 1..5 }
        val cleanCurrentPage = currentPage.trim().toIntOrNull()
        if (cleanTitle.isEmpty()) {
            _message.value = "Please enter a title."
            return
        }
        _saving.value = true
        viewModelScope.launch {
            try {
                dao.insert(Book(title = cleanTitle, author = cleanAuthor,
                    isbn = cleanISBN, pages = cleanPages, genre = cleanGenre, status = cleanStatus, rating = cleanRating, notes = cleanNotes, currentPage = cleanCurrentPage))
                _message.value = "Book saved"
            } catch (e: kotlinx.coroutines.CancellationException) {
                throw e
            } catch (e: Exception) {
                _message.value = "Could not save the book. Please try again."
            } finally {
                _saving.value = false
            }
        }
    }


        // UPDATE
    fun updateBook(book: Book) {

        viewModelScope.launch {
            try {
                dao.update(book)
                _message.value = "Book updated"
            } catch (e: kotlinx.coroutines.CancellationException) {
                throw e
            } catch (e: Exception) {
                _message.value = "Could not update the book."
            }
        }
    }

    // DELETE
    fun deleteBook(book: Book) {
        viewModelScope.launch {
            try {
                dao.delete(book)
                _message.value = "Book deleted"
            } catch (e: kotlinx.coroutines.CancellationException) {
                throw e
            } catch (e: Exception) {
                _message.value = "Could not delete the book."
            }
        }
    }
}

