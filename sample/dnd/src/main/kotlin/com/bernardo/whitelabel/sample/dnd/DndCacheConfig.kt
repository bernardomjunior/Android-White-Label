package com.bernardo.whitelabel.sample.dnd

import kotlin.time.Duration
import kotlin.time.Duration.Companion.days

/**
 * How the sample app caches API responses.
 *
 * @property enabled when false nothing is read from or written to the cache (used in mock builds,
 * so mock data never shadows the real API).
 * @property timeToLive how long a cached response is used without asking the API again. The SRD
 * content almost never changes, so the default is long. A stale entry is still used as a fallback
 * when the API cannot be reached.
 */
data class DndCacheConfig(
    val enabled: Boolean = true,
    val timeToLive: Duration = 7.days,
)
