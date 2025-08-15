package com.example.mvisimple.di

import com.example.mvisimple.data.datasource.DataSourceFactory
import com.example.mvisimple.data.datasource.DataSourceType
import com.example.mvisimple.data.repository.UserRepositoryImpl
import com.example.mvisimple.domain.repository.UserRepository
import com.example.mvisimple.domain.usecase.GetUsersUseCase
import com.example.mvisimple.domain.usecase.SaveUserUseCase
import com.example.mvisimple.domain.usecase.SearchUsersUseCase

/**
 * Manual Dependency Injection Container.
 * 
 * Design Patterns Applied:
 * - Dependency Injection Pattern: Provides dependencies to classes
 * - Service Locator Pattern: Central registry for services
 * - Singleton Pattern: Single instance of container
 * - Factory Pattern: Creates and manages object instances
 * - Abstract Factory Pattern: Creates families of related objects
 * 
 * SOLID Principles:
 * - SRP: Single responsibility - managing dependencies
 * - OCP: Open for new dependencies without modification
 * - LSP: Dependencies can be substituted by implementations
 * - ISP: Provides only needed dependencies to each class
 * - DIP: High-level modules depend on abstractions provided here
 * 
 * GRASP Patterns:
 * - Creator: Responsible for creating object instances
 * - Controller: Controls dependency creation and lifecycle
 * - Low Coupling: Decouples classes from their dependencies
 * - High Cohesion: All dependency management in one place
 * - Pure Fabrication: Container doesn't represent real-world entity
 * - Indirection: Provides indirect access to dependencies
 * 
 * Benefits:
 * - Testability: Easy to provide mock dependencies for testing
 * - Flexibility: Can switch implementations without changing clients
 * - Lifecycle Management: Controls object creation and disposal
 * - Configuration: Central place for dependency configuration
 * - Separation of Concerns: Classes focus on business logic, not dependency creation
 */
object AppContainer {
    
    // Lazy initialization for performance
    // Singleton Pattern: Single instances of expensive objects
    
    /**
     * User Repository - Single Source of Truth for user data
     * Repository Pattern: Abstracts data access complexity
     */
    val userRepository: UserRepository by lazy {
        val (remoteDataSource, localDataSource) = DataSourceFactory.createUserDataSourcePair()
        UserRepositoryImpl(remoteDataSource, localDataSource)
    }
    
    /**
     * Get Users Use Case - Business logic for user retrieval
     * Command Pattern: Encapsulates business operation
     */
    val getUsersUseCase: GetUsersUseCase by lazy {
        GetUsersUseCase(userRepository)
    }
    
    /**
     * Save User Use Case - Business logic for user saving
     * Command Pattern: Encapsulates save operation with validation
     */
    val saveUserUseCase: SaveUserUseCase by lazy {
        SaveUserUseCase(userRepository)
    }
    
    /**
     * Search Users Use Case - Business logic for user searching
     * Command Pattern: Encapsulates search operation
     */
    val searchUsersUseCase: SearchUsersUseCase by lazy {
        SearchUsersUseCase(userRepository)
    }
    
    /**
     * Create test container with mock dependencies
     * Factory Method Pattern: Creates test-specific configuration
     */
    fun createTestContainer(): TestAppContainer {
        return TestAppContainer()
    }
}

/**
 * Test Container for unit testing with mock dependencies.
 * 
 * Design Patterns Applied:
 * - Test Double Pattern: Provides mock implementations
 * - Factory Pattern: Creates test-specific dependencies
 * - Strategy Pattern: Different behavior for testing
 * 
 * Benefits:
 * - Fast Tests: No network calls or database operations
 * - Predictable: Controlled test data and behavior
 * - Isolated: Tests don't depend on external systems
 */
class TestAppContainer {
    
    // Mock repository for testing
    val mockUserRepository: UserRepository by lazy {
        MockUserRepository()
    }
    
    val getUsersUseCase: GetUsersUseCase by lazy {
        GetUsersUseCase(mockUserRepository)
    }
    
    val saveUserUseCase: SaveUserUseCase by lazy {
        SaveUserUseCase(mockUserRepository)
    }
    
    val searchUsersUseCase: SearchUsersUseCase by lazy {
        SearchUsersUseCase(mockUserRepository)
    }
}

/**
 * Mock Repository for testing purposes.
 * 
 * Design Patterns Applied:
 * - Test Double Pattern: Fake implementation for testing
 * - Singleton Pattern: Maintains test data state
 * - Observer Pattern: Can notify observers of changes
 */
private class MockUserRepository : UserRepository {
    
    private val testUsers = mutableListOf(
        com.example.mvisimple.domain.model.User("1", "Test User 1", "test1@example.com"),
        com.example.mvisimple.domain.model.User("2", "Test User 2", "test2@example.com")
    )
    
    override fun getUsers(): kotlinx.coroutines.flow.Flow<Result<List<com.example.mvisimple.domain.model.User>>> {
        return kotlinx.coroutines.flow.flowOf(Result.success(testUsers.toList()))
    }
    
    override suspend fun getUserById(id: String): Result<com.example.mvisimple.domain.model.User> {
        val user = testUsers.find { it.id == id }
        return if (user != null) {
            Result.success(user)
        } else {
            Result.failure(Exception("User not found: $id"))
        }
    }
    
    override suspend fun saveUser(user: com.example.mvisimple.domain.model.User): Result<Unit> {
        val existingIndex = testUsers.indexOfFirst { it.id == user.id }
        if (existingIndex >= 0) {
            testUsers[existingIndex] = user
        } else {
            testUsers.add(user)
        }
        return Result.success(Unit)
    }
    
    override suspend fun deleteUser(id: String): Result<Unit> {
        val removed = testUsers.removeIf { it.id == id }
        return if (removed) {
            Result.success(Unit)
        } else {
            Result.failure(Exception("User not found: $id"))
        }
    }
    
    override suspend fun searchUsers(query: String): Result<List<com.example.mvisimple.domain.model.User>> {
        val results = testUsers.filter { 
            it.name.contains(query, ignoreCase = true) ||
            it.email.contains(query, ignoreCase = true)
        }
        return Result.success(results)
    }
    
    override suspend fun getCachedUsers(): Result<List<com.example.mvisimple.domain.model.User>> {
        return Result.success(testUsers.toList())
    }
    
    override suspend fun refreshUsers(): Result<Unit> {
        // Mock refresh - no actual operation needed
        return Result.success(Unit)
    }
}
