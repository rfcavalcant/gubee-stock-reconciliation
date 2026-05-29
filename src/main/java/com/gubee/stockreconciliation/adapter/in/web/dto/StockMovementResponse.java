package com.gubee.stockreconciliation.adapter.in.web.dto;

import com.gubee.stockreconciliation.domain.model.EventType;
import java.time.OffsetDateTime;

public record StockMovementResponse(
        Long id,
        String eventId,
        EventType type,
        int quantityChange,
        int balanceAfter,
        String externalOrderId,
        String marketplace,
        OffsetDateTime occurredAt,
        OffsetDateTime createdAt
) {
}
