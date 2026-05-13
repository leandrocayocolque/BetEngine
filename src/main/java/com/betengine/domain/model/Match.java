package com.betengine.domain.model;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;
import java.util.UUID;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class Match {
    private UUID id;
    private Long externalId;
    private String homeTeam;
    private String awayTeam;
    private LocalDateTime startTime;
    private MatchStatus status;
    private Double homeWinOdds;
    private Double drawOdds;
    private Double awayWinOdds;
    private Double homeWinProbability;
    private Double drawProbability;
    private Double awayWinProbability;
    private Boolean valueDetected;
    private String recommendation;

    public void validate() {
        if (homeTeam != null && homeTeam.equalsIgnoreCase(awayTeam)) {
            throw new IllegalArgumentException("Home team and away team cannot be the same");
        }
    }

    public enum MatchStatus {
        SCHEDULED,
        IN_PROGRESS,
        FINISHED,
        CANCELLED
    }
}
