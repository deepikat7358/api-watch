package com.apiwatch.dto;

public record DashboardSummary(
        long totalApis,
        long upCount,
        long downCount,
        long slowCount,
        double uptimePercentage
) {
}
