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

import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.res.stringResource
import com.example.logbook.screens.LibraryScreen
import com.example.logbook.screens.LogBookScreen
import com.example.logbook.screens.StatsScreen
import androidx.annotation.StringRes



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
@Composable
fun LogBookApp() {
    var currentDestination by rememberSaveable { mutableStateOf(AppDestinations.LOGBOOK) }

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
        Scaffold(modifier = Modifier.fillMaxSize()) { innerPadding ->
            // Display the screen matching the selected destination.
            when (currentDestination) {

                //In a when expression, the arrow means "if this value matches, execute the following code."

                AppDestinations.LOGBOOK -> {
                    LogBookScreen(modifier = Modifier.padding(innerPadding))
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




