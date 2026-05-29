package com.gubee.stockreconciliation.domain.port.out;

import com.gubee.stockreconciliation.domain.model.PendingEvent;
import java.util.List;
import java.util.Optional;

public interface PendingEventRepository {

    PendingEvent save(PendingEvent pendingEvent);

    Optional<PendingEvent> findPendingCancellation(String accountId, String sku, String externalOrderId);

    boolean existsOpenProblemForOrder(String accountId, String sku, String externalOrderId);

    List<PendingEvent> findAll();
}
