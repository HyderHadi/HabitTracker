package xyz.hyderhadi.shedlha.ui.settings

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Scaffold
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier


@Composable
fun SettingsScreen(
    modifier: Modifier = Modifier,
) {


    Scaffold(
        modifier = modifier.fillMaxSize(),
        topBar = {

        }
    ) { innerPadding ->

        Column(
            modifier = Modifier.padding(innerPadding)
        ) {

        }
    }
}