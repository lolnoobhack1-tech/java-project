/**
 * Main Spring Boot Application Class for Football AI Performance Prediction System
 * This is the entry point of the entire application that bootstraps the Spring framework
 * and initializes all components including the AI model, database, and web server.
 */
package com.DL4J.player_performance_ai;

// Spring Boot core imports for application bootstrap and auto-configuration
import org.springframework.boot.SpringApplication;           // Main class for running Spring Boot applications
import org.springframework.boot.autoconfigure.SpringBootApplication;  // Enables auto-configuration and component scanning
import org.springframework.boot.autoconfigure.domain.EntityScan;       // Enables scanning for JPA entities
import org.springframework.data.jpa.repository.config.EnableJpaRepositories; // Enables JPA repository scanning

/**
 * Main application class annotated with Spring Boot configurations.
 * This class serves as the entry point and configuration hub for the entire application.
 */
@SpringBootApplication  // Enables Spring Boot auto-configuration, component scanning, and configuration
@EntityScan("com.DL4J.player_performance_ai.model")  // Tells Spring to scan for JPA @Entity classes in the model package
@EnableJpaRepositories("com.DL4J.player_performance_ai.repository") // Enables Spring Data JPA repositories in repository package
public class AiModelApplication {

	/**
	 * Main method - Application Entry Point
	 * This method is called when the application starts and bootstraps the entire Spring application context.
	 *
	 * @param args Command line arguments passed to the application (can be used for configuration)
	 */
	public static void main(String[] args) {
		// Launches the Spring Boot application with auto-configuration
		// This creates the application context, starts embedded server, and initializes all beans
		SpringApplication.run(AiModelApplication.class, args);
	}

}
