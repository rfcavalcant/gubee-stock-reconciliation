package com.gubee.stockreconciliation.domain.model;

import java.time.OffsetDateTime;

public record StockBalance(
        String accountId,
        String sku,
        int available,
        Long version,
        OffsetDateTime updatedAt
) {

    public static StockBalance empty(String accountId, String sku) {
        return new StockBalance(accountId, sku, 0, null, null);
    }

    public StockBalance withAvailable(int newAvailable, OffsetDateTime now) {
        return new StockBalance(accountId, sku, newAvailable, version, now);
    }
}
