package com.example.mvisimple.domain.repository

import com.example.mvisimple.domain.model.User
import kotlinx.coroutines.flow.Flow

/**
 * Repository interface for User operations.
 * 
 * Design Patterns Applied:
 * - Repository Pattern: Encapsulates data access logic
 * - Facade Pattern: Simplifies complex data operations
 * - Abstract Factory Pattern: Creates different data source implementations
 * 
 * SOLID Principles:
 * - DIP: High-level modules depend on abstraction, not concretions
 * - ISP: Interface segregated for user-specific operations
 * - OCP: Open for extension (new implementations) closed for modification
 * 
 * GRASP Patterns:
 * - Pure Fabrication: Repository doesn't represent real-world entity
 * - Low Coupling: Decouples domain from data layer
 * - Indirection: Provides indirect access to data sources
 * 
 * Benefits:
 * - Testability: Easy to mock for unit tests
 * - Flexibility: Can switch between different data sources
 * - Separation of Concerns: Domain doesn't know about data implementation
 * - Single Source of Truth: Centralized data access point
 */
interface UserRepository {
    
    /**
     * Get all users as Flow for reactive updates
     * Observer Pattern: Emits updates when data changes
     */
    fun getUsers(): Flow<Result<List<User>>>
    
    /**
     * Get single user by ID
     * Returns Result for error handling without exceptions
     */
    suspend fun getUserById(id: String): Result<User>
    
    /**
     * Create or update user
     * Command Pattern: Encapsulates the operation
     */
    suspend fun saveUser(user: User): Result<Unit>
    
    /**
     * Delete user by ID
     * Command Pattern: Encapsulates delete operation
     */
    suspend fun deleteUser(id: String): Result<Unit>
    
    /**
     * Search users by name
     * Strategy Pattern: Different search implementations possible
     */
    suspend fun searchUsers(query: String): Result<List<User>>
    
    /**
     * Get cached users for offline support
     * Cache Pattern: Provides local data when network unavailable
     */
    suspend fun getCachedUsers(): Result<List<User>>
    
    /**
     * Refresh users from remote source
     * Template Method Pattern: Defines refresh algorithm steps
     */
    suspend fun refreshUsers(): Result<Unit>
}
