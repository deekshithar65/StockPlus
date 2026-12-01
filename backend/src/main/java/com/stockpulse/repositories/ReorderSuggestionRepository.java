package com.stockpulse.repositories;

import com.stockpulse.entities.ReorderSuggestion;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import java.util.List;

@Repository
public interface ReorderSuggestionRepository extends JpaRepository<ReorderSuggestion, Long> {
    
    List<ReorderSuggestion> findByProductIdOrderByCreatedAtDesc(Long productId);
    
    List<ReorderSuggestion> findByStatusOrderByCreatedAtDesc(String status);
    
    @Query("SELECT rs FROM ReorderSuggestion rs WHERE rs.product.id = :productId AND rs.status = 'PENDING'")
    List<ReorderSuggestion> findPendingByProductId(@Param("productId") Long productId);
    
    @Query("SELECT rs FROM ReorderSuggestion rs WHERE rs.status = 'PENDING' ORDER BY rs.createdAt DESC")
    List<ReorderSuggestion> findAllPending();
}