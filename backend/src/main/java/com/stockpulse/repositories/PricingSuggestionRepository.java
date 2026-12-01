package com.stockpulse.repositories;

import com.stockpulse.entities.PricingSuggestion;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import java.util.List;

@Repository
public interface PricingSuggestionRepository extends JpaRepository<PricingSuggestion, Long> {
    
    List<PricingSuggestion> findByProductIdOrderByCreatedAtDesc(Long productId);
    
    List<PricingSuggestion> findByStatusOrderByCreatedAtDesc(String status);
    
    @Query("SELECT ps FROM PricingSuggestion ps WHERE ps.product.id = :productId AND ps.status = 'PENDING'")
    List<PricingSuggestion> findPendingByProductId(@Param("productId") Long productId);
    
    @Query("SELECT ps FROM PricingSuggestion ps WHERE ps.status = 'PENDING' ORDER BY ps.createdAt DESC")
    List<PricingSuggestion> findAllPending();
}