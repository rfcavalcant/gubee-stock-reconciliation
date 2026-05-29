package com.gubee.stockreconciliation.adapter.out.persistence.repository;

import com.gubee.stockreconciliation.adapter.out.persistence.entity.StockMovementEntity;
import com.gubee.stockreconciliation.domain.model.EventType;
import java.util.Collection;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;

public interface StockMovementJpaRepository extends JpaRepository<StockMovementEntity, Long> {

    List<StockMovementEntity> findByAccountIdAndSkuOrderByCreatedAtAscIdAsc(String accountId, String sku);

    boolean existsByTypeAndAccountIdAndExternalOrderIdAndSku(EventType type, String accountId, String externalOrderId, String sku);

    boolean existsByTypeInAndAccountIdAndExternalOrderIdAndSku(Collection<EventType> types, String accountId, String externalOrderId, String sku);
}
