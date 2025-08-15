package com.example.mvisimple.data.datasource

/**
 * Factory for creating Data Source instances.
 * 
 * Design Patterns Applied:
 * - Abstract Factory Pattern: Creates families of related data sources
 * - Factory Method Pattern: Creates objects without specifying exact classes
 * - Singleton Pattern: Single instance of factory (object declaration)
 * - Strategy Pattern: Different creation strategies based on configuration
 * 
 * SOLID Principles:
 * - SRP: Only responsible for creating data sources
 * - OCP: Open for new data source types, closed for modification
 * - DIP: Returns abstractions, not concrete implementations
 * 
 * GRASP Patterns:
 * - Creator: Responsible for creating data source instances
 * - Pure Fabrication: Factory doesn't represent real-world entity
 * - Low Coupling: Clients don't depend on concrete data sources
 * 
 * Benefits:
 * - Centralized Creation: Single place for data source instantiation
 * - Configuration Management: Easy switching between data sources
 * - Testability: Easy to provide mock factories for testing
 * - Dependency Management: Handles complex object creation
 */
object DataSourceFactory {
    
    /**
     * Create User Data Source based on configuration
     * Factory Method Pattern: Delegates creation to specific methods
     */
    fun createUserDataSource(type: DataSourceType): UserDataSource {
        return when (type) {
            DataSourceType.REMOTE -> createRemoteUserDataSource()
            DataSourceType.LOCAL -> createLocalUserDataSource()
        }
    }
    
    /**
     * Create Remote User Data Source
     * Template Method: Standard creation process
     */
    private fun createRemoteUserDataSource(): UserDataSource {
        // In real app, would inject API client, configure timeouts, etc.
        return UserRemoteDataSource().apply {
            // Configure remote data source
            println("Created Remote User Data Source with API configuration")
        }
    }
    
    /**
     * Create Local User Data Source
     * Template Method: Standard creation process
     */
    private fun createLocalUserDataSource(): UserDataSource {
        // In real app, would inject database, configure caching, etc.
        return UserLocalDataSource().apply {
            // Configure local data source
            println("Created Local User Data Source with cache configuration")
        }
    }
    
    /**
     * Create data source pair for Repository pattern
     * Composite Pattern: Creates related objects together
     */
    fun createUserDataSourcePair(): Pair<UserDataSource, UserDataSource> {
        return Pair(
            createUserDataSource(DataSourceType.REMOTE),
            createUserDataSource(DataSourceType.LOCAL)
        )
    }
}

/**
 * Configuration enum for data source types
 * Strategy Pattern: Different data source strategies
 */
enum class DataSourceType {
    REMOTE,
    LOCAL
}

/**
 * Configuration class for data source creation
 * Builder Pattern: Flexible configuration building
 */
data class DataSourceConfig(
    val enableCaching: Boolean = true,
    val cacheTimeout: Long = 300_000L, // 5 minutes
    val retryAttempts: Int = 3,
    val networkTimeout: Long = 30_000L, // 30 seconds
    val enableOfflineMode: Boolean = true
) {
    companion object {
        /**
         * Default configuration
         * Factory Method: Provides sensible defaults
         */
        fun default() = DataSourceConfig()
        
        /**
         * Testing configuration
         * Factory Method: Optimized for testing
         */
        fun forTesting() = DataSourceConfig(
            enableCaching = false,
            cacheTimeout = 1000L,
            retryAttempts = 1,
            networkTimeout = 5000L,
            enableOfflineMode = false
        )
    }
}
