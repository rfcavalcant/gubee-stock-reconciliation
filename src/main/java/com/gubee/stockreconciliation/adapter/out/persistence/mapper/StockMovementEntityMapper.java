package com.gubee.stockreconciliation.adapter.out.persistence.mapper;

import com.gubee.stockreconciliation.adapter.out.persistence.entity.StockMovementEntity;
import com.gubee.stockreconciliation.domain.model.StockMovement;

public final class StockMovementEntityMapper {

    private StockMovementEntityMapper() {
    }

    public static StockMovementEntity toEntity(StockMovement stockMovement) {
        return new StockMovementEntity(
                stockMovement.id(),
                stockMovement.accountId(),
                stockMovement.sku(),
                stockMovement.eventId(),
                stockMovement.type(),
                stockMovement.quantityChange(),
                stockMovement.balanceAfter(),
                stockMovement.externalOrderId(),
                stockMovement.marketplace(),
                stockMovement.occurredAt(),
                stockMovement.createdAt()
        );
    }

    public static StockMovement toDomain(StockMovementEntity entity) {
        return new StockMovement(
                entity.getId(),
                entity.getAccountId(),
                entity.getSku(),
                entity.getEventId(),
                entity.getType(),
                entity.getQuantityChange(),
                entity.getBalanceAfter(),
                entity.getExternalOrderId(),
                entity.getMarketplace(),
                entity.getOccurredAt(),
                entity.getCreatedAt()
        );
    }
}
