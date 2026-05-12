package com.betengine.infrastructure.adapters.in.web;

import com.betengine.domain.port.in.SyncMatchesUseCase;
import lombok.RequiredArgsConstructor;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.time.LocalDate;

@RestController
@RequestMapping("/api/v1/sync")
@RequiredArgsConstructor
public class SyncController {

    private final SyncMatchesUseCase syncMatchesUseCase;

    @PostMapping
    public ResponseEntity<SyncMatchesUseCase.SyncResult> sync(@RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate date) {
        SyncMatchesUseCase.SyncResult result = syncMatchesUseCase.syncMatchesByDate(date);
        return ResponseEntity.ok(result);
    }
}
