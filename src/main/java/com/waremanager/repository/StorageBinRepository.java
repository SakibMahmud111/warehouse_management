package com.waremanager.repository;

import com.waremanager.model.StorageBin;
import org.springframework.data.jpa.repository.JpaRepository;

public interface StorageBinRepository extends JpaRepository<StorageBin, Long> {
}