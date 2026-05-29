package com.gubee.stockreconciliation.adapter.in.web.dto;

import com.gubee.stockreconciliation.domain.model.ProcessingStatus;

public record EventResponse(
        ProcessingStatus status,
        String message
) {
}
