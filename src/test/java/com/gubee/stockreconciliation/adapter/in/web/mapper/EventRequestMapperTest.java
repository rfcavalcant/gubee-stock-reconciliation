package com.gubee.stockreconciliation.adapter.in.web.mapper;

import static org.assertj.core.api.Assertions.assertThat;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.gubee.stockreconciliation.adapter.in.web.dto.EventRequest;
import com.gubee.stockreconciliation.domain.model.EventType;
import com.gubee.stockreconciliation.domain.model.StockEvent;
import java.time.OffsetDateTime;
import org.junit.jupiter.api.Test;

class EventRequestMapperTest {

    private final ObjectMapper objectMapper = new ObjectMapper().findAndRegisterModules();
    private final EventRequestMapper mapper = new EventRequestMapper(objectMapper);

    @Test
    void shouldSerializeOnlyEventFieldsInRawPayload() throws Exception {
        EventRequest request = new EventRequest(
                "evt-1",
                EventType.ORDER_CANCELLED,
                "acc-1",
                "sku-1",
                null,
                2,
                null,
                "   ",
                "   ",
                OffsetDateTime.parse("2026-05-29T10:15:30Z")
        );

        StockEvent event = mapper.toDomain(request);
        JsonNode payload = objectMapper.readTree(event.rawPayload());

        assertThat(payload.has("validForType")).isFalse();
        assertThat(payload.path("externalOrderId").isNull()).isTrue();
        assertThat(payload.path("marketplace").isNull()).isTrue();
    }
}
