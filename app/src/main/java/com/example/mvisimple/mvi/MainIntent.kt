package com.example.mvisimple.mvi

/**
 * Represents user intentions/actions in the MVI pattern.
 * Follows the Command pattern for encapsulating user actions.
 */
sealed class MainIntent {
    object LoadData : MainIntent()
    data class UpdateCounter(val increment: Boolean) : MainIntent()
    data class UpdateText(val text: String) : MainIntent()
    object ClearText : MainIntent()
    object ShowError : MainIntent()
}