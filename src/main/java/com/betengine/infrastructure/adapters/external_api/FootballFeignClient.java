package com.betengine.infrastructure.adapters.external_api;

import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestParam;

import java.util.List;
import java.util.Map;

@FeignClient(name = "football-api", url = "${external-api.url}")
public interface FootballFeignClient {

    @GetMapping("/fixtures")
    Map<String, Object> getFixtures(
            @RequestHeader("x-apisports-key") String apiKey,
            @RequestParam("date") String date
    );

    @GetMapping("/predictions")
    Map<String, Object> getPredictions(
            @RequestHeader("x-apisports-key") String apiKey,
            @RequestParam("fixture") Long fixtureId
    );

    @GetMapping("/odds")
    Map<String, Object> getOdds(
            @RequestHeader("x-apisports-key") String apiKey,
            @RequestParam("fixture") Long fixtureId
    );
}
