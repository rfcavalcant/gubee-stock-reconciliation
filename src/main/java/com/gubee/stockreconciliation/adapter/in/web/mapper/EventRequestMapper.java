package com.gubee.stockreconciliation.adapter.in.web.mapper;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.gubee.stockreconciliation.adapter.in.web.dto.EventRequest;
import com.gubee.stockreconciliation.domain.model.StockEvent;
import java.util.LinkedHashMap;
import java.util.Map;
import org.springframework.stereotype.Component;

@Component
public class EventRequestMapper {

    private final ObjectMapper objectMapper;

    public EventRequestMapper(ObjectMapper objectMapper) {
        this.objectMapper = objectMapper;
    }

    public StockEvent toDomain(EventRequest request) {
        try {
            String externalOrderId = nullIfBlank(request.externalOrderId());
            String marketplace = nullIfBlank(request.marketplace());
            return new StockEvent(
                    request.eventId(),
                    request.type(),
                    request.accountId(),
                    request.sku(),
                    request.available(),
                    request.quantity(),
                    request.quantitySent(),
                    externalOrderId,
                    marketplace,
                    request.occurredAt(),
                    objectMapper.writeValueAsString(rawPayload(request, externalOrderId, marketplace))
            );
        } catch (JsonProcessingException exception) {
            throw new IllegalArgumentException("Unable to serialize event payload", exception);
        }
    }

    private Map<String, Object> rawPayload(EventRequest request, String externalOrderId, String marketplace) {
        Map<String, Object> payload = new LinkedHashMap<>();
        payload.put("eventId", request.eventId());
        payload.put("type", request.type());
        payload.put("accountId", request.accountId());
        payload.put("sku", request.sku());
        payload.put("available", request.available());
        payload.put("quantity", request.quantity());
        payload.put("quantitySent", request.quantitySent());
        payload.put("externalOrderId", externalOrderId);
        payload.put("marketplace", marketplace);
        payload.put("occurredAt", request.occurredAt());
        return payload;
    }

    private String nullIfBlank(String value) {
        return value == null || value.isBlank() ? null : value;
    }
}
