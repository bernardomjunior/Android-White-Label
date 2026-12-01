package com.bernardo.whitelabel.sample.dnd.settings.presentation

import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import org.koin.compose.viewmodel.koinViewModel

/** The settings destination. The only settings composable that talks to a ViewModel. */
@Composable
fun SettingsRoute(modifier: Modifier = Modifier) {
    val viewModel = koinViewModel<SettingsViewModel>()
    val state by viewModel.state.collectAsState()
    SettingsScreen(state = state, onAction = viewModel::onAction, modifier = modifier)
}
