package com.waremanager.repository;

import com.waremanager.model.AllocationSkip;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;

public interface AllocationSkipRepository extends JpaRepository<AllocationSkip, Long> {
    List<AllocationSkip> findByOrderLineSalesOrderIdOrderByIdAsc(Long orderId);
}