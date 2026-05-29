package com.gubee.stockreconciliation.domain.port.out;

import com.gubee.stockreconciliation.domain.model.StockEvent;

public interface EventPayloadParser {

    StockEvent parse(String payload);
}
