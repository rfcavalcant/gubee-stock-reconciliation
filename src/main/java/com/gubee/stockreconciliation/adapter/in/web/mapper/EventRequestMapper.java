package com.gubee.stockreconciliation.adapter.in.web.mapper;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.gubee.stockreconciliation.adapter.in.web.dto.EventRequest;
import com.gubee.stockreconciliation.domain.model.StockEvent;
import org.springframework.stereotype.Component;

@Component
public class EventRequestMapper {

    private final ObjectMapper objectMapper;

    public EventRequestMapper(ObjectMapper objectMapper) {
        this.objectMapper = objectMapper;
    }

    public StockEvent toDomain(EventRequest request) {
        try {
            return new StockEvent(
                    request.eventId(),
                    request.type(),
                    request.accountId(),
                    request.sku(),
                    request.available(),
                    request.quantity(),
                    request.quantitySent(),
                    request.externalOrderId(),
                    request.marketplace(),
                    request.occurredAt(),
                    objectMapper.writeValueAsString(request)
            );
        } catch (JsonProcessingException exception) {
            throw new IllegalArgumentException("Unable to serialize event payload", exception);
        }
    }
}
