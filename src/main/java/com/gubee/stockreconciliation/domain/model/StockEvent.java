package com.gubee.stockreconciliation.domain.model;

import java.time.OffsetDateTime;
import java.util.Objects;

public record StockEvent(
        String eventId,
        EventType type,
        String accountId,
        String sku,
        Integer available,
        Integer quantity,
        Integer quantitySent,
        String externalOrderId,
        String marketplace,
        OffsetDateTime occurredAt,
        String rawPayload
) {

    public StockEvent {
        Objects.requireNonNull(eventId, "eventId is required");
        Objects.requireNonNull(type, "type is required");
        Objects.requireNonNull(accountId, "accountId is required");
        Objects.requireNonNull(sku, "sku is required");
        Objects.requireNonNull(occurredAt, "occurredAt is required");
        Objects.requireNonNull(rawPayload, "rawPayload is required");
    }

    public boolean hasExternalOrder() {
        return externalOrderId != null && !externalOrderId.isBlank();
    }

    public int effectiveQuantity() {
        return switch (type) {
            case STOCK_ADJUSTED -> available == null ? 0 : available;
            case STOCK_SYNC_SENT -> quantitySent == null ? 0 : quantitySent;
            default -> quantity == null ? 0 : quantity;
        };
    }
}
