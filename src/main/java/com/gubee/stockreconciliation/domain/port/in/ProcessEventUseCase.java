package com.gubee.stockreconciliation.domain.port.in;

import com.gubee.stockreconciliation.domain.model.ProcessEventResult;
import com.gubee.stockreconciliation.domain.model.StockEvent;

public interface ProcessEventUseCase {

    ProcessEventResult process(StockEvent event);
}
