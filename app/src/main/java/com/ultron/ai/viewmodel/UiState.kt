package com.ultron.ai.viewmodel

data class UiState(
    val isLoading: Boolean = false,
    val message: String = "",
    val error: String = ""
)
