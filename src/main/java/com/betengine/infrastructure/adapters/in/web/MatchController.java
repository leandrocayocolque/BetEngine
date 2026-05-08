package com.betengine.infrastructure.adapters.in.web;

import com.betengine.application.dto.MatchRequest;
import com.betengine.application.dto.MatchResponse;
import com.betengine.domain.model.Match;
import com.betengine.domain.port.in.CreateMatchUseCase;
import com.betengine.domain.port.in.GetMatchesUseCase;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/v1/matches")
@RequiredArgsConstructor
public class MatchController {

    private final CreateMatchUseCase createMatchUseCase;
    private final GetMatchesUseCase getMatchesUseCase;

    @PostMapping
    public ResponseEntity<MatchResponse> createMatch(@Valid @RequestBody MatchRequest request) {
        Match match = Match.builder()
                .homeTeam(request.getHomeTeam())
                .awayTeam(request.getAwayTeam())
                .startTime(request.getStartTime())
                .status(request.getStatus())
                .homeWinOdds(request.getHomeWinOdds())
                .drawOdds(request.getDrawOdds())
                .awayWinOdds(request.getAwayWinOdds())
                .homeWinProbability(request.getHomeWinProbability())
                .build();

        Match savedMatch = createMatchUseCase.createMatch(match);
        return new ResponseEntity<>(mapToResponse(savedMatch), HttpStatus.CREATED);
    }

    @GetMapping
    public ResponseEntity<List<MatchResponse>> getAllMatches() {
        List<MatchResponse> matches = getMatchesUseCase.getAllMatches().stream()
                .map(this::mapToResponse)
                .toList();
        return ResponseEntity.ok(matches);
    }

    private MatchResponse mapToResponse(Match match) {
        return MatchResponse.builder()
                .id(match.getId())
                .homeTeam(match.getHomeTeam())
                .awayTeam(match.getAwayTeam())
                .startTime(match.getStartTime())
                .status(match.getStatus())
                .homeWinOdds(match.getHomeWinOdds())
                .drawOdds(match.getDrawOdds())
                .awayWinOdds(match.getAwayWinOdds())
                .homeWinProbability(match.getHomeWinProbability())
                .valueDetected(match.getValueDetected())
                .recommendation(match.getRecommendation())
                .build();
    }
}
