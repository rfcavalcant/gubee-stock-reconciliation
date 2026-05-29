package com.gubee.stockreconciliation.adapter.in.web.mapper;

import com.gubee.stockreconciliation.adapter.in.web.dto.InconsistencyResponse;
import com.gubee.stockreconciliation.adapter.in.web.dto.StockMovementResponse;
import com.gubee.stockreconciliation.adapter.in.web.dto.StockResponse;
import com.gubee.stockreconciliation.domain.model.PendingEvent;
import com.gubee.stockreconciliation.domain.model.StockBalance;
import com.gubee.stockreconciliation.domain.model.StockMovement;
import org.springframework.stereotype.Component;

@Component
public class ResponseMapper {

    public StockResponse toResponse(StockBalance stockBalance) {
        return new StockResponse(stockBalance.accountId(), stockBalance.sku(), stockBalance.available(), stockBalance.updatedAt());
    }

    public StockMovementResponse toResponse(StockMovement stockMovement) {
        return new StockMovementResponse(
                stockMovement.id(),
                stockMovement.eventId(),
                stockMovement.type(),
                stockMovement.quantityChange(),
                stockMovement.balanceAfter(),
                nullIfBlank(stockMovement.externalOrderId()),
                nullIfBlank(stockMovement.marketplace()),
                stockMovement.occurredAt(),
                stockMovement.createdAt()
        );
    }

    public InconsistencyResponse toResponse(PendingEvent pendingEvent) {
        return new InconsistencyResponse(
                pendingEvent.id(),
                pendingEvent.eventId(),
                pendingEvent.reason(),
                pendingEvent.status(),
                pendingEvent.payload(),
                pendingEvent.createdAt()
        );
    }
    private String nullIfBlank(String value) {
        return value == null || value.isBlank() ? null : value;
    }
}
