package com.stockpulse.repositories;

import com.stockpulse.entities.Product;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import java.util.List;
import java.util.Optional;

@Repository
public interface ProductRepository extends JpaRepository<Product, Long> {
    
    Optional<Product> findBySku(String sku);
    
    List<Product> findByCategory(String category);
    
    List<Product> findByStatus(String status);
    
    @Query("SELECT p FROM Product p WHERE " +
           "(:category IS NULL OR p.category = :category) AND " +
           "(:status IS NULL OR p.status = :status)")
    List<Product> findByCategoryAndStatus(
        @Param("category") String category,
        @Param("status") String status
    );
    
    List<Product> findByStockLevelLessThan(Integer threshold);
    
    List<Product> findByDemandVelocityGreaterThan(Integer velocity);
}