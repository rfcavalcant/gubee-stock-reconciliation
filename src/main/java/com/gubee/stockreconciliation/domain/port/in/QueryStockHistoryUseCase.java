package com.gubee.stockreconciliation.domain.port.in;

import com.gubee.stockreconciliation.domain.model.StockMovement;
import java.util.List;

public interface QueryStockHistoryUseCase {

    List<StockMovement> getHistory(String accountId, String sku);
}
