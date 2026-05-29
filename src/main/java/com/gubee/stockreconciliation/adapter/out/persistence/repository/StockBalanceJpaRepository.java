package com.gubee.stockreconciliation.adapter.out.persistence.repository;

import com.gubee.stockreconciliation.adapter.out.persistence.entity.StockBalanceEntity;
import com.gubee.stockreconciliation.adapter.out.persistence.entity.StockBalanceId;
import org.springframework.data.jpa.repository.JpaRepository;

public interface StockBalanceJpaRepository extends JpaRepository<StockBalanceEntity, StockBalanceId> {
}
