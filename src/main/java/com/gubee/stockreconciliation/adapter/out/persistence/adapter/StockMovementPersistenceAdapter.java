package com.gubee.stockreconciliation.adapter.out.persistence.adapter;

import com.gubee.stockreconciliation.adapter.out.persistence.mapper.StockMovementEntityMapper;
import com.gubee.stockreconciliation.adapter.out.persistence.repository.StockMovementJpaRepository;
import com.gubee.stockreconciliation.domain.model.EventType;
import com.gubee.stockreconciliation.domain.model.StockMovement;
import com.gubee.stockreconciliation.domain.port.out.StockMovementRepository;
import java.util.List;
import org.springframework.stereotype.Component;

@Component
public class StockMovementPersistenceAdapter implements StockMovementRepository {

    private static final List<EventType> RESTORATION_TYPES = List.of(EventType.ORDER_CANCELLED, EventType.MARKETPLACE_STOCK_RESTORED);

    private final StockMovementJpaRepository stockMovementJpaRepository;

    public StockMovementPersistenceAdapter(StockMovementJpaRepository stockMovementJpaRepository) {
        this.stockMovementJpaRepository = stockMovementJpaRepository;
    }

    @Override
    public StockMovement save(StockMovement stockMovement) {
        return StockMovementEntityMapper.toDomain(
                stockMovementJpaRepository.save(StockMovementEntityMapper.toEntity(stockMovement))
        );
    }

    @Override
    public List<StockMovement> findHistory(String accountId, String sku) {
        return stockMovementJpaRepository.findByAccountIdAndSkuOrderByCreatedAtAscIdAsc(accountId, sku).stream()
                .map(StockMovementEntityMapper::toDomain)
                .toList();
    }

    @Override
    public boolean existsByBusinessKey(EventType type, String accountId, String externalOrderId, String sku) {
        return stockMovementJpaRepository.existsByTypeAndAccountIdAndExternalOrderIdAndSku(type, accountId, externalOrderId, sku);
    }

    @Override
    public boolean existsByTypeAndOrder(EventType type, String accountId, String externalOrderId, String sku) {
        return stockMovementJpaRepository.existsByTypeAndAccountIdAndExternalOrderIdAndSku(type, accountId, externalOrderId, sku);
    }

    @Override
    public boolean existsAnyRestorationForOrder(String accountId, String externalOrderId, String sku) {
        return stockMovementJpaRepository.existsByTypeInAndAccountIdAndExternalOrderIdAndSku(
                RESTORATION_TYPES,
                accountId,
                externalOrderId,
                sku
        );
    }
}
