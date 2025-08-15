package com.example.mvisimple.data.repository

import com.example.mvisimple.data.datasource.UserDataSource
import com.example.mvisimple.data.datasource.UserLocalDataSource
import com.example.mvisimple.domain.model.User
import com.example.mvisimple.domain.repository.UserRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flow

/**
 * Implementation of UserRepository using Repository Pattern.
 * 
 * Design Patterns Applied:
 * - Repository Pattern: Encapsulates data access logic
 * - Facade Pattern: Simplifies interaction with multiple data sources
 * - Template Method Pattern: Defines standard data access workflow
 * - Cache-Aside Pattern: Manages cache alongside main data store
 * - Circuit Breaker Pattern: Handles failures gracefully
 * 
 * SOLID Principles:
 * - SRP: Handles only user data coordination between sources
 * - OCP: Open for new data source types without modification
 * - LSP: Can be substituted wherever UserRepository is expected
 * - ISP: Implements only UserRepository interface methods
 * - DIP: Depends on UserDataSource abstraction, not concrete classes
 * 
 * GRASP Patterns:
 * - Controller: Coordinates between remote and local data sources
 * - Information Expert: Knows how to manage user data flow
 * - Low Coupling: Depends only on abstractions
 * - High Cohesion: All user data operations grouped together
 * - Pure Fabrication: Repository doesn't represent real-world entity
 * - Indirection: Provides indirect access to data sources
 * 
 * Benefits:
 * - Offline Support: Falls back to local data when remote fails
 * - Performance: Uses cache for fast data access
 * - Error Handling: Graceful degradation on failures
 * - Testability: Easy to mock data sources
 * - Single Source of Truth: Coordinates multiple data sources
 * - Reactive Updates: Provides Flow for real-time data changes
 */
class UserRepositoryImpl(
    private val remoteDataSource: UserDataSource,
    private val localDataSource: UserDataSource
) : UserRepository {
    
    /**
     * Get users with cache-first strategy
     * Cache-Aside Pattern: Check cache first, then remote
     * Observer Pattern: Returns Flow for reactive updates
     */
    override fun getUsers(): Flow<Result<List<User>>> = flow {
        try {
            // Strategy 1: Try to get cached data first for fast response
            val cachedUsers = localDataSource.getUsers()
            if (cachedUsers.isNotEmpty()) {
                emit(Result.success(cachedUsers))
            }
            
            // Strategy 2: Fetch fresh data from remote
            val remoteUsers = remoteDataSource.getUsers()
            
            // Cache the fresh data
            remoteUsers.forEach { localDataSource.saveUser(it) }
            
            // Emit fresh data
            emit(Result.success(remoteUsers))
            
        } catch (exception: Exception) {
            // Circuit Breaker Pattern: Fallback to cached data on failure
            try {
                val cachedUsers = localDataSource.getUsers()
                if (cachedUsers.isNotEmpty()) {
                    emit(Result.success(cachedUsers))
                } else {
                    emit(Result.failure(exception))
                }
            } catch (cacheException: Exception) {
                emit(Result.failure(exception))
            }
        }
    }
    
    /**
     * Get user by ID with cache-first strategy
     * Template Method Pattern: Standard retrieval workflow
     */
    override suspend fun getUserById(id: String): Result<User> {
        return try {
            // Try cache first
            localDataSource.getUserById(id)?.let { cachedUser ->
                return Result.success(cachedUser)
            }
            
            // Fallback to remote
            remoteDataSource.getUserById(id)?.let { remoteUser ->
                localDataSource.saveUser(remoteUser) // Cache for future use
                Result.success(remoteUser)
            } ?: Result.failure(Exception("User not found: $id"))
            
        } catch (exception: Exception) {
            Result.failure(exception)
        }
    }
    
    /**
     * Save user with write-through strategy
     * Write-Through Pattern: Write to both sources simultaneously
     */
    override suspend fun saveUser(user: User): Result<Unit> {
        return try {
            // Save to remote first (source of truth)
            remoteDataSource.saveUser(user)
            
            // Then update local cache
            localDataSource.saveUser(user)
            
            Result.success(Unit)
        } catch (exception: Exception) {
            // If remote fails, still save to local for offline editing
            try {
                localDataSource.saveUser(user)
                Result.failure(Exception("Saved locally only: ${exception.message}"))
            } catch (localException: Exception) {
                Result.failure(exception)
            }
        }
    }
    
    /**
     * Delete user with write-through strategy
     * Command Pattern: Encapsulates delete operation across sources
     */
    override suspend fun deleteUser(id: String): Result<Unit> {
        return try {
            // Delete from remote first
            remoteDataSource.deleteUser(id)
            
            // Then delete from local cache
            localDataSource.deleteUser(id)
            
            Result.success(Unit)
        } catch (exception: Exception) {
            Result.failure(exception)
        }
    }
    
    /**
     * Search users across both data sources
     * Strategy Pattern: Combines results from multiple sources
     */
    override suspend fun searchUsers(query: String): Result<List<User>> {
        return try {
            // Search remote for most up-to-date results
            val remoteResults = remoteDataSource.searchUsers(query)
            Result.success(remoteResults)
        } catch (exception: Exception) {
            // Fallback to local search
            try {
                val localResults = localDataSource.searchUsers(query)
                Result.success(localResults)
            } catch (localException: Exception) {
                Result.failure(exception)
            }
        }
    }
    
    /**
     * Get cached users for offline access
     * Cache Pattern: Direct access to cached data
     */
    override suspend fun getCachedUsers(): Result<List<User>> {
        return try {
            val cachedUsers = localDataSource.getUsers()
            Result.success(cachedUsers)
        } catch (exception: Exception) {
            Result.failure(exception)
        }
    }
    
    /**
     * Refresh users from remote source
     * Template Method Pattern: Standard refresh workflow
     */
    override suspend fun refreshUsers(): Result<Unit> {
        return try {
            // Clear local cache
            localDataSource.clearAll()
            
            // Fetch fresh data from remote
            val freshUsers = remoteDataSource.getUsers()
            
            // Cache fresh data
            if (localDataSource is UserLocalDataSource) {
                localDataSource.cacheUsers(freshUsers)
            } else {
                freshUsers.forEach { localDataSource.saveUser(it) }
            }
            
            Result.success(Unit)
        } catch (exception: Exception) {
            Result.failure(exception)
        }
    }
}
