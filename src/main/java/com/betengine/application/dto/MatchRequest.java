package com.betengine.application.dto;

import com.betengine.domain.model.Match.MatchStatus;
import jakarta.validation.constraints.*;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class MatchRequest {
    @NotBlank(message = "Home team is required")
    private String homeTeam;

    @NotBlank(message = "Away team is required")
    private String awayTeam;

    @NotNull(message = "Start time is required")
    private LocalDateTime startTime;

    @NotNull(message = "Status is required")
    private MatchStatus status;

    @NotNull(message = "Home win odds are required")
    @Min(value = 1, message = "Odds must be at least 1.0")
    private Double homeWinOdds;

    @NotNull(message = "Draw odds are required")
    @Min(value = 1, message = "Odds must be at least 1.0")
    private Double drawOdds;

    @NotNull(message = "Away win odds are required")
    @Min(value = 1, message = "Odds must be at least 1.0")
    private Double awayWinOdds;

    @NotNull(message = "Home win probability is required")
    @DecimalMin(value = "0.0", message = "Probability must be at least 0.0")
    @DecimalMax(value = "1.0", message = "Probability must be at most 1.0")
    private Double homeWinProbability;
}
