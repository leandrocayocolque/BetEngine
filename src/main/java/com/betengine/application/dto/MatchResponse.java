package com.betengine.application.dto;

import com.betengine.domain.model.Match.MatchStatus;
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
public class MatchResponse {
    private UUID id;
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
}
