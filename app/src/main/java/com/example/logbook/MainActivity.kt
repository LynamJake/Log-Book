package com.example.logbook

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.annotation.DrawableRes
import androidx.annotation.StringRes
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.*
import androidx.compose.material3.adaptive.navigationsuite.NavigationSuiteScaffold
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.logbook.data.Book
import com.example.logbook.model.BookViewModel
import com.example.logbook.screens.LibraryScreen
import com.example.logbook.screens.LogBookScreen
import com.example.logbook.screens.StatsScreen
import com.example.logbook.ui.theme.AppTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            AppTheme {
                LogBookApp()
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun LogBookApp(viewModel: BookViewModel = viewModel()) {
    var currentDestination by rememberSaveable { mutableStateOf(AppDestinations.LOGBOOK) }
    var title by rememberSaveable { mutableStateOf("") }
    var author by rememberSaveable { mutableStateOf("") }
    var isbn by rememberSaveable { mutableStateOf("") }
    var genre by rememberSaveable { mutableStateOf("") }
    var pages by rememberSaveable { mutableStateOf("") }
    var status by rememberSaveable { mutableStateOf("want to read") }
    var currentPage by rememberSaveable { mutableStateOf("") }
    var rating by rememberSaveable { mutableStateOf("") }
    var notes by rememberSaveable { mutableStateOf("") }
    val saving by viewModel.saving.collectAsStateWithLifecycle()
    val message by viewModel.message.collectAsStateWithLifecycle()
    // null = adding a new book, a Book = editing that book
    var editingBook by remember { mutableStateOf<Book?>(null) }
    val snackbarHostState = remember { SnackbarHostState() }

    fun clearForm() {
        title = ""; author = ""; isbn = ""; genre = ""; pages = ""
        status = "want to read"; currentPage = ""; rating = ""; notes = ""
    }

    // Display feedback supplied by the ViewModel.
    LaunchedEffect(message) {
        message?.let {
            snackbarHostState.showSnackbar(it)
            viewModel.clearMessage()
        }
    }

    NavigationSuiteScaffold(
        navigationSuiteItems = {
            AppDestinations.entries.forEach {
                item(
                    icon = {
                        Icon(
                            painter = painterResource(it.icon),
                            contentDescription = stringResource(it.label)
                        )
                    },
                    label = { Text(stringResource(it.label)) },
                    selected = it == currentDestination,
                    onClick = {
                        // Leaving the form cancels any edit in progress
                        if (editingBook != null) {
                            editingBook = null
                            clearForm()
                        }
                        currentDestination = it
                    },

                    )
            }
        }
    ) {
        Scaffold(modifier = Modifier.fillMaxSize(),
            snackbarHost = {
                SnackbarHost(snackbarHostState)
            },
            topBar = {CenterAlignedTopAppBar(
                title = {
                    Text(
                        text = stringResource(currentDestination.label),
                        fontWeight = FontWeight.Bold
                    ) },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.primaryContainer,
                    titleContentColor = MaterialTheme.colorScheme.onPrimaryContainer
                ),

                expandedHeight = 48.dp
            )
            } ){ innerPadding ->

            when (currentDestination) {
                AppDestinations.LOGBOOK -> {
                    LogBookScreen(
                        // Same form for adding and editing – only the text and save action change
                        heading = if (editingBook == null) "Log a Book" else "Edit book",
                        saveLabel = if (editingBook == null) "Save book" else "Update book",
                        title = title,
                        author = author,
                        isbn = isbn,
                        pages = pages,
                        status = status,
                        genre = genre,
                        currentPage = currentPage,
                        rating = rating,
                        notes = notes,
                        onCurrentPageChange = {currentPage = it},
                        onRatingChange = {rating = it},
                        onNotesChange = {notes = it},
                        onGenreChange = { genre = it },
                        onTitleChange = { title = it },
                        onAuthorChange = { author = it },
                        onIsbnChange = { isbn = it },
                        onPagesChange = { pages = it },
                        onStatusChange = { status = it },
                        saving = saving,

                        onSave = {
                            if (editingBook == null) {
                                // Adding a new book
                                viewModel.addBook(title, author, isbn, pages, status, genre, rating, notes, currentPage)
                            } else if (title.isNotBlank()) {
                                // Editing – copy the original book with the new form values (keeps the same id)
                                viewModel.updateBook(
                                    editingBook!!.copy(
                                        title = title.trim(),
                                        author = author.trim(),
                                        isbn = isbn.trim().ifEmpty { null },
                                        pages = pages.trim().toIntOrNull(),
                                        status = status,
                                        genre = genre.trim().ifEmpty { null },
                                        rating = rating.trim().toIntOrNull()?.takeIf { it in 1..5 },
                                        notes = notes.trim().ifEmpty { null },
                                        currentPage = currentPage.trim().toIntOrNull()
                                    )
                                )
                            }
                            // Only reset if the title was filled in (otherwise keep their input)
                            if (title.isNotBlank()) {
                                editingBook = null
                                clearForm()
                            }
                        },
                        modifier = Modifier.padding(innerPadding),

                        )
                }

                AppDestinations.LIBRARY -> {
                    LibraryScreen(
                        viewModel = viewModel,
                        modifier = Modifier.padding(innerPadding),
                        onBookClick = { book ->
                            // Fill the form with the tapped book, then open it in edit mode
                            editingBook = book
                            title = book.title
                            author = book.author
                            isbn = book.isbn ?: ""
                            genre = book.genre ?: ""
                            pages = book.pages?.toString() ?: ""
                            status = book.status
                            currentPage = book.currentPage?.toString() ?: ""
                            rating = book.rating?.toString() ?: ""
                            notes = book.notes ?: ""
                            currentDestination = AppDestinations.LOGBOOK
                        }
                    )
                }
                AppDestinations.STATS -> {
                    StatsScreen(modifier = Modifier.padding(innerPadding))
                }
            }
        }
    }
}

enum class AppDestinations(
    @StringRes val label: Int,
    @DrawableRes val icon: Int
) {
    LOGBOOK(R.string.nav_logbook, R.drawable.ic_reading),
    LIBRARY(R.string.nav_library, R.drawable.ic_library),
    STATS(R.string.nav_stats, R.drawable.outline_bar_chart_24)
}