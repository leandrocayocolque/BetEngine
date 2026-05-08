package com.betengine.domain.port.in;

import com.betengine.domain.model.Match;

public interface CreateMatchUseCase {
    Match createMatch(Match match);
}
