package com.gubee.stockreconciliation.adapter.out.persistence.mapper;

import com.gubee.stockreconciliation.adapter.out.persistence.entity.PendingEventEntity;
import com.gubee.stockreconciliation.domain.model.PendingEvent;

public final class PendingEventEntityMapper {

    private PendingEventEntityMapper() {
    }

    public static PendingEventEntity toEntity(PendingEvent pendingEvent) {
        return new PendingEventEntity(
                pendingEvent.id(),
                pendingEvent.eventId(),
                pendingEvent.payload(),
                pendingEvent.reason(),
                pendingEvent.status(),
                pendingEvent.createdAt()
        );
    }

    public static PendingEvent toDomain(PendingEventEntity entity) {
        return new PendingEvent(
                entity.getId(),
                entity.getEventId(),
                entity.getPayload(),
                entity.getReason(),
                entity.getStatus(),
                entity.getCreatedAt()
        );
    }
}
