package com.gubee.stockreconciliation.domain.service;

import com.gubee.stockreconciliation.domain.model.EventType;
import com.gubee.stockreconciliation.domain.model.PendingEvent;
import com.gubee.stockreconciliation.domain.model.PendingEventStatus;
import com.gubee.stockreconciliation.domain.model.ProcessEventResult;
import com.gubee.stockreconciliation.domain.model.ProcessedEvent;
import com.gubee.stockreconciliation.domain.model.StockBalance;
import com.gubee.stockreconciliation.domain.model.StockEvent;
import com.gubee.stockreconciliation.domain.model.StockMovement;
import com.gubee.stockreconciliation.domain.port.out.EventPayloadParser;
import com.gubee.stockreconciliation.domain.port.out.PendingEventRepository;
import com.gubee.stockreconciliation.domain.port.out.ProcessedEventRepository;
import com.gubee.stockreconciliation.domain.port.out.StockBalanceRepository;
import com.gubee.stockreconciliation.domain.port.out.StockMovementRepository;
import java.time.OffsetDateTime;
import java.util.Optional;

public class StockEventProcessor {

    private static final String NEGATIVE_STOCK_REASON = "Insufficient stock: operation would make balance negative";

    private final ProcessedEventRepository processedEventRepository;
    private final StockBalanceRepository stockBalanceRepository;
    private final StockMovementRepository stockMovementRepository;
    private final PendingEventRepository pendingEventRepository;
    private final EventPayloadParser eventPayloadParser;

    public StockEventProcessor(
            ProcessedEventRepository processedEventRepository,
            StockBalanceRepository stockBalanceRepository,
            StockMovementRepository stockMovementRepository,
            PendingEventRepository pendingEventRepository,
            EventPayloadParser eventPayloadParser
    ) {
        this.processedEventRepository = processedEventRepository;
        this.stockBalanceRepository = stockBalanceRepository;
        this.stockMovementRepository = stockMovementRepository;
        this.pendingEventRepository = pendingEventRepository;
        this.eventPayloadParser = eventPayloadParser;
    }

    public ProcessEventResult processOnce(StockEvent event) {
        OffsetDateTime now = OffsetDateTime.now();
        if (!processedEventRepository.saveIfAbsent(new ProcessedEvent(event.eventId(), event.type(), now))) {
            return ProcessEventResult.ignored("Event already processed");
        }

        return switch (event.type()) {
            case STOCK_ADJUSTED -> processStockAdjusted(event, now);
            case ORDER_CREATED -> processOrderCreated(event, now);
            case ORDER_CANCELLED -> processOrderCancelled(event, now);
            case STOCK_SYNC_SENT -> processStockSyncSent(event, now);
            case MARKETPLACE_STOCK_RESTORED -> processMarketplaceStockRestored(event, now);
        };
    }

    private ProcessEventResult processStockAdjusted(StockEvent event, OffsetDateTime now) {
        StockBalance current = currentBalance(event, now);
        StockBalance updated = stockBalanceRepository.save(current.withAvailable(event.available(), now));
        stockMovementRepository.save(buildMovement(event, event.available() - current.available(), updated.available(), now));
        return ProcessEventResult.processed("Absolute stock adjustment applied");
    }

    private ProcessEventResult processOrderCreated(StockEvent event, OffsetDateTime now) {
        if (isLogicalDuplicate(event)) {
            return registerProblem(event, "Duplicate logical ORDER_CREATED");
        }

        StockBalance current = currentBalance(event, now);
        int newBalance = current.available() - event.quantity();
        if (newBalance < 0) {
            return registerProblem(event, NEGATIVE_STOCK_REASON);
        }

        StockBalance updated = stockBalanceRepository.save(current.withAvailable(newBalance, now));
        stockMovementRepository.save(buildMovement(event, -event.quantity(), updated.available(), now));
        resolvePendingCancellationIfAny(event, updated.available(), now);
        return ProcessEventResult.processed("Order creation applied");
    }

    private ProcessEventResult processOrderCancelled(StockEvent event, OffsetDateTime now) {
        if (isLogicalDuplicate(event)) {
            return registerProblem(event, "Duplicate logical ORDER_CANCELLED");
        }
        if (stockMovementRepository.existsAnyRestorationForOrder(event.accountId(), event.externalOrderId(), event.sku())) {
            return registerProblem(event, "Stock already restored for this order");
        }
        if (pendingEventRepository.existsOpenProblemForOrder(event.accountId(), event.sku(), event.externalOrderId())) {
            return registerProblem(event, "Another open problem already exists for this order");
        }
        if (!stockMovementRepository.existsByTypeAndOrder(EventType.ORDER_CREATED, event.accountId(), event.externalOrderId(), event.sku())) {
            savePendingEvent(event, "ORDER_CANCELLED without corresponding ORDER_CREATED", now);
            return ProcessEventResult.pending("Cancellation stored as pending until order creation arrives");
        }

        StockBalance current = currentBalance(event, now);
        int newBalance = current.available() + event.quantity();
        StockBalance updated = stockBalanceRepository.save(current.withAvailable(newBalance, now));
        stockMovementRepository.save(buildMovement(event, event.quantity(), updated.available(), now));
        return ProcessEventResult.processed("Order cancellation applied");
    }

    private ProcessEventResult processStockSyncSent(StockEvent event, OffsetDateTime now) {
        StockBalance current = currentBalance(event, now);
        stockMovementRepository.save(buildMovement(event, 0, current.available(), now));
        return ProcessEventResult.processed("Stock sync recorded without changing internal balance");
    }

    private ProcessEventResult processMarketplaceStockRestored(StockEvent event, OffsetDateTime now) {
        if (isLogicalDuplicate(event)) {
            return registerProblem(event, "Duplicate logical MARKETPLACE_STOCK_RESTORED");
        }
        if (stockMovementRepository.existsAnyRestorationForOrder(event.accountId(), event.externalOrderId(), event.sku())) {
            return registerProblem(event, "Stock already restored for this order");
        }

        StockBalance current = currentBalance(event, now);
        int newBalance = current.available() + event.quantity();
        StockBalance updated = stockBalanceRepository.save(current.withAvailable(newBalance, now));
        stockMovementRepository.save(buildMovement(event, event.quantity(), updated.available(), now));
        return ProcessEventResult.processed("Marketplace restoration applied");
    }

    private void resolvePendingCancellationIfAny(StockEvent createdEvent, int currentBalance, OffsetDateTime now) {
        Optional<PendingEvent> pendingCancellation = pendingEventRepository.findPendingCancellation(
                createdEvent.accountId(),
                createdEvent.sku(),
                createdEvent.externalOrderId()
        );
        if (pendingCancellation.isEmpty()) {
            return;
        }

        StockEvent cancellation = eventPayloadParser.parse(pendingCancellation.get().payload());
        if (stockMovementRepository.existsAnyRestorationForOrder(cancellation.accountId(), cancellation.externalOrderId(), cancellation.sku())) {
            pendingEventRepository.save(pendingCancellation.get().markResolved());
            return;
        }

        StockBalance current = currentBalance(cancellation, now).withAvailable(currentBalance, now);
        int restoredBalance = current.available() + cancellation.quantity();
        StockBalance updated = stockBalanceRepository.save(current.withAvailable(restoredBalance, now));
        stockMovementRepository.save(buildMovement(cancellation, cancellation.quantity(), updated.available(), now));
        pendingEventRepository.save(pendingCancellation.get().markResolved());
    }

    private boolean isLogicalDuplicate(StockEvent event) {
        return event.hasExternalOrder()
                && stockMovementRepository.existsByBusinessKey(event.type(), event.accountId(), event.externalOrderId(), event.sku());
    }

    private ProcessEventResult registerProblem(StockEvent event, String reason) {
        savePendingEvent(event, reason, OffsetDateTime.now());
        return ProcessEventResult.inconsistent(reason);
    }

    private void savePendingEvent(StockEvent event, String reason, OffsetDateTime now) {
        pendingEventRepository.save(new PendingEvent(null, event.eventId(), event.rawPayload(), reason, PendingEventStatus.PENDING, now));
    }

    private StockBalance currentBalance(StockEvent event, OffsetDateTime now) {
        return stockBalanceRepository.findByAccountIdAndSku(event.accountId(), event.sku())
                .orElseGet(() -> new StockBalance(event.accountId(), event.sku(), 0, null, now));
    }

    private StockMovement buildMovement(StockEvent event, int quantityChange, int balanceAfter, OffsetDateTime now) {
        return new StockMovement(
                null,
                event.accountId(),
                event.sku(),
                event.eventId(),
                event.type(),
                quantityChange,
                balanceAfter,
                event.externalOrderId(),
                event.marketplace(),
                event.occurredAt(),
                now
        );
    }
}
