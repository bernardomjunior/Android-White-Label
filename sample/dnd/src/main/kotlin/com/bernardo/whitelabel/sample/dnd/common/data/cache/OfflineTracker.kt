package com.bernardo.whitelabel.sample.dnd.common.data.cache

import com.bernardo.whitelabel.sample.dnd.common.domain.OfflineStatus
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

/** The writable side of [OfflineStatus]: `SrdApi` reports each request outcome here. */
internal class OfflineTracker : OfflineStatus {

    private val offline = MutableStateFlow(false)

    override val isOffline: StateFlow<Boolean> = offline.asStateFlow()

    fun report(isOffline: Boolean) {
        offline.value = isOffline
    }
}
