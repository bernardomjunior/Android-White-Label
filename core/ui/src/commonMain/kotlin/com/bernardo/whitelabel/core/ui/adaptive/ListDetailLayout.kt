package com.bernardo.whitelabel.core.ui.adaptive

import androidx.compose.material3.adaptive.layout.ListDetailPaneScaffold
import androidx.compose.material3.adaptive.layout.ListDetailPaneScaffoldRole
import androidx.compose.material3.adaptive.layout.PaneAdaptedValue
import androidx.compose.material3.adaptive.navigation.rememberListDetailPaneScaffoldNavigator
import androidx.compose.runtime.Composable
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Modifier
import androidx.navigationevent.NavigationEventInfo
import androidx.navigationevent.compose.NavigationBackHandler
import androidx.navigationevent.compose.rememberNavigationEventState
import kotlinx.coroutines.launch

/**
 * Adaptive list-detail layout. On compact windows it shows one pane at a time (list, then detail,
 * with back going to the list). On wider windows both panes are side by side and the detail pane
 * shows [emptyDetail] until something is selected. System back (Android) returns from the detail.
 *
 * Items are identified by a String key (for example an API index), which survives configuration
 * changes.
 *
 * @param list the list pane. Receives the selected key (to highlight it) and a callback to select one.
 * @param detail the detail pane for a key. `onBack` is non-null only when the detail is shown alone
 * (compact windows), so the screen can show a back button only when it is needed. `replace` swaps
 * the shown detail for another key without leaving the old one in the back history, or closes the
 * detail when given null (for example after the shown item was created or deleted).
 * @param emptyDetail shown in the detail pane when nothing is selected (wide windows only).
 */
@Composable
fun ListDetailLayout(
    list: @Composable (selectedKey: String?, onSelect: (String) -> Unit) -> Unit,
    detail: @Composable (key: String, onBack: (() -> Unit)?, replace: (String?) -> Unit) -> Unit,
    emptyDetail: @Composable () -> Unit,
    modifier: Modifier = Modifier,
) {
    val navigator = rememberListDetailPaneScaffoldNavigator<String>()
    val scope = rememberCoroutineScope()
    val selectedKey = navigator.currentDestination?.contentKey
    val detailShownAlone = navigator.scaffoldValue[ListDetailPaneScaffoldRole.List] == PaneAdaptedValue.Hidden
    val goBack: () -> Unit = { scope.launch { navigator.navigateBack() } }
    val replace: (String?) -> Unit = { key ->
        scope.launch {
            navigator.navigateBack()
            if (key != null) navigator.navigateTo(ListDetailPaneScaffoldRole.Detail, key)
        }
    }

    // Only when the detail covers the list; on wide windows back leaves the screen as usual.
    NavigationBackHandler(
        state = rememberNavigationEventState(NavigationEventInfo.None),
        isBackEnabled = detailShownAlone && navigator.canNavigateBack(),
        onBackCancelled = {},
        onBackCompleted = goBack,
    )

    ListDetailPaneScaffold(
        directive = navigator.scaffoldDirective,
        value = navigator.scaffoldValue,
        modifier = modifier,
        listPane = {
            list(selectedKey) { key ->
                scope.launch { navigator.navigateTo(ListDetailPaneScaffoldRole.Detail, key) }
            }
        },
        detailPane = {
            if (selectedKey == null) {
                emptyDetail()
            } else {
                detail(selectedKey, if (detailShownAlone) goBack else null, replace)
            }
        },
    )
}
