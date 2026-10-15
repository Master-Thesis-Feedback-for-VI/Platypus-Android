package com.github.dayvil.platypus_android.ui

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.github.dayvil.platypus_android.data.AppJson
import com.github.dayvil.platypus_android.data.WelcomeMessage
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import kotlinx.serialization.encodeToString

data class HomeUiState(
    val name: String = "",
    val json: String = "",
    val isLoading: Boolean = false,
)

class HomeViewModel : ViewModel() {
    private val _uiState = MutableStateFlow(HomeUiState())
    val uiState = _uiState.asStateFlow()

    init {
        reload()
    }

    fun reload() {
        if (_uiState.value.isLoading) return
        _uiState.value = _uiState.value.copy(isLoading = true)
        viewModelScope.launch {
            // Local sample only; no network access is needed.
            _uiState.value = withContext(Dispatchers.Default) {
                val message = AppJson.decodeFromString<WelcomeMessage>(
                    """{"name":"Platypus"}""",
                )
                HomeUiState(name = message.name, json = AppJson.encodeToString(message))
            }
        }
    }
}
