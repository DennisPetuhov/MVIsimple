package com.example.mvisimple.domain.usecase

import com.example.mvisimple.domain.model.User
import com.example.mvisimple.domain.repository.UserRepository

/**
 * Use Case for saving users with business validation.
 * 
 * Design Patterns Applied:
 * - Command Pattern: Encapsulates save operation with validation
 * - Template Method Pattern: Defines validation and save workflow
 * - Specification Pattern: Business rules as specifications
 * - Chain of Responsibility: Multiple validation rules can be chained
 * 
 * SOLID Principles:
 * - SRP: Single responsibility - save user with business validation
 * - OCP: Open for new validation rules without modification
 * - LSP: Can be substituted by specialized save use cases
 * - ISP: Focused interface for saving users only
 * - DIP: Depends on UserRepository abstraction
 * 
 * GRASP Patterns:
 * - Controller: Controls save operation flow
 * - Information Expert: Knows business rules for user saving
 * - Low Coupling: Minimal dependencies on concrete classes
 * - High Cohesion: All save-related logic grouped together
 * 
 * Benefits:
 * - Business Validation: Ensures data integrity before saving
 * - Error Prevention: Catches invalid data early
 * - Consistency: Same validation rules across the application
 * - Maintainability: Business rules centralized in one place
 */
class SaveUserUseCase(
    private val userRepository: UserRepository
) {
    
    /**
     * Execute save with business validation
     * Template Method Pattern: Validate -> Save -> Return Result
     */
    suspend operator fun invoke(user: User): Result<Unit> {
        // Business Validation
        val validationResult = validateUser(user)
        if (validationResult.isFailure) {
            return validationResult
        }
        
        // Apply business transformations
        val processedUser = processUser(user)
        
        // Save through repository
        return userRepository.saveUser(processedUser)
    }
    
    /**
     * Validate user according to business rules
     * Specification Pattern: Each rule is a specification
     */
    private fun validateUser(user: User): Result<Unit> {
        // Business Rule 1: Name cannot be empty
        if (user.name.isBlank()) {
            return Result.failure(Exception("User name cannot be empty"))
        }
        
        // Business Rule 2: Name must be reasonable length
        if (user.name.length < 2 || user.name.length > 50) {
            return Result.failure(Exception("User name must be between 2 and 50 characters"))
        }
        
        // Business Rule 3: Email must be valid format
        if (!user.hasValidEmail()) {
            return Result.failure(Exception("User email must be valid format"))
        }
        
        // Business Rule 4: Email must not be from blocked domains
        val blockedDomains = listOf("spam.com", "fake.com", "test.com")
        val emailDomain = user.email.substringAfter("@").lowercase()
        if (emailDomain in blockedDomains) {
            return Result.failure(Exception("Email domain is not allowed: $emailDomain"))
        }
        
        // Business Rule 5: ID must be provided for updates
        if (user.id.isBlank()) {
            return Result.failure(Exception("User ID cannot be empty"))
        }
        
        return Result.success(Unit)
    }
    
    /**
     * Apply business transformations to user data
     * Strategy Pattern: Different processing strategies can be applied
     */
    private fun processUser(user: User): User {
        return user.copy(
            name = user.name.trim().replaceFirstChar { it.uppercase() },
            email = user.email.trim().lowercase()
        )
    }
    
    /**
     * Save user with duplicate check
     * Business Logic: Prevent duplicate users
     */
    suspend fun saveWithDuplicateCheck(user: User): Result<Unit> {
        // Check for existing user with same email
        val existingUser = userRepository.getUserById(user.id)
        if (existingUser.isSuccess && existingUser.getOrNull()?.email == user.email) {
            return Result.failure(Exception("User with this email already exists"))
        }
        
        return invoke(user)
    }
    
    /**
     * Create new user with generated ID
     * Factory Method Pattern: Creates user with business-generated ID
     */
    suspend fun createNewUser(name: String, email: String): Result<Unit> {
        val newUser = User(
            id = generateUserId(),
            name = name,
            email = email,
            isActive = true // Business Rule: New users are active by default
        )
        
        return invoke(newUser)
    }
    
    /**
     * Generate unique user ID
     * Business Logic: ID generation strategy
     */
    private fun generateUserId(): String {
        return "user_${System.currentTimeMillis()}_${(1000..9999).random()}"
    }
}