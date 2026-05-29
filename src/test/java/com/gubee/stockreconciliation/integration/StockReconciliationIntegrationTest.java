package com.gubee.stockreconciliation.integration;

import static org.assertj.core.api.Assertions.assertThat;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.gubee.stockreconciliation.domain.model.EventType;
import com.gubee.stockreconciliation.domain.model.PendingEventStatus;
import com.gubee.stockreconciliation.domain.model.ProcessEventResult;
import com.gubee.stockreconciliation.domain.model.ProcessingStatus;
import com.gubee.stockreconciliation.domain.model.StockBalance;
import com.gubee.stockreconciliation.domain.model.StockEvent;
import com.gubee.stockreconciliation.domain.model.StockMovement;
import com.gubee.stockreconciliation.domain.port.in.ProcessEventUseCase;
import com.gubee.stockreconciliation.domain.port.in.QueryInconsistenciesUseCase;
import com.gubee.stockreconciliation.domain.port.in.QueryStockHistoryUseCase;
import com.gubee.stockreconciliation.domain.port.in.QueryStockUseCase;
import java.time.OffsetDateTime;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.concurrent.Callable;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.jdbc.core.JdbcTemplate;

class StockReconciliationIntegrationTest extends AbstractPostgresIntegrationTest {

    private static final OffsetDateTime OCCURRED_AT = OffsetDateTime.parse("2026-05-29T10:15:30Z");

    @Autowired
    private ProcessEventUseCase processEventUseCase;
    @Autowired
    private QueryStockUseCase queryStockUseCase;
    @Autowired
    private QueryStockHistoryUseCase queryStockHistoryUseCase;
    @Autowired
    private QueryInconsistenciesUseCase queryInconsistenciesUseCase;
    @Autowired
    private JdbcTemplate jdbcTemplate;
    @Autowired
    private ObjectMapper objectMapper;

    @BeforeEach
    void cleanDatabase() {
        jdbcTemplate.execute("TRUNCATE TABLE stock_movement, stock_balance, processed_event, pending_event RESTART IDENTITY");
    }

    @Test
    void shouldSetAbsoluteStockOnAdjustment() {
        process(stockAdjusted("evt-1", 10));

        assertThat(stock("acc-1", "sku-1").available()).isEqualTo(10);
    }

    @Test
    void shouldSubtractStockWhenOrderIsCreated() {
        process(stockAdjusted("evt-1", 10));
        process(orderCreated("evt-2", "order-1", 2));

        assertThat(stock("acc-1", "sku-1").available()).isEqualTo(8);
    }

    @Test
    void shouldRestoreBalanceWhenOrderIsCancelled() {
        process(stockAdjusted("evt-1", 10));
        process(orderCreated("evt-2", "order-1", 2));
        process(orderCancelled("evt-3", "order-1", 2));

        assertThat(stock("acc-1", "sku-1").available()).isEqualTo(10);
        assertThat(history("acc-1", "sku-1")).hasSize(3);
    }

    @Test
    void shouldIgnoreSameEventIdTwice() {
        ProcessEventResult first = process(stockAdjusted("evt-1", 10));
        ProcessEventResult second = process(stockAdjusted("evt-1", 10));

        assertThat(first.status()).isEqualTo(ProcessingStatus.PROCESSED);
        assertThat(second.status()).isEqualTo(ProcessingStatus.IGNORED);
        assertThat(history("acc-1", "sku-1")).hasSize(1);
    }

    @Test
    void shouldNotRestoreTwiceWhenCancellationIsRepeated() {
        process(stockAdjusted("evt-1", 10));
        process(orderCreated("evt-2", "order-1", 2));
        process(orderCancelled("evt-3", "order-1", 2));
        ProcessEventResult duplicatedCancellation = process(orderCancelled("evt-4", "order-1", 2));

        assertThat(duplicatedCancellation.status()).isEqualTo(ProcessingStatus.INCONSISTENT);
        assertThat(stock("acc-1", "sku-1").available()).isEqualTo(10);
        assertThat(queryInconsistenciesUseCase.listAll()).hasSize(1);
    }

    @Test
    void shouldStoreCancellationAsPendingAndResolveAfterCreationArrives() {
        process(stockAdjusted("evt-1", 10));

        ProcessEventResult pendingResult = process(orderCancelled("evt-2", "order-1", 2));
        ProcessEventResult createdResult = process(orderCreated("evt-3", "order-1", 2));

        assertThat(pendingResult.status()).isEqualTo(ProcessingStatus.PENDING);
        assertThat(createdResult.status()).isEqualTo(ProcessingStatus.PROCESSED);
        assertThat(stock("acc-1", "sku-1").available()).isEqualTo(10);
        assertThat(history("acc-1", "sku-1")).hasSize(3);
        assertThat(queryInconsistenciesUseCase.listAll())
                .singleElement()
                .satisfies(pending -> assertThat(pending.status()).isEqualTo(PendingEventStatus.RESOLVED));
    }

    @Test
    void shouldPreventNegativeStockOnConcurrentOrders() throws Exception {
        process(stockAdjusted("evt-1", 1));

        try (ExecutorService executor = Executors.newFixedThreadPool(2)) {
            Future<ProcessEventResult> first = executor.submit(task(orderCreated("evt-2", "order-1", 1)));
            Future<ProcessEventResult> second = executor.submit(task(orderCreated("evt-3", "order-2", 1)));

            List<ProcessEventResult> results = List.of(first.get(), second.get());

            assertThat(results.stream().map(ProcessEventResult::status))
                    .containsExactlyInAnyOrder(ProcessingStatus.PROCESSED, ProcessingStatus.INCONSISTENT);
        }

        assertThat(stock("acc-1", "sku-1").available()).isEqualTo(0);
        assertThat(history("acc-1", "sku-1").stream().filter(movement -> movement.type() == EventType.ORDER_CREATED)).hasSize(1);
    }

    @Test
    void shouldNotDuplicateRestorationWhenMarketplaceAndCancellationArrive() {
        process(stockAdjusted("evt-1", 10));
        process(orderCreated("evt-2", "order-1", 2));
        process(marketplaceRestored("evt-3", "order-1", 2));

        ProcessEventResult cancellationResult = process(orderCancelled("evt-4", "order-1", 2));

        assertThat(cancellationResult.status()).isEqualTo(ProcessingStatus.INCONSISTENT);
        assertThat(stock("acc-1", "sku-1").available()).isEqualTo(10);
    }

    @Test
    void shouldRejectCancellationAsInconsistentWhenMarketplaceAlreadyRestoredWithoutOrderCreation() {
        process(stockAdjusted("evt-1", 5));
        process(marketplaceRestored("evt-2", "order-1", 2));

        ProcessEventResult cancellationResult = process(orderCancelled("evt-3", "order-1", 2));

        assertThat(cancellationResult.status()).isEqualTo(ProcessingStatus.INCONSISTENT);
        assertThat(stock("acc-1", "sku-1").available()).isEqualTo(7);
    }

    private Callable<ProcessEventResult> task(StockEvent event) {
        return () -> processEventUseCase.process(event);
    }

    private ProcessEventResult process(StockEvent event) {
        return processEventUseCase.process(event);
    }

    private StockBalance stock(String accountId, String sku) {
        return queryStockUseCase.getByAccountAndSku(accountId, sku);
    }

    private List<StockMovement> history(String accountId, String sku) {
        return queryStockHistoryUseCase.getHistory(accountId, sku);
    }

    private StockEvent stockAdjusted(String eventId, int available) {
        return event(
                eventId,
                EventType.STOCK_ADJUSTED,
                Map.of("available", available)
        );
    }

    private StockEvent orderCreated(String eventId, String externalOrderId, int quantity) {
        return event(
                eventId,
                EventType.ORDER_CREATED,
                Map.of("quantity", quantity, "externalOrderId", externalOrderId)
        );
    }

    private StockEvent orderCancelled(String eventId, String externalOrderId, int quantity) {
        return event(
                eventId,
                EventType.ORDER_CANCELLED,
                Map.of("quantity", quantity, "externalOrderId", externalOrderId)
        );
    }

    private StockEvent marketplaceRestored(String eventId, String externalOrderId, int quantity) {
        return event(
                eventId,
                EventType.MARKETPLACE_STOCK_RESTORED,
                Map.of("quantity", quantity, "externalOrderId", externalOrderId, "marketplace", "mercado-livre")
        );
    }

    private StockEvent event(String eventId, EventType type, Map<String, Object> extras) {
        Map<String, Object> payload = new LinkedHashMap<>();
        payload.put("eventId", eventId);
        payload.put("type", type.name());
        payload.put("accountId", "acc-1");
        payload.put("sku", "sku-1");
        payload.put("occurredAt", OCCURRED_AT.toString());
        payload.putAll(extras);
        return new StockEvent(
                eventId,
                type,
                "acc-1",
                "sku-1",
                (Integer) payload.get("available"),
                (Integer) payload.get("quantity"),
                (Integer) payload.get("quantitySent"),
                (String) payload.get("externalOrderId"),
                (String) payload.get("marketplace"),
                OCCURRED_AT,
                toJson(payload)
        );
    }

    private String toJson(Map<String, Object> payload) {
        try {
            return objectMapper.writeValueAsString(payload);
        } catch (JsonProcessingException exception) {
            throw new IllegalStateException(exception);
        }
    }
}
