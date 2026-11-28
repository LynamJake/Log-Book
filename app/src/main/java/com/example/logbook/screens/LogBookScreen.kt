package com.example.logbook.screens

import android.R.attr.category
import android.R.attr.text
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.text.input.InputTransformation.Companion.keyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.FilterChip
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.example.logbook.model.BookViewModel

@Composable
fun LogBookScreen(
    title: String,
    author: String,
    isbn: String,
    pages: String,
    status: String,
    onTitleChange: (String) -> Unit,
    onAuthorChange: (String) -> Unit,
    onIsbnChange: (String) -> Unit,
    onPagesChange: (String) -> Unit,
    onStatusChange: (String) -> Unit,
    saving: Boolean,
    onSave: () -> Unit,
    modifier: Modifier = Modifier
) {
    LazyColumn(modifier.fillMaxSize().imePadding(),
        contentPadding = PaddingValues(20.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)) {
        item { Text("Add a note", style = MaterialTheme.typography.headlineMedium) }
        item { OutlinedTextField(isbn, onIsbnChange,
            label = { Text("ISBN") }, singleLine = true,
            modifier = Modifier.fillMaxWidth(),
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number)
        )}
        item { OutlinedTextField(title, onTitleChange,
            label = { Text("Title") }, singleLine = true,
            modifier = Modifier.fillMaxWidth()) }
        item { OutlinedTextField(author, onAuthorChange,
            label = { Text("Author") }, singleLine = true,
            modifier = Modifier.fillMaxWidth()) }
        item { OutlinedTextField(pages, onPagesChange,
            label = { Text("Pages") }, singleLine = true,
            modifier = Modifier.fillMaxWidth(),
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
        )}
        item{
            Row(verticalAlignment = Alignment.CenterVertically) {
                FilterChip(selected = status == "WANT_TO_READ",
                    onClick = {onStatusChange("WANT_TO_READ")},
                    label = {Text("Want To Read")
                    })

                FilterChip(selected = status == "READING",
                    onClick = {onStatusChange("READING")},
                    label = {Text("Currently Reading")
                    })

                FilterChip(selected = status == "READ",
                    onClick = {onStatusChange("READ")},
                    label = {Text("Read")
                    })

            }
        }

        item { Button(onClick = onSave, enabled = !saving) {
            Text(if (saving) "Saving…" else "Save book")
        } }
        item { Text("Use Saved Notes to view or delete your books.") }
    }
}
