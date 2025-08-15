package com.example.mvisimple

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.mvisimple.di.AppContainer
import com.example.mvisimple.domain.model.User
import com.example.mvisimple.domain.usecase.GetUsersUseCase
import com.example.mvisimple.domain.usecase.SaveUserUseCase
import com.example.mvisimple.domain.usecase.SearchUsersUseCase
import com.example.mvisimple.mvi.MainEffect
import com.example.mvisimple.mvi.MainIntent
import com.example.mvisimple.mvi.MainState
import kotlinx.coroutines.channels.BufferOverflow
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.launch

/**
 * MainViewModel implementing MVI pattern with Clean Architecture.
 *
 * Design Patterns Applied:
 * - MVI Pattern: Model-View-Intent for unidirectional data flow
 * - Observer Pattern: StateFlow for reactive state observation
 * - Command Pattern: Intent handling encapsulates user actions
 * - State Pattern: MainState represents different UI states
 * - Facade Pattern: Simplifies interaction with multiple use cases
 * - Mediator Pattern: Coordinates between UI and business logic
 *
 * GOF Patterns:
 * - Command Pattern: Intent encapsulates user actions
 * - Observer Pattern: StateFlow for state observation
 * - State Pattern: MainState represents UI states
 * - Strategy Pattern: Different UI behaviors based on state
 * - Facade Pattern: ViewModel facades complex domain operations
 *
 * GRASP Patterns:
 * - Controller: ViewModel controls application flow
 * - Information Expert: ViewModel knows how to handle UI state
 * - Low Coupling: Depends only on use case abstractions
 * - High Cohesion: Related UI state management grouped together
 * - Pure Fabrication: ViewModel doesn't represent real-world entity
 * - Indirection: Provides indirect access to domain layer
 *
 * SOLID Principles:
 * - SRP: Single responsibility - UI state management and coordination
 * - OCP: Open for new intents/states, closed for modification
 * - LSP: Can be substituted by specialized ViewModels
 * - ISP: Depends only on needed use case interfaces
 * - DIP: Depends on use case abstractions, not concrete implementations
 *
 * Benefits:
 * - Unidirectional Data Flow: Predictable state changes
 * - Separation of Concerns: Clear boundaries between layers
 * - Testability: State-driven architecture is easily testable
 * - Reactive UI: Automatically updates when state changes
 * - Single Source of Truth: State centralized in ViewModel
 * - Business Logic Separation: Domain logic in use cases, not ViewModel
 * - Dependency Inversion: Testable through use case abstractions
 */
class MainViewModel(
    private val getUsersUseCase: GetUsersUseCase = AppContainer.getUsersUseCase,
    private val saveUserUseCase: SaveUserUseCase = AppContainer.saveUserUseCase,
    private val searchUsersUseCase: SearchUsersUseCase = AppContainer.searchUsersUseCase
) : ViewModel() {

    private val _state = MutableStateFlow(MainState.initial())
    val state: StateFlow<MainState> = _state.asStateFlow()

    private val _effect = MutableSharedFlow<MainEffect>(
        replay = 0,
        onBufferOverflow = BufferOverflow.DROP_OLDEST,
        extraBufferCapacity = 1
    )
    val effect = _effect.asSharedFlow()

    // Current users list for UI operations
    private var currentUsers: List<User> = emptyList()

    /**
     * Processes user intents and updates state accordingly.
     * Command Pattern: Each intent encapsulates a user action
     * Facade Pattern: Simplifies complex domain operations for UI
     */
    fun handleIntent(intent: MainIntent) {
        when (intent) {
            is MainIntent.LoadData -> loadUsers()
            is MainIntent.UpdateCounter -> updateCounter(intent.increment)
            is MainIntent.UpdateText -> updateText(intent.text)
            is MainIntent.ClearText -> clearText()
            is MainIntent.ShowError -> showError()
        }
    }

    /**
     * Load users using Clean Architecture approach
     * Template Method Pattern: Standard data loading workflow
     * Observer Pattern: Reactive data flow from use case
     */
    private fun loadUsers() {
        viewModelScope.launch {
            _state.value = _state.value.copy(isLoading = true, error = null)

            getUsersUseCase()
                .catch { exception ->
                    _state.value = _state.value.copy(
                        isLoading = false,
                        error = "Failed to load users: ${exception.message}"
                    )
                    _effect.emit(MainEffect.ShowSnackbar("Error loading users"))
                }
                .collect { result ->
                    result.fold(
                        onSuccess = { users ->
                            currentUsers = users
                            _state.value = _state.value.copy(
                                isLoading = false,
                                isDataLoaded = true,
                                error = null
                            )
                            _effect.emit(MainEffect.ShowToast("Loaded ${users.size} users successfully!"))
                        },
                        onFailure = { exception ->
                            _state.value = _state.value.copy(
                                isLoading = false,
                                error = exception.message
                            )
                            _effect.emit(MainEffect.ShowSnackbar("Failed to load users"))
                        }
                    )
                }
        }
    }

    /**
     * Update counter with milestone notifications
     * Strategy Pattern: Different counter behaviors based on value
     */
    private fun updateCounter(increment: Boolean) {
        val currentCounter = _state.value.counter
        val newCounter = if (increment) currentCounter + 1 else currentCounter - 1

        _state.value = _state.value.copy(counter = newCounter)

        // Send effect for milestone
        if (newCounter % 10 == 0 && newCounter > 0) {
            viewModelScope.launch {
                _effect.emit(MainEffect.ShowSnackbar("Milestone reached: $newCounter!"))
            }
        }
    }

    /**
     * Update text with search functionality
     * Strategy Pattern: Different text handling strategies
     */
    private fun updateText(text: String) {
        _state.value = _state.value.copy(text = text, error = null)

        // Auto-search when text length >= 2
        if (text.length >= 2) {
            searchUsers(text)
        }
    }

    /**
     * Clear text and reset search results
     * Command Pattern: Encapsulates clear operation
     */
    private fun clearText() {
        _state.value = _state.value.copy(text = "")
        viewModelScope.launch {
            _effect.emit(MainEffect.ShowToast("Search cleared"))
        }
    }

    /**
     * Show error for demonstration
     * Command Pattern: Encapsulates error display
     */
    private fun showError() {
        _state.value = _state.value.copy(error = "Something went wrong!")
        viewModelScope.launch {
            _effect.emit(MainEffect.ShowSnackbar("Demo error occurred"))
        }
    }

    /**
     * Search users using business logic
     * Strategy Pattern: Delegates to search use case
     */
    private fun searchUsers(query: String) {
        viewModelScope.launch {
            searchUsersUseCase(query).fold(
                onSuccess = { users ->
                    _effect.emit(MainEffect.ShowToast("Found ${users.size} users"))
                },
                onFailure = { exception ->
                    _state.value = _state.value.copy(error = exception.message)
                }
            )
        }
    }
}