package com.aegis.aegis.dto;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.Instant;
import java.util.Map;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class TraceStep {
    private String name;         // e.g., "getProfile", "riskSignals"
    private String status;       // "ok" | "error" | "fallback"
    private long durationMs;
    private Instant startedAt;
    private Instant finishedAt;
    private Map<String, Object> output; // redacted output
}

