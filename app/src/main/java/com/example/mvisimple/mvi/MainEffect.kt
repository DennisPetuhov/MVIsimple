package com.example.mvisimple.mvi

/**
 * Represents side effects in the MVI pattern.
 * Used for one-time events like navigation, showing snackbars, etc.
 * Follows the Observer pattern for handling side effects.
 */
sealed class MainEffect {
    data class ShowToast(val message: String) : MainEffect()
    object NavigateToDetails : MainEffect()
    data class ShowSnackbar(val message: String) : MainEffect()
}