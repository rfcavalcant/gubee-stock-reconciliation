package com.gubee.stockreconciliation.domain.service;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import com.gubee.stockreconciliation.domain.model.EventType;
import com.gubee.stockreconciliation.domain.model.PendingEvent;
import com.gubee.stockreconciliation.domain.model.ProcessEventResult;
import com.gubee.stockreconciliation.domain.model.ProcessingStatus;
import com.gubee.stockreconciliation.domain.model.StockBalance;
import com.gubee.stockreconciliation.domain.model.StockEvent;
import com.gubee.stockreconciliation.domain.port.out.EventPayloadParser;
import com.gubee.stockreconciliation.domain.port.out.PendingEventRepository;
import com.gubee.stockreconciliation.domain.port.out.ProcessedEventRepository;
import com.gubee.stockreconciliation.domain.port.out.StockBalanceRepository;
import com.gubee.stockreconciliation.domain.port.out.StockMovementRepository;
import java.time.OffsetDateTime;
import java.util.Optional;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class StockEventProcessorTest {

    @Mock
    private ProcessedEventRepository processedEventRepository;
    @Mock
    private StockBalanceRepository stockBalanceRepository;
    @Mock
    private StockMovementRepository stockMovementRepository;
    @Mock
    private PendingEventRepository pendingEventRepository;
    @Mock
    private EventPayloadParser eventPayloadParser;

    private StockEventProcessor processor;

    @BeforeEach
    void setUp() {
        processor = new StockEventProcessor(
                processedEventRepository,
                stockBalanceRepository,
                stockMovementRepository,
                pendingEventRepository,
                eventPayloadParser
        );
    }

    @Test
    void shouldIgnoreAlreadyProcessedEvent() {
        StockEvent event = orderCreated("evt-1", "order-1", 2);
        when(processedEventRepository.saveIfAbsent(any())).thenReturn(false);

        ProcessEventResult result = processor.processOnce(event);

        assertThat(result.status()).isEqualTo(ProcessingStatus.IGNORED);
        verify(stockBalanceRepository, never()).save(any());
        verify(stockMovementRepository, never()).save(any());
    }

    @Test
    void shouldStoreCancellationAsPendingWhenCreateDidNotArriveYet() {
        StockEvent event = orderCancelled("evt-2", "order-2", 2);
        when(processedEventRepository.saveIfAbsent(any())).thenReturn(true);
        when(stockMovementRepository.existsByBusinessKey(any(), any(), any(), any())).thenReturn(false);
        when(pendingEventRepository.existsOpenProblemForOrder("acc", "sku-1", "order-2")).thenReturn(false);
        when(stockMovementRepository.existsByTypeAndOrder(EventType.ORDER_CREATED, "acc", "order-2", "sku-1")).thenReturn(false);

        ProcessEventResult result = processor.processOnce(event);

        assertThat(result.status()).isEqualTo(ProcessingStatus.PENDING);
        verify(pendingEventRepository).save(any(PendingEvent.class));
        verify(stockMovementRepository, never()).save(any());
    }

    @Test
    void shouldRejectOrderCreationThatWouldMakeStockNegative() {
        StockEvent event = orderCreated("evt-3", "order-3", 5);
        when(processedEventRepository.saveIfAbsent(any())).thenReturn(true);
        when(stockMovementRepository.existsByBusinessKey(any(), any(), any(), any())).thenReturn(false);
        when(stockBalanceRepository.findByAccountIdAndSku("acc", "sku-1"))
                .thenReturn(Optional.of(new StockBalance("acc", "sku-1", 3, 0L, OffsetDateTime.now())));

        ProcessEventResult result = processor.processOnce(event);

        assertThat(result.status()).isEqualTo(ProcessingStatus.INCONSISTENT);
        verify(pendingEventRepository).save(any(PendingEvent.class));
        verify(stockBalanceRepository, never()).save(any());
    }

    @Test
    void shouldRejectCancellationWhenStockWasAlreadyRestored() {
        StockEvent event = orderCancelled("evt-4", "order-4", 2);
        when(processedEventRepository.saveIfAbsent(any())).thenReturn(true);
        when(stockMovementRepository.existsByBusinessKey(any(), any(), any(), any())).thenReturn(false);
        when(stockMovementRepository.existsAnyRestorationForOrder("acc", "order-4", "sku-1")).thenReturn(true);

        ProcessEventResult result = processor.processOnce(event);

        assertThat(result.status()).isEqualTo(ProcessingStatus.INCONSISTENT);
        verify(pendingEventRepository).save(any(PendingEvent.class));
        verify(stockBalanceRepository, never()).save(any());
        verify(stockMovementRepository, never()).save(any());
    }

    private StockEvent orderCreated(String eventId, String externalOrderId, int quantity) {
        return new StockEvent(
                eventId,
                EventType.ORDER_CREATED,
                "acc",
                "sku-1",
                null,
                quantity,
                null,
                externalOrderId,
                null,
                OffsetDateTime.parse("2026-05-29T10:00:00Z"),
                "{\"eventId\":\"%s\"}".formatted(eventId)
        );
    }

    private StockEvent orderCancelled(String eventId, String externalOrderId, int quantity) {
        return new StockEvent(
                eventId,
                EventType.ORDER_CANCELLED,
                "acc",
                "sku-1",
                null,
                quantity,
                null,
                externalOrderId,
                null,
                OffsetDateTime.parse("2026-05-29T10:00:00Z"),
                "{\"eventId\":\"%s\"}".formatted(eventId)
        );
    }
}
