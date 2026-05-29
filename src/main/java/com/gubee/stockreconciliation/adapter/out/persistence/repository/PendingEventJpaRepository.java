package com.gubee.stockreconciliation.adapter.out.persistence.repository;

import com.gubee.stockreconciliation.adapter.out.persistence.entity.PendingEventEntity;
import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface PendingEventJpaRepository extends JpaRepository<PendingEventEntity, Long> {

    @Query(value = """
            select *
            from pending_event pe
            where pe.status = 'PENDING'
              and pe.reason like 'ORDER_CANCELLED%'
              and pe.payload ->> 'accountId' = :accountId
              and pe.payload ->> 'sku' = :sku
              and pe.payload ->> 'externalOrderId' = :externalOrderId
            order by pe.created_at asc
            limit 1
            """, nativeQuery = true)
    Optional<PendingEventEntity> findPendingCancellation(
            @Param("accountId") String accountId,
            @Param("sku") String sku,
            @Param("externalOrderId") String externalOrderId
    );

    @Query(value = """
            select case when count(*) > 0 then true else false end
            from pending_event pe
            where pe.status = 'PENDING'
              and pe.payload ->> 'accountId' = :accountId
              and pe.payload ->> 'sku' = :sku
              and pe.payload ->> 'externalOrderId' = :externalOrderId
            """, nativeQuery = true)
    boolean existsOpenProblemForOrder(
            @Param("accountId") String accountId,
            @Param("sku") String sku,
            @Param("externalOrderId") String externalOrderId
    );

    List<PendingEventEntity> findAllByOrderByCreatedAtAscIdAsc();
}
