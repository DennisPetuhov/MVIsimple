package com.example.mvisimple.mvi

/**
 * Represents the UI state in the MVI pattern.
 * Immutable data class following the State pattern.
 * Ensures single source of truth for UI state.
 */
data class MainState(
    val isLoading: Boolean = false,
    val counter: Int = 0,
    val text: String = "",
    val error: String? = null,
    val isDataLoaded: Boolean = false
) {
    companion object {
        fun initial() = MainState()
    }
}