package com.betengine.application.service;

import com.betengine.domain.model.Match;
import com.betengine.domain.port.in.CreateMatchUseCase;
import com.betengine.domain.port.in.GetMatchesUseCase;
import com.betengine.domain.port.in.SyncMatchesUseCase;
import com.betengine.domain.port.out.MatchProviderPort;
import com.betengine.domain.port.out.MatchRepository;
import com.betengine.domain.service.ValueAnalyzer;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.List;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class MatchService implements CreateMatchUseCase, GetMatchesUseCase, SyncMatchesUseCase {

    private final MatchRepository matchRepository;
    private final MatchProviderPort matchProviderPort;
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
    @Transactional
    public SyncMatchesUseCase.SyncResult syncMatchesByDate(LocalDate date) {
        List<Match> externalMatches = matchProviderPort.getMatchesByDate(date);
        int synced = 0;
        int skipped = 0;

        for (Match externalMatch : externalMatches) {
            if (matchRepository.findByExternalId(externalMatch.getExternalId()).isPresent()) {
                skipped++;
                continue;
            }
            
            // Enriquecer con cuotas 1X2
            MatchProviderPort.OddsData odds = matchProviderPort.getOddsForMatch(externalMatch.getExternalId());
            if (odds != null) {
                externalMatch.setHomeWinOdds(odds.home());
                externalMatch.setDrawOdds(odds.draw());
                externalMatch.setAwayWinOdds(odds.away());
            }

            // Enriquecer con probabilidades 1X2
            MatchProviderPort.PredictionsData predictions = matchProviderPort.getPredictionsForMatch(externalMatch.getExternalId());
            if (predictions != null) {
                externalMatch.setHomeWinProbability(predictions.home());
                externalMatch.setDrawProbability(predictions.draw());
                externalMatch.setAwayWinProbability(predictions.away());
            }
            
            createMatch(externalMatch);
            synced++;
        }

        return new SyncMatchesUseCase.SyncResult(synced, skipped, 
            String.format("Synchronization completed. Synced: %d, Skipped: %d", synced, skipped));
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
