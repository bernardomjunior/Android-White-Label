package com.bernardo.whitelabel.sample.dnd.reference.presentation

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.PreviewLightDark
import androidx.compose.ui.unit.dp
import com.bernardo.whitelabel.core.ui.components.AppLazyColumn
import com.bernardo.whitelabel.core.ui.components.AppTopBarLayout
import com.bernardo.whitelabel.core.ui.components.ErrorState
import com.bernardo.whitelabel.core.ui.components.LoadingState
import com.bernardo.whitelabel.core.ui.components.contentMaxWidth
import com.bernardo.whitelabel.core.ui.theme.PreviewTheme
import com.bernardo.whitelabel.sample.dnd.common.domain.DataError
import com.bernardo.whitelabel.sample.dnd.common.presentation.BackNavigationIcon
import com.bernardo.whitelabel.sample.dnd.common.presentation.heading
import com.bernardo.whitelabel.sample.dnd.common.presentation.StatCard
import com.bernardo.whitelabel.sample.dnd.common.presentation.message
import com.bernardo.whitelabel.sample.dnd.generated.resources.Res
import com.bernardo.whitelabel.sample.dnd.generated.resources.action_retry
import com.bernardo.whitelabel.sample.dnd.generated.resources.error_title
import com.bernardo.whitelabel.sample.dnd.reference.domain.ReferenceDocument
import com.bernardo.whitelabel.sample.dnd.reference.domain.ReferenceSection
import org.jetbrains.compose.resources.stringResource

/**
 * One reference entry: its facts as cards, then its text sections. The same screen shows every
 * kind. Stateless: state in, actions out.
 *
 * @param onBack shown as a back button when non-null (detail shown alone on compact windows).
 */
@Composable
fun ReferenceDetailScreen(
    state: ReferenceDetailUiState,
    onAction: (ReferenceDetailAction) -> Unit,
    modifier: Modifier = Modifier,
    onBack: (() -> Unit)? = null,
) {
    val document = (state as? ReferenceDetailUiState.Content)?.document
    AppTopBarLayout(
        title = document?.name.orEmpty(),
        subtitle = document?.subtitle,
        navigationIcon = { BackNavigationIcon(onBack) },
        modifier = modifier,
    ) {
        Box(modifier = Modifier.weight(1f)) {
            when (state) {
                ReferenceDetailUiState.Loading -> LoadingState()
                is ReferenceDetailUiState.Error -> ErrorState(
                    title = stringResource(Res.string.error_title),
                    message = state.error.message(),
                    retryLabel = stringResource(Res.string.action_retry),
                    onRetry = { onAction(ReferenceDetailAction.Retry) },
                )
                is ReferenceDetailUiState.Content -> DocumentBody(state.document)
            }
        }
    }
}

@Composable
private fun DocumentBody(document: ReferenceDocument, modifier: Modifier = Modifier) {
    // Content is centered and capped in width so it stays readable in a wide desktop window.
    val section = Modifier.contentMaxWidth().fillMaxWidth().padding(horizontal = 16.dp)
    AppLazyColumn(
        modifier = modifier.fillMaxSize(),
        horizontalAlignment = Alignment.CenterHorizontally,
        contentPadding = PaddingValues(bottom = 24.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp),
    ) {
        if (document.facts.isNotEmpty()) {
            item {
                FlowRow(
                    modifier = section,
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    document.facts.forEach { fact -> StatCard(label = fact.label.label(), value = fact.value) }
                }
            }
        }
        items(document.sections.size) { position -> Section(document.sections[position], section) }
    }
}

@Composable
private fun Section(section: ReferenceSection, modifier: Modifier = Modifier) {
    Column(modifier = modifier, verticalArrangement = Arrangement.spacedBy(8.dp)) {
        val heading = section.title?.label() ?: section.heading
        if (heading != null) {
            Text(
                heading,
                style = MaterialTheme.typography.titleLargeEmphasized,
                color = MaterialTheme.colorScheme.primary,
                modifier = Modifier.heading(),
            )
        }
        section.paragraphs.forEach { Text(it, style = MaterialTheme.typography.bodyLarge) }
    }
}

@PreviewLightDark
@Composable
private fun ReferenceDetailScreenLoadingPreview() {
    PreviewTheme {
        Surface { ReferenceDetailScreen(ReferenceDetailUiState.Loading, onAction = {}, onBack = {}) }
    }
}

@PreviewLightDark
@Composable
private fun ReferenceDetailScreenContentPreview() {
    PreviewTheme {
        Surface {
            ReferenceDetailScreen(
                state = ReferenceDetailUiState.Content(PreviewReference.wizard),
                onAction = {},
                onBack = {},
            )
        }
    }
}

@PreviewLightDark
@Composable
private fun ReferenceDetailScreenErrorPreview() {
    PreviewTheme {
        Surface {
            ReferenceDetailScreen(ReferenceDetailUiState.Error(DataError.NotFound), onAction = {}, onBack = {})
        }
    }
}
