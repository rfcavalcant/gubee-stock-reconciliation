package com.gubee.stockreconciliation.domain.port.in;

import com.gubee.stockreconciliation.domain.model.StockBalance;

public interface QueryStockUseCase {

    StockBalance getByAccountAndSku(String accountId, String sku);
}
