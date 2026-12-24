package com.jatin.codereview.analyzer;

import org.springframework.stereotype.Component;

@Component
public class ReportParser {

    public String normalizeSeverity(String rawSeverity) {
        if (rawSeverity == null) return "LOW";
        return switch (rawSeverity.trim().toUpperCase()) {
            case "ERROR", "HIGH", "CRITICAL" -> "HIGH";
            case "WARNING", "MEDIUM", "WARN" -> "MEDIUM";
            default -> "LOW";
        };
    }
}
