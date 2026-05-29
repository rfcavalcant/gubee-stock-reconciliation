package com.gubee.stockreconciliation.adapter.out.persistence.entity;

import com.gubee.stockreconciliation.domain.model.EventType;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import java.time.OffsetDateTime;

@Entity
@Table(name = "stock_movement")
public class StockMovementEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "account_id", nullable = false, length = 100)
    private String accountId;

    @Column(name = "sku", nullable = false, length = 150)
    private String sku;

    @Column(name = "event_id", nullable = false, length = 100)
    private String eventId;

    @Enumerated(EnumType.STRING)
    @Column(name = "type", nullable = false, length = 50)
    private EventType type;

    @Column(name = "quantity_change", nullable = false)
    private int quantityChange;

    @Column(name = "balance_after", nullable = false)
    private int balanceAfter;

    @Column(name = "external_order_id", length = 100)
    private String externalOrderId;

    @Column(name = "marketplace", length = 100)
    private String marketplace;

    @Column(name = "occurred_at", nullable = false)
    private OffsetDateTime occurredAt;

    @Column(name = "created_at", nullable = false)
    private OffsetDateTime createdAt;

    protected StockMovementEntity() {
    }

    public StockMovementEntity(
            Long id,
            String accountId,
            String sku,
            String eventId,
            EventType type,
            int quantityChange,
            int balanceAfter,
            String externalOrderId,
            String marketplace,
            OffsetDateTime occurredAt,
            OffsetDateTime createdAt
    ) {
        this.id = id;
        this.accountId = accountId;
        this.sku = sku;
        this.eventId = eventId;
        this.type = type;
        this.quantityChange = quantityChange;
        this.balanceAfter = balanceAfter;
        this.externalOrderId = externalOrderId;
        this.marketplace = marketplace;
        this.occurredAt = occurredAt;
        this.createdAt = createdAt;
    }

    public Long getId() {
        return id;
    }

    public String getAccountId() {
        return accountId;
    }

    public String getSku() {
        return sku;
    }

    public String getEventId() {
        return eventId;
    }

    public EventType getType() {
        return type;
    }

    public int getQuantityChange() {
        return quantityChange;
    }

    public int getBalanceAfter() {
        return balanceAfter;
    }

    public String getExternalOrderId() {
        return externalOrderId;
    }

    public String getMarketplace() {
        return marketplace;
    }

    public OffsetDateTime getOccurredAt() {
        return occurredAt;
    }

    public OffsetDateTime getCreatedAt() {
        return createdAt;
    }
}
