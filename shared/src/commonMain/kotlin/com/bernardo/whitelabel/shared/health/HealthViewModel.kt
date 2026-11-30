package com.bernardo.whitelabel.shared.health

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.bernardo.whitelabel.core.network.HttpMethod
import com.bernardo.whitelabel.core.network.NetworkClient
import com.bernardo.whitelabel.core.network.NetworkRequest
import com.bernardo.whitelabel.core.network.execute
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

/** Calls `GET /health` and exposes the outcome as a single [HealthUiState]. */
internal class HealthViewModel(
    private val networkClient: NetworkClient,
) : ViewModel() {

    private val _state = MutableStateFlow<HealthUiState>(HealthUiState.Loading)
    val state: StateFlow<HealthUiState> = _state.asStateFlow()

    private var job: Job? = null

    init {
        load()
    }

    fun onAction(action: HealthAction) {
        when (action) {
            HealthAction.Refresh -> load()
        }
    }

    private fun load() {
        job?.cancel()
        _state.value = HealthUiState.Loading
        job = viewModelScope.launch {
            _state.value = networkClient
                .execute<String>(NetworkRequest(HttpMethod.GET, "/health"))
                .toHealthUiState()
        }
    }
}
