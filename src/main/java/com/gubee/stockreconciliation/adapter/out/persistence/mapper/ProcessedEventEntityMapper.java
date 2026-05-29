package com.gubee.stockreconciliation.adapter.out.persistence.mapper;

import com.gubee.stockreconciliation.adapter.out.persistence.entity.ProcessedEventEntity;
import com.gubee.stockreconciliation.domain.model.ProcessedEvent;

public final class ProcessedEventEntityMapper {

    private ProcessedEventEntityMapper() {
    }

    public static ProcessedEventEntity toEntity(ProcessedEvent processedEvent) {
        return new ProcessedEventEntity(processedEvent.eventId(), processedEvent.type(), processedEvent.processedAt());
    }
}
