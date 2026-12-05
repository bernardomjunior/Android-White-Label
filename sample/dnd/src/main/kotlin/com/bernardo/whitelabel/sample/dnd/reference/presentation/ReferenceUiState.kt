package com.bernardo.whitelabel.sample.dnd.reference.presentation

import com.bernardo.whitelabel.sample.dnd.common.domain.DataError
import com.bernardo.whitelabel.sample.dnd.reference.domain.ReferenceDocument
import com.bernardo.whitelabel.sample.dnd.reference.domain.ReferenceEntry
import com.bernardo.whitelabel.sample.dnd.reference.domain.ReferenceKind

/** Everything the reference list screen shows. */
data class ReferenceUiState(
    val kind: ReferenceKind = ReferenceKind.Classes,
    val query: String = "",
    /** Whether the search field is shown (opened from the search button in the top bar). */
    val isSearchOpen: Boolean = false,
    val list: ReferenceListState = ReferenceListState.Loading,
)

sealed interface ReferenceListState {
    data object Loading : ReferenceListState

    /** The entries of the selected kind that match the search. */
    data class Content(val entries: List<ReferenceEntry>) : ReferenceListState

    /** The kind has entries but none match the search. */
    data object Empty : ReferenceListState

    data class Error(val error: DataError) : ReferenceListState
}

sealed interface ReferenceAction {
    data class KindSelected(val kind: ReferenceKind) : ReferenceAction
    data class QueryChanged(val query: String) : ReferenceAction
    data object SearchOpened : ReferenceAction

    /** Hides the search field and clears the search, so the full list shows again. */
    data object SearchClosed : ReferenceAction
    data object Retry : ReferenceAction
}

sealed interface ReferenceDetailUiState {
    data object Loading : ReferenceDetailUiState
    data class Content(val document: ReferenceDocument) : ReferenceDetailUiState
    data class Error(val error: DataError) : ReferenceDetailUiState
}

sealed interface ReferenceDetailAction {
    data object Retry : ReferenceDetailAction
}

/** The key that identifies an entry in the list-detail layout: `Classes/wizard`. */
internal fun entryKey(kind: ReferenceKind, index: String): String = "${kind.name}/$index"

/** Inverse of [entryKey], or null for a malformed key. */
internal fun parseEntryKey(key: String): Pair<ReferenceKind, String>? {
    val kind = ReferenceKind.entries.firstOrNull { key.startsWith("${it.name}/") } ?: return null
    return kind to key.removePrefix("${kind.name}/")
}
