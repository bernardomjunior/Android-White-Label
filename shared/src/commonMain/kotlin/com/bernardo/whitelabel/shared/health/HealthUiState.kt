package com.bernardo.whitelabel.shared.health

import com.bernardo.whitelabel.core.network.NetworkResult

/** What the sample screen shows. */
internal sealed interface HealthUiState {
    data object Loading : HealthUiState

    data class Success(val statusCode: Int, val body: String) : HealthUiState

    /** [statusCode] is set only for [HealthFailureKind.Http]. [detail] is the technical message, if any. */
    data class Failure(
        val kind: HealthFailureKind,
        val statusCode: Int? = null,
        val detail: String? = null,
    ) : HealthUiState
}

internal enum class HealthFailureKind { Http, Timeout, Serialization, Generic }

/** User actions on the sample screen. */
internal sealed interface HealthAction {
    data object Refresh : HealthAction
}

internal fun NetworkResult<String>.toHealthUiState(): HealthUiState = when (this) {
    is NetworkResult.Success -> HealthUiState.Success(statusCode, data)
    is NetworkResult.Failure.Http -> HealthUiState.Failure(HealthFailureKind.Http, statusCode, body)
    is NetworkResult.Failure.Timeout -> HealthUiState.Failure(HealthFailureKind.Timeout, detail = cause.message)
    is NetworkResult.Failure.Serialization ->
        HealthUiState.Failure(HealthFailureKind.Serialization, detail = cause.message)
    is NetworkResult.Failure.Generic -> HealthUiState.Failure(HealthFailureKind.Generic, detail = cause.message)
}
