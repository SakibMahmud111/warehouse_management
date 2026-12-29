package com.waremanager.repository;

import com.waremanager.model.StockMovement;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;

public interface StockMovementRepository extends JpaRepository<StockMovement, Long> {
    List<StockMovement> findByBatchIdOrderByOccurredAtAscIdAsc(Long batchId);
}