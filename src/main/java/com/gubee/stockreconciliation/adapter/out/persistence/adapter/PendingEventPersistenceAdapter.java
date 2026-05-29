package com.gubee.stockreconciliation.adapter.out.persistence.adapter;

import com.gubee.stockreconciliation.adapter.out.persistence.mapper.PendingEventEntityMapper;
import com.gubee.stockreconciliation.adapter.out.persistence.repository.PendingEventJpaRepository;
import com.gubee.stockreconciliation.domain.model.PendingEvent;
import com.gubee.stockreconciliation.domain.port.out.PendingEventRepository;
import java.util.List;
import java.util.Optional;
import org.springframework.stereotype.Component;

@Component
public class PendingEventPersistenceAdapter implements PendingEventRepository {

    private final PendingEventJpaRepository pendingEventJpaRepository;

    public PendingEventPersistenceAdapter(PendingEventJpaRepository pendingEventJpaRepository) {
        this.pendingEventJpaRepository = pendingEventJpaRepository;
    }

    @Override
    public PendingEvent save(PendingEvent pendingEvent) {
        return PendingEventEntityMapper.toDomain(
                pendingEventJpaRepository.save(PendingEventEntityMapper.toEntity(pendingEvent))
        );
    }

    @Override
    public Optional<PendingEvent> findPendingCancellation(String accountId, String sku, String externalOrderId) {
        return pendingEventJpaRepository.findPendingCancellation(accountId, sku, externalOrderId)
                .map(PendingEventEntityMapper::toDomain);
    }

    @Override
    public boolean existsOpenProblemForOrder(String accountId, String sku, String externalOrderId) {
        return pendingEventJpaRepository.existsOpenProblemForOrder(accountId, sku, externalOrderId);
    }

    @Override
    public List<PendingEvent> findAll() {
        return pendingEventJpaRepository.findAllByOrderByCreatedAtAscIdAsc().stream()
                .map(PendingEventEntityMapper::toDomain)
                .toList();
    }
}
