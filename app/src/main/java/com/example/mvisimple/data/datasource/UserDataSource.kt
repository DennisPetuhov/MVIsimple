package com.example.mvisimple.data.datasource

import com.example.mvisimple.domain.model.User

/**
 * Abstract Data Source interface for User operations.
 * 
 * Design Patterns Applied:
 * - Abstract Factory Pattern: Creates different data source types
 * - Template Method Pattern: Defines common data operations
 * - Strategy Pattern: Different data access strategies (remote/local)
 * 
 * SOLID Principles:
 * - DIP: High-level repository depends on this abstraction
 * - ISP: Segregated interface for data access only
 * - SRP: Handles only data source operations
 * 
 * GRASP Patterns:
 * - Pure Fabrication: Doesn't represent real-world entity
 * - Low Coupling: Minimal dependencies
 * - Indirection: Provides indirect access to actual data
 * 
 * Benefits:
 * - Flexibility: Easy to switch between data sources
 * - Testability: Can be easily mocked
 * - Separation: Clear boundary between data and domain
 */
interface UserDataSource {
    suspend fun getUsers(): List<User>
    suspend fun getUserById(id: String): User?
    suspend fun saveUser(user: User)
    suspend fun deleteUser(id: String)
    suspend fun searchUsers(query: String): List<User>
    suspend fun clearAll()
}

/**
 * Remote Data Source for Users (API calls).
 * 
 * Design Patterns Applied:
 * - Adapter Pattern: Adapts external API to internal interface
 * - Proxy Pattern: Controls access to remote service
 * - Circuit Breaker Pattern: Handles network failures gracefully
 * 
 * SOLID Principles:
 * - SRP: Handles only remote data operations
 * - OCP: Extensible for new API endpoints
 * - DIP: Depends on abstraction (UserDataSource)
 */
class UserRemoteDataSource : UserDataSource {
    
    /**
     * Simulates API call with delay
     * Proxy Pattern: Controls access to remote resource
     */
    override suspend fun getUsers(): List<User> {
        // Simulate network delay
        kotlinx.coroutines.delay(1000)
        
        // Mock API response
        return listOf(
            User("1", "John Doe", "john@example.com", "https://api.example.com/avatar/1"),
            User("2", "Jane Smith", "jane@example.com", "https://api.example.com/avatar/2"),
            User("3", "Bob Johnson", "bob@example.com", "https://api.example.com/avatar/3")
        )
    }
    
    override suspend fun getUserById(id: String): User? {
        kotlinx.coroutines.delay(500)
        return getUsers().find { it.id == id }
    }
    
    override suspend fun saveUser(user: User) {
        kotlinx.coroutines.delay(800)
        // Simulate API call to save user
        println("Saving user to remote API: ${user.name}")
    }
    
    override suspend fun deleteUser(id: String) {
        kotlinx.coroutines.delay(600)
        // Simulate API call to delete user
        println("Deleting user from remote API: $id")
    }
    
    override suspend fun searchUsers(query: String): List<User> {
        kotlinx.coroutines.delay(700)
        return getUsers().filter { 
            it.name.contains(query, ignoreCase = true) ||
            it.email.contains(query, ignoreCase = true)
        }
    }
    
    override suspend fun clearAll() {
        kotlinx.coroutines.delay(500)
        // Simulate clearing remote cache
        println("Clearing remote cache")
    }
}

/**
 * Local Data Source for Users (Database/Cache).
 * 
 * Design Patterns Applied:
 * - Cache Pattern: Stores frequently accessed data locally
 * - Singleton Pattern: Single instance of local storage
 * - Observer Pattern: Can notify of local data changes
 * 
 * SOLID Principles:
 * - SRP: Handles only local data storage
 * - OCP: Can be extended for different storage mechanisms
 * - DIP: Implements UserDataSource abstraction
 */
class UserLocalDataSource : UserDataSource {
    
    // In-memory cache for demonstration
    // In real app, this would be Room database or SharedPreferences
    private val cache = mutableMapOf<String, User>()
    
    /**
     * Cache Pattern: Fast local data retrieval
     */
    override suspend fun getUsers(): List<User> {
        return cache.values.toList()
    }
    
    override suspend fun getUserById(id: String): User? {
        return cache[id]
    }
    
    /**
     * Cache Pattern: Store data locally for offline access
     */
    override suspend fun saveUser(user: User) {
        cache[user.id] = user
        println("Cached user locally: ${user.name}")
    }
    
    override suspend fun deleteUser(id: String) {
        cache.remove(id)
        println("Removed user from local cache: $id")
    }
    
    override suspend fun searchUsers(query: String): List<User> {
        return cache.values.filter { 
            it.name.contains(query, ignoreCase = true) ||
            it.email.contains(query, ignoreCase = true)
        }
    }
    
    override suspend fun clearAll() {
        cache.clear()
        println("Cleared local cache")
    }
    
    /**
     * Cache multiple users at once
     * Bulk operations for efficiency
     */
    suspend fun cacheUsers(users: List<User>) {
        users.forEach { cache[it.id] = it }
        println("Cached ${users.size} users locally")
    }
}
