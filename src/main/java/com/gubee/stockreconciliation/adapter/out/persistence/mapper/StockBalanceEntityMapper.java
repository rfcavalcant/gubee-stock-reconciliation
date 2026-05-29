package com.gubee.stockreconciliation.adapter.out.persistence.mapper;

import com.gubee.stockreconciliation.adapter.out.persistence.entity.StockBalanceEntity;
import com.gubee.stockreconciliation.adapter.out.persistence.entity.StockBalanceId;
import com.gubee.stockreconciliation.domain.model.StockBalance;

public final class StockBalanceEntityMapper {

    private StockBalanceEntityMapper() {
    }

    public static StockBalanceEntity toEntity(StockBalance stockBalance) {
        return new StockBalanceEntity(
                new StockBalanceId(stockBalance.accountId(), stockBalance.sku()),
                stockBalance.available(),
                stockBalance.version(),
                stockBalance.updatedAt()
        );
    }

    public static StockBalance toDomain(StockBalanceEntity entity) {
        return new StockBalance(
                entity.getId().getAccountId(),
                entity.getId().getSku(),
                entity.getAvailable(),
                entity.getVersion(),
                entity.getUpdatedAt()
        );
    }
}
