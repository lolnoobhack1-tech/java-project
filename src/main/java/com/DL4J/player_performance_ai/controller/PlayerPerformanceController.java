package com.DL4J.player_performance_ai.controller;

import com.DL4J.player_performance_ai.dto.PlayerPerformanceDto;
import com.DL4J.player_performance_ai.service.PlayerPerformanceService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

// ModelStatus record for API responses
record ModelStatus(String lastTrained, int totalPlayers, boolean isTraining) {}

@Slf4j
@RequiredArgsConstructor
@CrossOrigin(origins = "http://localhost:3000")
@RestController
@RequestMapping("/api/performances")
public class PlayerPerformanceController {

    private final PlayerPerformanceService service;

    @GetMapping
    public List<PlayerPerformanceDto> getAll() {
        return service.getAll();
    }

    @PostMapping
    public PlayerPerformanceDto add(@RequestBody PlayerPerformanceDto dto) {
        return service.add(dto);
    }

    // Update an existing player performance by ID
    @PutMapping("/{id}")
    public ResponseEntity<PlayerPerformanceDto> update(
            @PathVariable Long id, @RequestBody PlayerPerformanceDto dto) {
        PlayerPerformanceDto updatedDto = service.update(id, dto);
        return updatedDto != null ?
                ResponseEntity.ok(updatedDto) :
                ResponseEntity.status(HttpStatus.NOT_FOUND).build();
    }

    // Delete a player performance by ID
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(@PathVariable Long id) {
        boolean isDeleted = service.delete(id);
        return isDeleted ?
                ResponseEntity.noContent().build() :
                ResponseEntity.status(HttpStatus.NOT_FOUND).build();
    }


    /**
     * Endpoint to predict if a player is suitable based on provided metrics.
     * Example JSON input:
     * {
     *   "playerName": "Test Player",
     *   "age": 25,
     *   "position": "Forward",
     *   "goals": 20,
     *   "assists": 10,
     *   "matchesPlayed": 25,
     *   "minutesPlayed": 2250,
     *   "performanceScore": 85.0
     * }
     */
    @PostMapping("/predict")
    public boolean predictPlayer(@RequestBody Map<String, Object> playerMetrics) {
        float[] features = new float[]{
                ((Number) playerMetrics.get("age")).floatValue(),
                ((Number) playerMetrics.get("goals")).floatValue(),
                ((Number) playerMetrics.get("assists")).floatValue(),
                ((Number) playerMetrics.get("matchesPlayed")).floatValue(),
                ((Number) playerMetrics.get("minutesPlayed")).floatValue(),
                ((Number) playerMetrics.get("performanceScore")).floatValue()
        };
        return service.predictPlayerSuitability(features);
    }

    /**
     * Endpoint to trigger model training with the latest data.
     * This will retrain the AI model using all player data in the database.
     */
    @PostMapping("/train")
    public ResponseEntity<String> trainModel() {
        try {
            service.trainModel();
            return ResponseEntity.ok("Model trained successfully");
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body("Error training model: " + e.getMessage());
        }
    }

    @GetMapping("/model/status")
    public ModelStatus getModelStatus() {
        return new ModelStatus(service.getLastTrained(), service.getAll().size(), false);
    }

    // Helper method or assume service has it
    private List<PlayerPerformanceDto> getAllPlayers() {
        return service.getAll();
    }
}
