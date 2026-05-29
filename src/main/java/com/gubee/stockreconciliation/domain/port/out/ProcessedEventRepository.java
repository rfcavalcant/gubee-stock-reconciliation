package com.gubee.stockreconciliation.domain.port.out;

import com.gubee.stockreconciliation.domain.model.ProcessedEvent;

public interface ProcessedEventRepository {

    boolean saveIfAbsent(ProcessedEvent processedEvent);
}
