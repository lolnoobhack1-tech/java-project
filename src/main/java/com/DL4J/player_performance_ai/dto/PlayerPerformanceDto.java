/**
 * Data Transfer Object (DTO) for Player Performance Data
 * This class represents the data structure used for transferring player performance
 * information between different layers of the application (API requests/responses).
 *
 * DTOs are used to decouple the internal entity structure from the external API contract,
 * providing better control over what data is exposed and how it's structured.
 */
package com.DL4J.player_performance_ai.dto;

// Java utility imports
import lombok.*;  // Lombok library for reducing boilerplate code

// Serialization import for converting objects to/from JSON
import java.io.Serializable;  // Required for objects that need to be serialized (e.g., for JSON conversion)

/**
 * PlayerPerformanceDto - Data Transfer Object
 * This class mirrors the PlayerPerformance entity but serves as the external API contract.
 * It contains the same fields as the entity but provides separation between database schema
 * and API representation.
 *
 * Lombok Annotations:
 * - @Setter: Generates setter methods for all fields
 * - @Getter: Generates getter methods for all fields
 * - @ToString: Generates toString() method for debugging
 * - @AllArgsConstructor: Generates constructor with all fields
 * - @NoArgsConstructor: Generates no-argument constructor (required for JSON deserialization)
 */
@Setter  // Lombok - generates public setter methods for all fields
@Getter  // Lombok - generates public getter methods for all fields
@ToString // Lombok - generates toString() method showing field values
@AllArgsConstructor  // Lombok - generates constructor accepting all fields as parameters
@NoArgsConstructor   // Lombok - generates no-argument constructor (essential for JSON parsing)
public class PlayerPerformanceDto implements Serializable {  // Serializable for object persistence/storage

    /**
     * Unique identifier for the player performance record
     * Mirrors the entity's ID field - may be null for new records
     */
    private Long id;  // Primary key - unique identifier (null for new records)

    /**
     * Player's full name as it appears in records and displays
     * Required field for player identification and display purposes
     */
    private String playerName;  // Player's full name (e.g., "Lionel Messi")

    /**
     * Player's current age in years
     * Validation typically ensures reasonable range (16-50 for professional players)
     */
    private int age;  // Player's age in years

    /**
     * Player's primary position on the football field
     * Categorical value: "Forward", "Midfielder", "Defender", or "Goalkeeper"
     */
    private String position;  // Player's position (Forward/Midfielder/Defender/Goalkeeper)

    /**
     * Total number of goals scored by the player
     * Key attacking performance metric used in AI predictions
     */
    private int goals;  // Number of goals scored (non-negative integer)

    /**
     * Total number of assists provided by the player
     * Measures playmaking ability and team contribution
     */
    private int assists;  // Number of assists provided (non-negative integer)

    /**
     * Total number of matches played by the player
     * Indicates player availability and match experience
     */
    private int matchesPlayed;  // Total matches played (non-negative integer)

    /**
     * Total minutes played across all matches
     * More accurate than matches played as it accounts for substitutions
     */
    private int minutesPlayed;  // Total minutes on field (non-negative integer)

    /**
     * Overall performance score on a scale of 0-100
     * Composite metric representing player's overall quality and contribution
     * Higher scores indicate better performance and suitability
     */
    private double performanceScore;  // Performance rating (0.0 to 100.0 scale)

    /**
     * AI Model Prediction Result
     * Binary classification outcome: 0 = Not Suitable, 1 = Suitable
     * Represents the neural network's recommendation for player selection
     */
    private Integer label;  // AI prediction: 0 (unsuitable) or 1 (suitable)
}
