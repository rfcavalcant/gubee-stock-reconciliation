package com.gubee.stockreconciliation.adapter.in.web;

import com.gubee.stockreconciliation.adapter.in.web.dto.InconsistencyResponse;
import com.gubee.stockreconciliation.adapter.in.web.dto.StockMovementResponse;
import com.gubee.stockreconciliation.adapter.in.web.dto.StockResponse;
import com.gubee.stockreconciliation.adapter.in.web.mapper.ResponseMapper;
import com.gubee.stockreconciliation.domain.port.in.QueryInconsistenciesUseCase;
import com.gubee.stockreconciliation.domain.port.in.QueryStockHistoryUseCase;
import com.gubee.stockreconciliation.domain.port.in.QueryStockUseCase;
import java.util.List;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping
public class StockController {

    private final QueryStockUseCase queryStockUseCase;
    private final QueryStockHistoryUseCase queryStockHistoryUseCase;
    private final QueryInconsistenciesUseCase queryInconsistenciesUseCase;
    private final ResponseMapper responseMapper;

    public StockController(
            QueryStockUseCase queryStockUseCase,
            QueryStockHistoryUseCase queryStockHistoryUseCase,
            QueryInconsistenciesUseCase queryInconsistenciesUseCase,
            ResponseMapper responseMapper
    ) {
        this.queryStockUseCase = queryStockUseCase;
        this.queryStockHistoryUseCase = queryStockHistoryUseCase;
        this.queryInconsistenciesUseCase = queryInconsistenciesUseCase;
        this.responseMapper = responseMapper;
    }

    @GetMapping("/stocks/{accountId}/{sku}")
    public StockResponse getStock(@PathVariable String accountId, @PathVariable String sku) {
        return responseMapper.toResponse(queryStockUseCase.getByAccountAndSku(accountId, sku));
    }

    @GetMapping("/stocks/{accountId}/{sku}/history")
    public List<StockMovementResponse> getHistory(@PathVariable String accountId, @PathVariable String sku) {
        return queryStockHistoryUseCase.getHistory(accountId, sku).stream()
                .map(responseMapper::toResponse)
                .toList();
    }

    @GetMapping("/inconsistencies")
    public List<InconsistencyResponse> listInconsistencies() {
        return queryInconsistenciesUseCase.listAll().stream()
                .map(responseMapper::toResponse)
                .toList();
    }
}
