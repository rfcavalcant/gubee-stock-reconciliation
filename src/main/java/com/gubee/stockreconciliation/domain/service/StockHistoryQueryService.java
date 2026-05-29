package com.gubee.stockreconciliation.domain.service;

import com.gubee.stockreconciliation.domain.model.StockMovement;
import com.gubee.stockreconciliation.domain.port.in.QueryStockHistoryUseCase;
import com.gubee.stockreconciliation.domain.port.out.StockMovementRepository;
import java.util.List;

public class StockHistoryQueryService implements QueryStockHistoryUseCase {

    private final StockMovementRepository stockMovementRepository;

    public StockHistoryQueryService(StockMovementRepository stockMovementRepository) {
        this.stockMovementRepository = stockMovementRepository;
    }

    @Override
    public List<StockMovement> getHistory(String accountId, String sku) {
        return stockMovementRepository.findHistory(accountId, sku);
    }
}
