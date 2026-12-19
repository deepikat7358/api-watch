package com.apiwatch.dto;

import java.time.LocalDateTime;

public record AlertResponse(
        Long id,
        String eventType,
        String apiName,
        String apiUrl,
        LocalDateTime startedAt,
        LocalDateTime resolvedAt,
        Long downtimeSeconds,
        String deliveryStatus
) {
}
