package com.gubee.stockreconciliation.adapter.in.web.dto;

import com.gubee.stockreconciliation.domain.model.PendingEventStatus;
import java.time.OffsetDateTime;

public record InconsistencyResponse(
        Long id,
        String eventId,
        String reason,
        PendingEventStatus status,
        String payload,
        OffsetDateTime createdAt
) {
}
