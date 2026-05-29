package com.gubee.stockreconciliation.adapter.out.persistence.adapter;

import com.gubee.stockreconciliation.adapter.out.persistence.entity.StockBalanceId;
import com.gubee.stockreconciliation.adapter.out.persistence.mapper.StockBalanceEntityMapper;
import com.gubee.stockreconciliation.adapter.out.persistence.repository.StockBalanceJpaRepository;
import com.gubee.stockreconciliation.domain.model.ConcurrentUpdateException;
import com.gubee.stockreconciliation.domain.model.StockBalance;
import com.gubee.stockreconciliation.domain.port.out.StockBalanceRepository;
import java.util.Optional;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.orm.ObjectOptimisticLockingFailureException;
import org.springframework.stereotype.Component;

@Component
public class StockBalancePersistenceAdapter implements StockBalanceRepository {

    private final StockBalanceJpaRepository stockBalanceJpaRepository;

    public StockBalancePersistenceAdapter(StockBalanceJpaRepository stockBalanceJpaRepository) {
        this.stockBalanceJpaRepository = stockBalanceJpaRepository;
    }

    @Override
    public Optional<StockBalance> findByAccountIdAndSku(String accountId, String sku) {
        return stockBalanceJpaRepository.findById(new StockBalanceId(accountId, sku))
                .map(StockBalanceEntityMapper::toDomain);
    }

    @Override
    public StockBalance save(StockBalance stockBalance) {
        try {
            return StockBalanceEntityMapper.toDomain(
                    stockBalanceJpaRepository.saveAndFlush(StockBalanceEntityMapper.toEntity(stockBalance))
            );
        } catch (ObjectOptimisticLockingFailureException | DataIntegrityViolationException exception) {
            throw new ConcurrentUpdateException("Concurrent stock update detected", exception);
        }
    }
}
