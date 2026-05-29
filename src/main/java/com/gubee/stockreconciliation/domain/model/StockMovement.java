package com.gubee.stockreconciliation.domain.model;

import java.time.OffsetDateTime;

public record StockMovement(
        Long id,
        String accountId,
        String sku,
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
