package com.example.mvisimple.domain.model

/**
 * Domain Entity representing a User.
 * 
 * Design Patterns Applied:
 * - Entity Pattern: Pure business object without dependencies
 * - Value Object Pattern: Immutable data structure
 * 
 * SOLID Principles:
 * - SRP: Only represents user data structure
 * - OCP: Can be extended without modification
 * 
 * Benefits:
 * - Domain Independence: No framework dependencies
 * - Immutability: Thread-safe and predictable
 * - High Cohesion: Related user properties grouped together
 */
data class User(
    val id: String,
    val name: String,
    val email: String,
    val avatar: String? = null,
    val isActive: Boolean = true
) {
    companion object {
        fun empty() = User(
            id = "",
            name = "",
            email = ""
        )
    }
    
    /**
     * Business logic: Check if user has valid email
     * Following Information Expert GRASP pattern
     */
    fun hasValidEmail(): Boolean = email.contains("@") && email.contains(".")
    
    /**
     * Business logic: Get display name
     * Encapsulates business rules within the entity
     */
    fun getDisplayName(): String = name.ifEmpty { email.substringBefore("@") }
}
