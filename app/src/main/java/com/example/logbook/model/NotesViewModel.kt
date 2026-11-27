package com.example.simplenotes.model

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.simplenotes.data.Note
import com.example.simplenotes.data.NoteDao
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

// Handles validation and database actions for both screens.
class NoteViewModel(private val dao: NoteDao) : ViewModel() {
    // Exposes the database Flow to the Saved Notes screen.
    val notes: Flow<List<Note>> = dao.getAll()

    private val _message = MutableStateFlow<String?>(null)
    val message = _message.asStateFlow()
    private val _saving = MutableStateFlow(false)
    val saving = _saving.asStateFlow()

    fun addNote(title: String, text: String, category: String) {
        if (_saving.value) return
        // Trim input and require both a title and note text.
        val cleanTitle = title.trim()
        val cleanText = text.trim()
        if (cleanTitle.isEmpty() || cleanText.isEmpty()) {
            _message.value = "Please enter a title and note text."
            return
        }
        // Use a default category when the user leaves it blank.
        val cleanCategory = category.trim().ifEmpty { "General" }
        _saving.value = true
        // Room performs the suspend write without blocking the UI.
        viewModelScope.launch {
            try {
                dao.insert(Note(title = cleanTitle, text = cleanText,
                    category = cleanCategory))
                _message.value = "Note saved."
            } catch (e: kotlinx.coroutines.CancellationException) {
                throw e
            } catch (e: Exception) {
                _message.value = "Could not save the note. Please try again."
            } finally {
                _saving.value = false
            }
        }
    }

    fun deleteNote(note: Note) {
        viewModelScope.launch {
            try {
                dao.delete(note)
                _message.value = "Note deleted."
            } catch (e: kotlinx.coroutines.CancellationException) {
                throw e
            } catch (e: Exception) {
                _message.value = "Could not delete the note. Please try again."
            }
        }
    }

    fun clearMessage() { _message.value = null }

    // Supplies the DAO when Android creates this ViewModel.
    companion object {
        fun factory(dao: NoteDao): ViewModelProvider.Factory =
            object : ViewModelProvider.Factory {
                @Suppress("UNCHECKED_CAST")
                override fun <T : ViewModel> create(modelClass: Class<T>): T {
                    require(modelClass.isAssignableFrom(NoteViewModel::class.java))
                    return NoteViewModel(dao) as T
                }
            }
    }
}
