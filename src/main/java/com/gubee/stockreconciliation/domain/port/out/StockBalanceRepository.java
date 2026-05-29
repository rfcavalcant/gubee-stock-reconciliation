package com.gubee.stockreconciliation.domain.port.out;

import com.gubee.stockreconciliation.domain.model.StockBalance;
import java.util.Optional;

public interface StockBalanceRepository {

    Optional<StockBalance> findByAccountIdAndSku(String accountId, String sku);

    StockBalance save(StockBalance stockBalance);
}
