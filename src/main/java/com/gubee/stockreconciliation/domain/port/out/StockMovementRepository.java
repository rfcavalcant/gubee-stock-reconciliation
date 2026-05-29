package com.gubee.stockreconciliation.domain.port.out;

import com.gubee.stockreconciliation.domain.model.EventType;
import com.gubee.stockreconciliation.domain.model.StockMovement;
import java.util.List;

public interface StockMovementRepository {

    StockMovement save(StockMovement stockMovement);

    List<StockMovement> findHistory(String accountId, String sku);

    boolean existsByBusinessKey(EventType type, String accountId, String externalOrderId, String sku);

    boolean existsByTypeAndOrder(EventType type, String accountId, String externalOrderId, String sku);

    boolean existsAnyRestorationForOrder(String accountId, String externalOrderId, String sku);
}
