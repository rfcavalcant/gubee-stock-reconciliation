package com.gubee.stockreconciliation.adapter.out.persistence.entity;

import jakarta.persistence.Column;
import jakarta.persistence.EmbeddedId;
import jakarta.persistence.Entity;
import jakarta.persistence.Table;
import jakarta.persistence.Version;
import java.time.OffsetDateTime;

@Entity
@Table(name = "stock_balance")
public class StockBalanceEntity {

    @EmbeddedId
    private StockBalanceId id;

    @Column(name = "available", nullable = false)
    private int available;

    @Version
    @Column(name = "version")
    private Long version;

    @Column(name = "updated_at", nullable = false)
    private OffsetDateTime updatedAt;

    protected StockBalanceEntity() {
    }

    public StockBalanceEntity(StockBalanceId id, int available, Long version, OffsetDateTime updatedAt) {
        this.id = id;
        this.available = available;
        this.version = version;
        this.updatedAt = updatedAt;
    }

    public StockBalanceId getId() {
        return id;
    }

    public int getAvailable() {
        return available;
    }

    public Long getVersion() {
        return version;
    }

    public OffsetDateTime getUpdatedAt() {
        return updatedAt;
    }
}
