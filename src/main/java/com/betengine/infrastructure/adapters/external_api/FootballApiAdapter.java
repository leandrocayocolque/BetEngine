package com.betengine.infrastructure.adapters.external_api;

import com.betengine.domain.model.Match;
import com.betengine.domain.port.out.MatchProviderPort;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;

@Component
@RequiredArgsConstructor
public class FootballApiAdapter implements MatchProviderPort {

    private final FootballFeignClient feignClient;

    @Value("${external-api.key}")
    private String apiKey;

    @Override
    public List<Match> getMatchesByDate(LocalDate date) {
        String formattedDate = date.format(DateTimeFormatter.ISO_LOCAL_DATE);
        System.out.println("Calling API-Football for date: " + formattedDate);
        Map<String, Object> response = feignClient.getFixtures(apiKey, formattedDate);
        System.out.println("API Response: " + response);
        
        List<Map<String, Object>> fixtures = (List<Map<String, Object>>) response.get("response");
        List<Match> matches = new ArrayList<>();

        if (fixtures != null) {
            for (Map<String, Object> fixtureData : fixtures) {
                Map<String, Object> fixture = (Map<String, Object>) fixtureData.get("fixture");
                Map<String, Object> teams = (Map<String, Object>) fixtureData.get("teams");
                Map<String, Object> homeTeam = (Map<String, Object>) teams.get("home");
                Map<String, Object> awayTeam = (Map<String, Object>) teams.get("away");

                Match match = Match.builder()
                        .externalId(((Number) fixture.get("id")).longValue())
                        .homeTeam((String) homeTeam.get("name"))
                        .awayTeam((String) awayTeam.get("name"))
                        .startTime(LocalDateTime.parse((String) fixture.get("date"), DateTimeFormatter.ISO_OFFSET_DATE_TIME))
                        .status(mapStatus((String) ((Map<String, Object>) fixture.get("status")).get("short")))
                        .build();
                
                // Nota: Las cuotas y probabilidades suelen requerir llamadas adicionales en API-Football
                // Por ahora mapeamos lo esencial y dejamos espacio para expansión.
                matches.add(match);
            }
        }

        return matches;
    }

    @Override
    public OddsData getOddsForMatch(Long externalMatchId) {
        try {
            Map<String, Object> response = feignClient.getOdds(apiKey, externalMatchId);
            List<Map<String, Object>> oddsResponse = (List<Map<String, Object>>) response.get("response");
            
            if (oddsResponse != null && !oddsResponse.isEmpty()) {
                Map<String, Object> firstResponse = oddsResponse.get(0);
                List<Map<String, Object>> bookmakers = (List<Map<String, Object>>) firstResponse.get("bookmakers");
                
                if (bookmakers != null) {
                    for (Map<String, Object> bookmaker : bookmakers) {
                        List<Map<String, Object>> bets = (List<Map<String, Object>>) bookmaker.get("bets");
                        if (bets != null) {
                            for (Map<String, Object> bet : bets) {
                                if ("Match Winner".equals(bet.get("name"))) {
                                    List<Map<String, Object>> values = (List<Map<String, Object>>) bet.get("values");
                                    if (values != null) {
                                        Double home = null, draw = null, away = null;
                                        for (Map<String, Object> value : values) {
                                            String val = value.get("value").toString();
                                            Double odd = Double.parseDouble(value.get("odd").toString());
                                            if ("Home".equals(val)) home = odd;
                                            else if ("Draw".equals(val)) draw = odd;
                                            else if ("Away".equals(val)) away = odd;
                                        }
                                        return new OddsData(home, draw, away);
                                    }
                                }
                            }
                        }
                    }
                }
            }
        } catch (Exception e) {
            System.err.println("Error fetching odds for fixture " + externalMatchId + ": " + e.getMessage());
        }
        return null;
    }

    @Override
    public PredictionsData getPredictionsForMatch(Long externalMatchId) {
        try {
            Map<String, Object> response = feignClient.getPredictions(apiKey, externalMatchId);
            List<Map<String, Object>> predictionsResponse = (List<Map<String, Object>>) response.get("response");
            
            if (predictionsResponse != null && !predictionsResponse.isEmpty()) {
                Map<String, Object> firstResponse = predictionsResponse.get(0);
                Map<String, Object> predictions = (Map<String, Object>) firstResponse.get("predictions");
                Map<String, Object> percent = (Map<String, Object>) predictions.get("percent");
                
                if (percent != null) {
                    Double home = parsePercent(percent.get("home"));
                    Double draw = parsePercent(percent.get("draw"));
                    Double away = parsePercent(percent.get("away"));
                    return new PredictionsData(home, draw, away);
                }
            }
        } catch (Exception e) {
            System.err.println("Error fetching predictions for fixture " + externalMatchId + ": " + e.getMessage());
        }
        return null;
    }

    private Double parsePercent(Object val) {
        if (val == null) return null;
        String s = val.toString().replace("%", "");
        return Double.parseDouble(s) / 100.0;
    }

    private Match.MatchStatus mapStatus(String apiStatus) {
        return switch (apiStatus) {
            case "NS" -> Match.MatchStatus.SCHEDULED;
            case "1H", "2H", "HT", "ET", "P" -> Match.MatchStatus.IN_PROGRESS;
            case "FT", "AET", "PEN" -> Match.MatchStatus.FINISHED;
            case "CANCL", "ABD" -> Match.MatchStatus.CANCELLED;
            default -> Match.MatchStatus.SCHEDULED;
        };
    }
}
