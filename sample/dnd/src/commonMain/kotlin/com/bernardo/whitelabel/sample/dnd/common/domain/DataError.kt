package com.bernardo.whitelabel.sample.dnd.common.domain

/** Why loading data failed, in terms the UI can act on. Shared by every D&D feature. */
sealed interface DataError {
    /** The requested item does not exist (HTTP 404). */
    data object NotFound : DataError

    /** No connection, timeout or similar: retrying may help. */
    data object Network : DataError

    /** Anything else (server error, unreadable response). */
    data object Unexpected : DataError
}
