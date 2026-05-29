package com.gubee.stockreconciliation.domain.model;

import java.time.OffsetDateTime;

public record PendingEvent(
        Long id,
        String eventId,
        String payload,
        String reason,
        PendingEventStatus status,
        OffsetDateTime createdAt
) {

    public PendingEvent markResolved() {
        return new PendingEvent(id, eventId, payload, reason, PendingEventStatus.RESOLVED, createdAt);
    }
}
