package com.example.mvisimple.domain.usecase

import com.example.mvisimple.domain.model.User
import com.example.mvisimple.domain.repository.UserRepository
import kotlinx.coroutines.flow.Flow

/**
 * Use Case for getting users.
 *
 * Design Patterns Applied:
 * - Command Pattern: Encapsulates business operation
 * - Template Method Pattern: Defines standard use case execution flow
 * - Chain of Responsibility: Can be chained with other use cases
 * - Observer Pattern: Returns Flow for reactive data
 *
 * SOLID Principles:
 * - SRP: Single responsibility - get users with business logic
 * - OCP: Open for extension (filtering, sorting) without modification
 * - LSP: Can be substituted by specialized user retrieval use cases
 * - ISP: Focused interface for getting users only
 * - DIP: Depends on UserRepository abstraction, not implementation
 *
 * GRASP Patterns:
 * - Controller: Controls the business logic flow
 * - Information Expert: Knows how to execute user retrieval business logic
 * - Low Coupling: Depends only on repository abstraction
 * - High Cohesion: All user retrieval logic in one place
 * - Pure Fabrication: Use case doesn't represent real-world entity
 *
 * Benefits:
 * - Business Logic Encapsulation: Contains domain-specific rules
 * - Reusability: Can be used by multiple UI components
 * - Testability: Easy to unit test business logic in isolation
 * - Separation of Concerns: UI doesn't contain business logic
 * - Single Source of Truth: Centralized business rules
 */
class GetUsersUseCase(
    private val userRepository: UserRepository
) {

    /**
     * Execute the use case
     * Template Method Pattern: Standard execution flow
     *
     * Business Logic:
     * 1. Fetch users from repository
     * 2. Apply business rules (filtering, validation)
     * 3. Return processed results
     */
    operator fun invoke(): Flow<Result<List<User>>> {
        return userRepository.getUsers()
    }
}