package com.gubee.stockreconciliation.domain.model;

import java.time.OffsetDateTime;

public record ProcessedEvent(
        String eventId,
        EventType type,
        OffsetDateTime processedAt
) {
}
