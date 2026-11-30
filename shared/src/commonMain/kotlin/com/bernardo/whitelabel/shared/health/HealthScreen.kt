package com.bernardo.whitelabel.shared.health

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.PreviewLightDark
import androidx.compose.ui.unit.dp
import com.bernardo.whitelabel.shared.generated.resources.Res
import com.bernardo.whitelabel.shared.generated.resources.health_error_generic
import com.bernardo.whitelabel.shared.generated.resources.health_error_http
import com.bernardo.whitelabel.shared.generated.resources.health_error_serialization
import com.bernardo.whitelabel.shared.generated.resources.health_error_timeout
import com.bernardo.whitelabel.shared.generated.resources.health_loading
import com.bernardo.whitelabel.shared.generated.resources.health_refresh
import com.bernardo.whitelabel.shared.generated.resources.health_success
import com.bernardo.whitelabel.shared.generated.resources.health_title
import org.jetbrains.compose.resources.stringResource
import org.koin.compose.viewmodel.koinViewModel

/** Screen-level composable: the only one that talks to the ViewModel. */
@Composable
internal fun HealthRoute(
    modifier: Modifier = Modifier,
    viewModel: HealthViewModel = koinViewModel(),
) {
    val state by viewModel.state.collectAsState()
    HealthScreen(state = state, onAction = viewModel::onAction, modifier = modifier)
}

@Composable
internal fun HealthScreen(
    state: HealthUiState,
    onAction: (HealthAction) -> Unit,
    modifier: Modifier = Modifier,
) {
    Column(
        modifier = modifier.fillMaxSize().padding(24.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp, Alignment.CenterVertically),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Text(text = stringResource(Res.string.health_title), style = MaterialTheme.typography.headlineMedium)

        when (state) {
            HealthUiState.Loading -> {
                CircularProgressIndicator()
                Text(text = stringResource(Res.string.health_loading))
            }

            is HealthUiState.Success -> Text(
                text = stringResource(Res.string.health_success, state.statusCode, state.body),
            )

            is HealthUiState.Failure -> {
                val message = when (state.kind) {
                    HealthFailureKind.Http -> stringResource(Res.string.health_error_http, state.statusCode ?: 0)
                    HealthFailureKind.Timeout -> stringResource(Res.string.health_error_timeout)
                    HealthFailureKind.Serialization -> stringResource(Res.string.health_error_serialization)
                    HealthFailureKind.Generic -> stringResource(Res.string.health_error_generic)
                }
                Text(text = message, color = MaterialTheme.colorScheme.error)
                state.detail?.let { Text(text = it, style = MaterialTheme.typography.bodySmall) }
            }
        }

        Button(onClick = { onAction(HealthAction.Refresh) }) {
            Text(text = stringResource(Res.string.health_refresh))
        }
    }
}

@PreviewLightDark
@Composable
private fun HealthScreenLoadingPreview() {
    MaterialTheme {
        HealthScreen(state = HealthUiState.Loading, onAction = {})
    }
}

@PreviewLightDark
@Composable
private fun HealthScreenSuccessPreview() {
    MaterialTheme {
        HealthScreen(state = HealthUiState.Success(statusCode = 200, body = "{\"status\":\"ok\"}"), onAction = {})
    }
}

@PreviewLightDark
@Composable
private fun HealthScreenHttpErrorPreview() {
    MaterialTheme {
        HealthScreen(
            state = HealthUiState.Failure(kind = HealthFailureKind.Http, statusCode = 503, detail = "Service unavailable"),
            onAction = {},
        )
    }
}

@PreviewLightDark
@Composable
private fun HealthScreenTimeoutPreview() {
    MaterialTheme {
        HealthScreen(state = HealthUiState.Failure(kind = HealthFailureKind.Timeout), onAction = {})
    }
}
