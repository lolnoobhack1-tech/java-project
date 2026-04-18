/**
 * Repository Interface for Player Performance Data Access
 * This interface extends Spring Data JPA's JpaRepository to provide CRUD operations
 * for PlayerPerformance entities. Spring Data JPA automatically generates implementations
 * for all standard database operations at runtime.
 */
package com.DL4J.player_performance_ai.repository;

// Spring Data JPA imports
import com.DL4J.player_performance_ai.model.PlayerPerformance;  // The entity this repository manages
import org.springframework.data.jpa.repository.JpaRepository;     // Base interface providing CRUD operations
import org.springframework.stereotype.Repository;                 // Marks this as a Spring repository component

/**
 * Player Performance Repository Interface
 * Extends JpaRepository to inherit standard database operations like save, findAll, findById, delete, etc.
 * Spring Data JPA automatically generates the implementation at runtime based on method naming conventions.
 *
 * Generic parameters:
 * - PlayerPerformance: The entity type this repository manages
 * - Long: The type of the entity's primary key (ID)
 */
@Repository  // Marks this interface as a Spring repository bean for dependency injection
public interface PlayerPerformanceRepository extends JpaRepository<PlayerPerformance, Long> {

    // No additional methods needed - JpaRepository provides:
    // save(entity) - Insert or update entity
    // findAll() - Retrieve all entities
    // findById(id) - Find entity by primary key
    // delete(entity) - Delete specific entity
    // deleteById(id) - Delete entity by primary key
    // existsById(id) - Check if entity exists
    // count() - Count total entities

    // Additional query methods can be added here using Spring Data JPA naming conventions
    // Example: findByPlayerName(String name) - would find players by name
    // Example: findByPosition(String position) - would find players by position
}
