package com.bernardo.whitelabel.sample.dnd.common.domain

import kotlinx.coroutines.flow.StateFlow

/**
 * Whether the app currently has no connection to the API. It turns true when a request fails for
 * lack of connection (saved data is shown instead when there is any) and false again on the next
 * successful request. The UI shows one banner for it.
 */
interface OfflineStatus {
    val isOffline: StateFlow<Boolean>
}
