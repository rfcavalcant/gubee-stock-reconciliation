package com.gubee.stockreconciliation.adapter.in.web.dto;

import com.fasterxml.jackson.annotation.JsonIgnore;
import com.gubee.stockreconciliation.domain.model.EventType;
import jakarta.validation.constraints.AssertTrue;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import java.time.OffsetDateTime;

public record EventRequest(
        @NotBlank String eventId,
        @NotNull EventType type,
        @NotBlank String accountId,
        @NotBlank String sku,
        @Min(0) Integer available,
        @Min(1) Integer quantity,
        @Min(0) Integer quantitySent,
        String externalOrderId,
        String marketplace,
        @NotNull OffsetDateTime occurredAt
) {

    @JsonIgnore
    @AssertTrue(message = "Payload fields do not match the informed event type")
    public boolean isValidForType() {
        return switch (type) {
            case STOCK_ADJUSTED -> available != null;
            case ORDER_CREATED, ORDER_CANCELLED, MARKETPLACE_STOCK_RESTORED ->
                    quantity != null && externalOrderId != null && !externalOrderId.isBlank();
            case STOCK_SYNC_SENT -> quantitySent != null;
        };
    }
}
