package com.betengine.infrastructure.mappers;

import com.betengine.domain.model.Match;
import com.betengine.infrastructure.adapters.out.MatchJpaEntity;
import org.springframework.stereotype.Component;

@Component
public class MatchMapper {

    public MatchJpaEntity toJpaEntity(Match match) {
        if (match == null) return null;
        return MatchJpaEntity.builder()
                .id(match.getId())
                .externalId(match.getExternalId())
                .homeTeam(match.getHomeTeam())
                .awayTeam(match.getAwayTeam())
                .startTime(match.getStartTime())
                .status(match.getStatus())
                .homeWinOdds(match.getHomeWinOdds())
                .drawOdds(match.getDrawOdds())
                .awayWinOdds(match.getAwayWinOdds())
                .homeWinProbability(match.getHomeWinProbability())
                .drawProbability(match.getDrawProbability())
                .awayWinProbability(match.getAwayWinProbability())
                .build();
    }

    public Match toDomainModel(MatchJpaEntity entity) {
        if (entity == null) return null;
        return Match.builder()
                .id(entity.getId())
                .externalId(entity.getExternalId())
                .homeTeam(entity.getHomeTeam())
                .awayTeam(entity.getAwayTeam())
                .startTime(entity.getStartTime())
                .status(entity.getStatus())
                .homeWinOdds(entity.getHomeWinOdds())
                .drawOdds(entity.getDrawOdds())
                .awayWinOdds(entity.getAwayWinOdds())
                .homeWinProbability(entity.getHomeWinProbability())
                .drawProbability(entity.getDrawProbability())
                .awayWinProbability(entity.getAwayWinProbability())
                .build();
    }
}
