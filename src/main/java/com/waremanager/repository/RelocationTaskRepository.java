package com.waremanager.repository;

import com.waremanager.model.RelocationTask;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;

public interface RelocationTaskRepository extends JpaRepository<RelocationTask, Long> {
    List<RelocationTask> findByDoneFalseOrderByIdAsc();
}