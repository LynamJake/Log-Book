package com.example.logbook

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.annotation.DrawableRes
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.*
import androidx.compose.material3.adaptive.navigationsuite.NavigationSuiteScaffold
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.tooling.preview.PreviewScreenSizes
import androidx.compose.ui.unit.dp
import com.example.logbook.ui.theme.AppTheme
import androidx.compose.ui.graphics.Color
import com.example.logbook.model.BookViewModel
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.res.stringResource
import com.example.logbook.screens.LibraryScreen
import com.example.logbook.screens.LogBookScreen
import com.example.logbook.screens.StatsScreen
import androidx.annotation.StringRes
import androidx.compose.ui.text.font.FontWeight
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel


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

@PreviewScreenSizes
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun LogBookApp(viewModel: BookViewModel = viewModel()) {
    var currentDestination by rememberSaveable { mutableStateOf(AppDestinations.LOGBOOK) }
    var title by rememberSaveable { mutableStateOf("") }
    var author by rememberSaveable { mutableStateOf("") }
    var isbn by rememberSaveable { mutableStateOf("") }
    var genre by rememberSaveable { mutableStateOf("") }
    var pages by rememberSaveable { mutableStateOf("") }
    var status by rememberSaveable { mutableStateOf("WANT_TO_READ") }
    val saving by viewModel.saving.collectAsStateWithLifecycle()
    val message by viewModel.message.collectAsStateWithLifecycle()
    val snackbarHostState = remember { SnackbarHostState() }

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
                    onClick = { currentDestination = it },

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
                            colors = TopAppBarDefaults.centerAlignedTopAppBarColors(
                                containerColor = MaterialTheme.colorScheme.primaryContainer,
                                titleContentColor = MaterialTheme.colorScheme.onPrimaryContainer
                                ),

                            expandedHeight = 30.dp
                                )
                            } ){ innerPadding ->

            when (currentDestination) {
                AppDestinations.LOGBOOK -> {
                    LogBookScreen(                                 // NEW – pass state in
                        title = title,
                        author = author,
                        isbn = isbn,
                        pages = pages,
                        status = status,
                        genre = genre,
                        onGenreChange = {genre = it },
                        onTitleChange = { title = it },
                        onAuthorChange = { author = it },
                        onIsbnChange = { isbn = it },
                        onPagesChange = { pages = it },
                        onStatusChange = { status = it },
                        saving = saving,
                        onSave = {
                            viewModel.addBook(title, author, isbn, pages, status, genre)
                        },
                        modifier = Modifier.padding(innerPadding)
                    )
                }

                AppDestinations.LIBRARY -> {
                    LibraryScreen(modifier = Modifier.padding(innerPadding))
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




