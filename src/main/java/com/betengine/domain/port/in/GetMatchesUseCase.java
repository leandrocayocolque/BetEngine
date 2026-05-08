package com.betengine.domain.port.in;

import com.betengine.domain.model.Match;
import java.util.List;

public interface GetMatchesUseCase {
    List<Match> getAllMatches();
}
