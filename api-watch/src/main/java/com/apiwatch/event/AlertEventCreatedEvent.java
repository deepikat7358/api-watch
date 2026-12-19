
package com.apiwatch.event;

import java.time.LocalDateTime;

public record AlertEventCreatedEvent(
        Long alertEventId,
        String recipientEmail,
        String apiName,
        String apiUrl,
        String eventType,
        LocalDateTime startedAt,
        Long downtimeSeconds
) {
}

