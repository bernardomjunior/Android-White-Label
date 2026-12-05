package com.bernardo.whitelabel.core.ui.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Button
import androidx.compose.material3.LoadingIndicator
import androidx.compose.material3.MaterialExpressiveTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.PreviewLightDark
import androidx.compose.ui.unit.dp

/** Full-size loading state with the expressive loading indicator. */
@Composable
fun LoadingState(modifier: Modifier = Modifier) {
    Column(
        modifier = modifier.fillMaxSize(),
        verticalArrangement = Arrangement.Center,
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        LoadingIndicator()
    }
}

/** Full-size empty state (no results). The texts are localized by the caller. */
@Composable
fun EmptyState(
    title: String,
    message: String,
    modifier: Modifier = Modifier,
) {
    StateMessage(title = title, message = message, modifier = modifier)
}

/** Full-size error state with a retry button. The texts are localized by the caller. */
@Composable
fun ErrorState(
    title: String,
    message: String,
    retryLabel: String,
    onRetry: () -> Unit,
    modifier: Modifier = Modifier,
) {
    StateMessage(title = title, message = message, modifier = modifier) {
        Button(onClick = onRetry) { Text(retryLabel) }
    }
}

@Composable
private fun StateMessage(
    title: String,
    message: String,
    modifier: Modifier = Modifier,
    action: (@Composable () -> Unit)? = null,
) {
    Column(
        modifier = modifier.fillMaxSize().padding(24.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp, Alignment.CenterVertically),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Text(
            text = title,
            style = MaterialTheme.typography.titleLarge,
            textAlign = TextAlign.Center,
        )
        Text(
            text = message,
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            textAlign = TextAlign.Center,
            modifier = Modifier.contentMaxWidth(),
        )
        action?.invoke()
    }
}

@PreviewLightDark
@Composable
private fun LoadingStatePreview() {
    MaterialExpressiveTheme { Surface { LoadingState() } }
}

@PreviewLightDark
@Composable
private fun EmptyStatePreview() {
    MaterialExpressiveTheme {
        Surface { EmptyState(title = "No results", message = "Try a different search.") }
    }
}

@PreviewLightDark
@Composable
private fun ErrorStatePreview() {
    MaterialExpressiveTheme {
        Surface {
            ErrorState(
                title = "Something went wrong",
                message = "The request failed.",
                retryLabel = "Try again",
                onRetry = {},
            )
        }
    }
}
