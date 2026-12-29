package com.waremanager.repository;

import com.waremanager.model.PickWave;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;

public interface PickWaveRepository extends JpaRepository<PickWave, Long> {
    List<PickWave> findByDoneFalseOrderByIdAsc();
}