package com.betengine.domain.port.in;

import java.time.LocalDate;

public interface SyncMatchesUseCase {
    SyncResult syncMatchesByDate(LocalDate date);

    record SyncResult(int synced, int skipped, String message) {}
}
