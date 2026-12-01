package com.stockpulse.repositories;

import com.stockpulse.entities.InventorySnapshot;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import java.util.List;

@Repository
public interface InventorySnapshotRepository extends JpaRepository<InventorySnapshot, Long> {
    
    List<InventorySnapshot> findByProductIdOrderBySnapshotTimestampDesc(Long productId);
}