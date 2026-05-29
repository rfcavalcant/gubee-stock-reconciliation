package com.gubee.stockreconciliation.adapter.out.persistence.adapter;

import com.gubee.stockreconciliation.adapter.out.persistence.mapper.ProcessedEventEntityMapper;
import com.gubee.stockreconciliation.adapter.out.persistence.repository.ProcessedEventJpaRepository;
import com.gubee.stockreconciliation.domain.model.ProcessedEvent;
import com.gubee.stockreconciliation.domain.port.out.ProcessedEventRepository;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.stereotype.Component;

@Component
public class ProcessedEventPersistenceAdapter implements ProcessedEventRepository {

    private final ProcessedEventJpaRepository processedEventJpaRepository;

    public ProcessedEventPersistenceAdapter(ProcessedEventJpaRepository processedEventJpaRepository) {
        this.processedEventJpaRepository = processedEventJpaRepository;
    }

    @Override
    public boolean saveIfAbsent(ProcessedEvent processedEvent) {
        if (processedEventJpaRepository.existsById(processedEvent.eventId())) {
            return false;
        }
        try {
            processedEventJpaRepository.saveAndFlush(ProcessedEventEntityMapper.toEntity(processedEvent));
            return true;
        } catch (DataIntegrityViolationException exception) {
            return false;
        }
    }
}
