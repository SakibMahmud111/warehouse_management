package com.waremanager.repository;

import com.waremanager.model.PickTask;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;

public interface PickTaskRepository extends JpaRepository<PickTask, Long> {
    List<PickTask> findByWaveIdOrderByIdAsc(Long waveId);
    boolean existsByReservationOrderLineSalesOrderIdAndWaveDoneFalse(Long orderId);
}