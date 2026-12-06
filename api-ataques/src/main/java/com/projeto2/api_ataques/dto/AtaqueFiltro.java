package com.projeto2.api_ataques.dto;

import java.time.LocalDateTime;

public record AtaqueFiltro(
        String attackType,
        String protocol,
        String severityLevel,
        String actionTaken,
        String sourceIpAddress,
        String destinationIpAddress,
        Double minAnomalyScore,
        Double maxAnomalyScore,
        LocalDateTime timestampFrom,
        LocalDateTime timestampTo) {
}