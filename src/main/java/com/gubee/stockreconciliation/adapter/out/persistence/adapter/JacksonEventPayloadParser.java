package com.gubee.stockreconciliation.adapter.out.persistence.adapter;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.gubee.stockreconciliation.domain.model.EventType;
import com.gubee.stockreconciliation.domain.model.StockEvent;
import com.gubee.stockreconciliation.domain.port.out.EventPayloadParser;
import java.io.UncheckedIOException;
import java.time.OffsetDateTime;
import org.springframework.stereotype.Component;

@Component
public class JacksonEventPayloadParser implements EventPayloadParser {

    private final ObjectMapper objectMapper;

    public JacksonEventPayloadParser(ObjectMapper objectMapper) {
        this.objectMapper = objectMapper;
    }

    @Override
    public StockEvent parse(String payload) {
        try {
            JsonNode node = objectMapper.readTree(payload);
            return new StockEvent(
                    node.path("eventId").asText(),
                    EventType.valueOf(node.path("type").asText()),
                    node.path("accountId").asText(),
                    node.path("sku").asText(),
                    node.path("available").isMissingNode() || node.path("available").isNull() ? null : node.path("available").asInt(),
                    node.path("quantity").isMissingNode() || node.path("quantity").isNull() ? null : node.path("quantity").asInt(),
                    node.path("quantitySent").isMissingNode() || node.path("quantitySent").isNull() ? null : node.path("quantitySent").asInt(),
                    textOrNull(node, "externalOrderId"),
                    textOrNull(node, "marketplace"),
                    OffsetDateTime.parse(node.path("occurredAt").asText()),
                    payload
            );
        } catch (java.io.IOException exception) {
            throw new UncheckedIOException("Unable to parse stored event payload", exception);
        }
    }

    private String textOrNull(JsonNode node, String fieldName) {
        JsonNode field = node.path(fieldName);
        if (field.isMissingNode() || field.isNull()) {
            return null;
        }

        String value = field.asText();
        return value == null || value.isBlank() ? null : value;
    }
}
