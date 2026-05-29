package com.gubee.stockreconciliation.config;

import com.gubee.stockreconciliation.domain.model.ConcurrentUpdateException;
import com.gubee.stockreconciliation.domain.model.ProcessEventResult;
import com.gubee.stockreconciliation.domain.model.StockEvent;
import com.gubee.stockreconciliation.domain.port.in.ProcessEventUseCase;
import com.gubee.stockreconciliation.domain.port.in.QueryInconsistenciesUseCase;
import com.gubee.stockreconciliation.domain.port.in.QueryStockHistoryUseCase;
import com.gubee.stockreconciliation.domain.port.in.QueryStockUseCase;
import com.gubee.stockreconciliation.domain.port.out.EventPayloadParser;
import com.gubee.stockreconciliation.domain.port.out.PendingEventRepository;
import com.gubee.stockreconciliation.domain.port.out.ProcessedEventRepository;
import com.gubee.stockreconciliation.domain.port.out.StockBalanceRepository;
import com.gubee.stockreconciliation.domain.port.out.StockMovementRepository;
import com.gubee.stockreconciliation.domain.service.InconsistencyQueryService;
import com.gubee.stockreconciliation.domain.service.StockEventProcessor;
import com.gubee.stockreconciliation.domain.service.StockHistoryQueryService;
import com.gubee.stockreconciliation.domain.service.StockQueryService;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.transaction.support.TransactionTemplate;

@Configuration
public class UseCaseConfig {

    @Bean
    StockEventProcessor stockEventProcessor(
            ProcessedEventRepository processedEventRepository,
            StockBalanceRepository stockBalanceRepository,
            StockMovementRepository stockMovementRepository,
            PendingEventRepository pendingEventRepository,
            EventPayloadParser eventPayloadParser
    ) {
        return new StockEventProcessor(
                processedEventRepository,
                stockBalanceRepository,
                stockMovementRepository,
                pendingEventRepository,
                eventPayloadParser
        );
    }

    @Bean
    ProcessEventUseCase processEventUseCase(StockEventProcessor processor, TransactionTemplate transactionTemplate) {
        return new ProcessEventUseCase() {
            private static final int MAX_RETRIES = 3;

            @Override
            public ProcessEventResult process(StockEvent event) {
                int attempts = 0;
                while (true) {
                    attempts++;
                    try {
                        return transactionTemplate.execute(status -> processor.processOnce(event));
                    } catch (ConcurrentUpdateException exception) {
                        if (attempts >= MAX_RETRIES) {
                            throw exception;
                        }
                    }
                }
            }
        };
    }

    @Bean
    QueryStockUseCase queryStockUseCase(StockBalanceRepository stockBalanceRepository) {
        return new StockQueryService(stockBalanceRepository);
    }

    @Bean
    QueryStockHistoryUseCase queryStockHistoryUseCase(StockMovementRepository stockMovementRepository) {
        return new StockHistoryQueryService(stockMovementRepository);
    }

    @Bean
    QueryInconsistenciesUseCase queryInconsistenciesUseCase(PendingEventRepository pendingEventRepository) {
        return new InconsistencyQueryService(pendingEventRepository);
    }
}
