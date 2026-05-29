package com.gubee.stockreconciliation.adapter.in.web.dto;

import java.time.OffsetDateTime;

public record StockResponse(
        String accountId,
        String sku,
        int available,
        OffsetDateTime updatedAt
) {
}
