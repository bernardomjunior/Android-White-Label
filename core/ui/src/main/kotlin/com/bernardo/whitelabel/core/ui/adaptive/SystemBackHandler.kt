package com.bernardo.whitelabel.core.ui.adaptive

import androidx.compose.runtime.Composable
import androidx.navigationevent.NavigationEventInfo
import androidx.navigationevent.compose.NavigationBackHandler
import androidx.navigationevent.compose.rememberNavigationEventState

/**
 * Calls [onBack] on the platform's back gesture or button (Android system back) while [enabled].
 * Wraps the multiplatform navigation-event API so features do not depend on it directly.
 */
@Composable
fun SystemBackHandler(enabled: Boolean, onBack: () -> Unit) {
    NavigationBackHandler(
        state = rememberNavigationEventState(NavigationEventInfo.None),
        isBackEnabled = enabled,
        onBackCancelled = {},
        onBackCompleted = onBack,
    )
}
