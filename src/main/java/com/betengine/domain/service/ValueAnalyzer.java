package com.betengine.domain.service;

import org.springframework.stereotype.Service;

@Service
public class ValueAnalyzer {

    public Double calculateExpectedValue(Double probability, Double odds) {
        if (probability == null || odds == null) {
            return 0.0;
        }
        return (probability * odds) - 1;
    }
}
