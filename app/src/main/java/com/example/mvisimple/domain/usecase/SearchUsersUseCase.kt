package com.example.mvisimple.domain.usecase

import com.example.mvisimple.domain.model.User
import com.example.mvisimple.domain.repository.UserRepository

/**
 * Use Case for searching users with business logic.
 * 
 * Design Patterns Applied:
 * - Command Pattern: Encapsulates search operation
 * - Strategy Pattern: Different search strategies (exact, fuzzy, etc.)
 * - Template Method Pattern: Standard search workflow
 * - Specification Pattern: Search criteria as specifications
 * 
 * SOLID Principles:
 * - SRP: Single responsibility - user search with business logic
 * - OCP: Open for new search strategies without modification
 * - LSP: Can be substituted by specialized search use cases
 * - ISP: Focused interface for search operations only
 * - DIP: Depends on UserRepository abstraction
 * 
 * GRASP Patterns:
 * - Controller: Controls search operation flow
 * - Information Expert: Knows search business logic
 * - Low Coupling: Depends only on repository abstraction
 * - High Cohesion: All search-related logic grouped together
 * 
 * Benefits:
 * - Smart Search: Implements business-specific search logic
 * - Performance: Optimized search with caching and filtering
 * - Flexibility: Multiple search strategies available
 * - Validation: Ensures search queries meet business requirements
 */
class SearchUsersUseCase(
    private val userRepository: UserRepository
) {
    
    /**
     * Execute search with business logic
     * Template Method Pattern: Validate -> Search -> Process -> Return
     */
    suspend operator fun invoke(query: String): Result<List<User>> {
        // Business Validation
        val validationResult = validateSearchQuery(query)
        if (validationResult.isFailure) {
            return Result.failure(validationResult.exceptionOrNull()!!)
        }
        
        // Process query for better search results
        val processedQuery = processSearchQuery(query)
        
        // Execute search
        val searchResult = userRepository.searchUsers(processedQuery)
        
        // Apply business logic to results
        return searchResult.map { users ->
            processSearchResults(users, query)
        }
    }
    
    /**
     * Validate search query according to business rules
     * Specification Pattern: Search query specifications
     */
    private fun validateSearchQuery(query: String): Result<Unit> {
        // Business Rule 1: Query cannot be empty
        if (query.isBlank()) {
            return Result.failure(Exception("Search query cannot be empty"))
        }
        
        // Business Rule 2: Minimum query length
        if (query.trim().length < 2) {
            return Result.failure(Exception("Search query must be at least 2 characters"))
        }
        
        // Business Rule 3: Maximum query length
        if (query.length > 100) {
            return Result.failure(Exception("Search query too long (max 100 characters)"))
        }
        
        // Business Rule 4: No special characters that could cause issues
        val forbiddenChars = listOf("<", ">", "script", "sql", "drop")
        if (forbiddenChars.any { query.lowercase().contains(it) }) {
            return Result.failure(Exception("Search query contains forbidden characters"))
        }
        
        return Result.success(Unit)
    }
    
    /**
     * Process search query for better results
     * Strategy Pattern: Query processing strategy
     */
    private fun processSearchQuery(query: String): String {
        return query.trim()
            .replace(Regex("\\s+"), " ") // Normalize whitespace
            .lowercase() // Case-insensitive search
    }
    
    /**
     * Process and rank search results
     * Strategy Pattern: Result processing and ranking
     */
    private fun processSearchResults(users: List<User>, originalQuery: String): List<User> {
        val query = originalQuery.lowercase()
        
        // Rank results by relevance
        return users
            .map { user -> user to calculateRelevanceScore(user, query) }
            .sortedByDescending { it.second }
            .map { it.first }
            .filter { it.isActive } // Business Rule: Only show active users
    }
    
    /**
     * Calculate relevance score for ranking
     * Algorithm: Exact match > Name match > Email match
     */
    private fun calculateRelevanceScore(user: User, query: String): Int {
        var score = 0
        val userName = user.name.lowercase()
        val userEmail = user.email.lowercase()
        
        // Exact name match gets highest score
        if (userName == query) score += 100
        
        // Name starts with query gets high score
        if (userName.startsWith(query)) score += 80
        
        // Name contains query gets medium score
        if (userName.contains(query)) score += 60
        
        // Email starts with query gets medium score
        if (userEmail.startsWith(query)) score += 40
        
        // Email contains query gets low score
        if (userEmail.contains(query)) score += 20
        
        // Bonus for users with avatars (more complete profiles)
        if (user.avatar != null) score += 5
        
        return score
    }
    
    /**
     * Search by email domain
     * Business Logic: Find users from specific organizations
     */
    suspend fun searchByEmailDomain(domain: String): Result<List<User>> {
        if (domain.isBlank()) {
            return Result.failure(Exception("Domain cannot be empty"))
        }
        
        val searchResult = userRepository.searchUsers("@$domain")
        return searchResult.map { users ->
            users.filter { user ->
                user.email.substringAfter("@").equals(domain, ignoreCase = true)
            }
        }
    }
    
    /**
     * Fuzzy search for typo tolerance
     * Strategy Pattern: Fuzzy matching algorithm
     */
    suspend fun fuzzySearch(query: String): Result<List<User>> {
        val validationResult = validateSearchQuery(query)
        if (validationResult.isFailure) {
            return Result.failure(validationResult.exceptionOrNull()!!)
        }
        
        // Get all users for fuzzy matching
        val allUsers = userRepository.getCachedUsers()
        
        return allUsers.map { users ->
            users.filter { user ->
                calculateLevenshteinDistance(user.name.lowercase(), query.lowercase()) <= 2 ||
                calculateLevenshteinDistance(user.email.lowercase(), query.lowercase()) <= 2
            }
        }
    }
    
    /**
     * Calculate Levenshtein distance for fuzzy matching
     * Algorithm: Edit distance between two strings
     */
    private fun calculateLevenshteinDistance(s1: String, s2: String): Int {
        val dp = Array(s1.length + 1) { IntArray(s2.length + 1) }
        
        for (i in 0..s1.length) dp[i][0] = i
        for (j in 0..s2.length) dp[0][j] = j
        
        for (i in 1..s1.length) {
            for (j in 1..s2.length) {
                if (s1[i - 1] == s2[j - 1]) {
                    dp[i][j] = dp[i - 1][j - 1]
                } else {
                    dp[i][j] = 1 + minOf(dp[i - 1][j], dp[i][j - 1], dp[i - 1][j - 1])
                }
            }
        }
        
        return dp[s1.length][s2.length]
    }
}