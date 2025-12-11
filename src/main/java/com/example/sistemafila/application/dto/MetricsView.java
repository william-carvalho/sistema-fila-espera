package com.example.sistemafila.application.dto;

import java.util.Map;

public record MetricsView(String averageWaitTime, long totalAttended, Map<String, Long> categories) {
}
