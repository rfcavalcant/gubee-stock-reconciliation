package com.gubee.stockreconciliation.domain.service;

import com.gubee.stockreconciliation.domain.model.StockBalance;
import com.gubee.stockreconciliation.domain.port.in.QueryStockUseCase;
import com.gubee.stockreconciliation.domain.port.out.StockBalanceRepository;
import java.time.OffsetDateTime;

public class StockQueryService implements QueryStockUseCase {

    private final StockBalanceRepository stockBalanceRepository;

    public StockQueryService(StockBalanceRepository stockBalanceRepository) {
        this.stockBalanceRepository = stockBalanceRepository;
    }

    @Override
    public StockBalance getByAccountAndSku(String accountId, String sku) {
        return stockBalanceRepository.findByAccountIdAndSku(accountId, sku)
                .orElseGet(() -> StockBalance.empty(accountId, sku));
    }
}
