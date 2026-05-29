package com.gubee.stockreconciliation.domain.service;

import com.gubee.stockreconciliation.domain.model.PendingEvent;
import com.gubee.stockreconciliation.domain.port.in.QueryInconsistenciesUseCase;
import com.gubee.stockreconciliation.domain.port.out.PendingEventRepository;
import java.util.List;

public class InconsistencyQueryService implements QueryInconsistenciesUseCase {

    private final PendingEventRepository pendingEventRepository;

    public InconsistencyQueryService(PendingEventRepository pendingEventRepository) {
        this.pendingEventRepository = pendingEventRepository;
    }

    @Override
    public List<PendingEvent> listAll() {
        return pendingEventRepository.findAll();
    }
}
