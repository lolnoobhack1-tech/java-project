package com.DL4J.player_performance_ai.model;

import jakarta.persistence.*;
import lombok.*;

@Entity
@Getter
@Setter
@ToString
@AllArgsConstructor
@NoArgsConstructor
public class PlayerPerformance {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String playerName;
    private int age;
    private String position;
    private int goals;
    private int assists;
    private int matchesPlayed;
    private int minutesPlayed;
    private double performanceScore;
    private Integer label;
}
