package com.betengine.application.service;

import com.betengine.domain.model.Match;
import com.betengine.domain.port.in.CreateMatchUseCase;
import com.betengine.domain.port.in.GetMatchesUseCase;
import com.betengine.domain.port.out.MatchRepository;
import com.betengine.domain.service.ValueAnalyzer;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class MatchService implements CreateMatchUseCase, GetMatchesUseCase {

    private final MatchRepository matchRepository;
    private final ValueAnalyzer valueAnalyzer;

    @Override
    @Transactional
    public Match createMatch(Match match) {
        match.validate();
        if (match.getId() == null) {
            match.setId(UUID.randomUUID());
        }
        analyzeValue(match);
        return matchRepository.save(match);
    }

    @Override
    public List<Match> getAllMatches() {
        List<Match> matches = matchRepository.findAll();
        matches.forEach(this::analyzeValue);
        return matches;
    }

    private void analyzeValue(Match match) {
        Double ev = valueAnalyzer.calculateExpectedValue(match.getHomeWinProbability(), match.getHomeWinOdds());
        if (ev > 0.05) {
            match.setValueDetected(true);
            match.setRecommendation("Value Found: Expected Value is " + String.format("%.2f", ev));
        } else {
            match.setValueDetected(false);
            match.setRecommendation("No Value: EV " + String.format("%.2f", ev));
        }
    }
}
