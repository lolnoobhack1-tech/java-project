package com.DL4J.player_performance_ai.service;

import com.DL4J.player_performance_ai.ai.PlayerAIModel;
import com.DL4J.player_performance_ai.dto.PlayerPerformanceDto;
import com.DL4J.player_performance_ai.model.PlayerPerformance;
import com.DL4J.player_performance_ai.repository.PlayerPerformanceRepository;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.*;
import org.springframework.stereotype.*;

import java.util.List;
import java.util.Map;
import java.util.HashMap;
import java.util.stream.Collectors;

@Service
@Slf4j
public class PlayerPerformanceService {

    private final PlayerPerformanceRepository repository;
    private final PlayerAIModel playerAIModel;
    private static final String MODEL_PATH = "src/main/resources/player_model.zip";
    private String lastTrained = "Never";

    @Autowired
    public PlayerPerformanceService(PlayerPerformanceRepository repository,PlayerAIModel playerAIModel) {
        this.repository = repository;
        this.playerAIModel = playerAIModel;
    }

    public List<PlayerPerformanceDto> getAll() {
        return repository.findAll().stream()
                .map(this::toDto)
                .toList();
    }

    public PlayerPerformanceDto add(PlayerPerformanceDto dto) {
        PlayerPerformance performance = repository.save(toEntity(dto));
        // playerAIModel.trainModel();  // Disable automatic training for now
        return toDto(performance);
    }

    /**
     * Update an existing player performance by ID.
     * @param id The ID of the player performance to update.
     * @param dto The updated player performance data.
     * @return The updated PlayerPerformanceDto or null if the ID was not found.
     */
    public PlayerPerformanceDto update(Long id, PlayerPerformanceDto dto) {
        Optional<PlayerPerformance> existingPerformance = repository.findById(id);
        if (existingPerformance.isPresent()) {
            PlayerPerformance performance = existingPerformance.get();
            performance.setPlayerName(dto.getPlayerName());
            performance.setAge(dto.getAge());
            performance.setPosition(dto.getPosition());
            performance.setGoals(dto.getGoals());
            performance.setAssists(dto.getAssists());
            performance.setMatchesPlayed(dto.getMatchesPlayed());
            performance.setMinutesPlayed(dto.getMinutesPlayed());
            performance.setPerformanceScore(dto.getPerformanceScore());
            PlayerPerformance updatedPerformance = repository.save(performance);
            // playerAIModel.trainModel();  // Disable automatic training for now
            return toDto(updatedPerformance);
        }
        return null;
    }

    /**
     * Delete a player performance by ID.
     * @param id The ID of the player performance to delete.
     * @return true if the performance was deleted, false otherwise.
     */
    public boolean delete(Long id) {
        if (repository.existsById(id)) {
            repository.deleteById(id);
            // playerAIModel.trainModel();  // Disable automatic training for now
            return true;
        }
        return false;
    }

    /**
     * Predicts if the player is suitable based on provided metrics.
     * @param features An array containing player metrics.
     * @return true if the player is suitable, false otherwise.
     */
    public boolean predictPlayerSuitability(float[] features) {
        return playerAIModel.predict(features);
    }

    private PlayerPerformance toEntity(PlayerPerformanceDto dto) {
        PlayerPerformance entity = new PlayerPerformance();
        entity.setPlayerName(dto.getPlayerName());
        entity.setAge(dto.getAge());
        entity.setPosition(dto.getPosition());
        entity.setGoals(dto.getGoals());
        entity.setAssists(dto.getAssists());
        entity.setMatchesPlayed(dto.getMatchesPlayed());
        entity.setMinutesPlayed(dto.getMinutesPlayed());
        entity.setPerformanceScore(dto.getPerformanceScore());
        entity.setLabel(dto.getLabel());
        return entity;
    }

    private PlayerPerformanceDto toDto(PlayerPerformance entity) {
        PlayerPerformanceDto dto = new PlayerPerformanceDto();
        dto.setId(entity.getId());
        dto.setPlayerName(entity.getPlayerName());
        dto.setAge(entity.getAge());
        dto.setPosition(entity.getPosition());
        dto.setGoals(entity.getGoals());
        dto.setAssists(entity.getAssists());
        dto.setMatchesPlayed(entity.getMatchesPlayed());
        dto.setMinutesPlayed(entity.getMinutesPlayed());
        dto.setPerformanceScore(entity.getPerformanceScore());
        dto.setLabel(entity.getLabel());
        return dto;
    }

    public void trainModel() {
        playerAIModel.trainModel();
        lastTrained = java.time.LocalDateTime.now().toString();
    }

    public String getLastTrained() {
        return lastTrained;
    }
}

