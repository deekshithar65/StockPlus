package com.stockpulse.entities;

import jakarta.persistence.*;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.AllArgsConstructor;
import java.time.LocalDateTime;

@Entity
@Table(name = "reorder_suggestions")
@Data
@NoArgsConstructor
@AllArgsConstructor
public class ReorderSuggestion {
    
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "product_id", nullable = false)
    private Product product;
    
    @Column(nullable = false)
    private Integer currentStock;
    
    @Column(nullable = false)
    private Integer recommendedQuantity;
    
    @Column
    private Integer suggestedLeadTimeDays;
    
    @Column(precision = 3, scale = 2)
    private BigDecimal confidence; // 0-1
    
    @Column(columnDefinition = "TEXT")
    private String reasoning;
    
    @Column(length = 20, nullable = false)
    private String status; // PENDING, ACCEPTED, REJECTED
    
    @Column(length = 20, nullable = false)
    private String triggerReason; // INITIAL, INVENTORY_LOW, DEMAND_SPIKE, MANUAL
    
    @Column(nullable = false)
    private LocalDateTime createdAt;
    
    private LocalDateTime updatedAt;
    
    @PrePersist
    protected void onCreate() {
        createdAt = LocalDateTime.now();
        status = "PENDING";
    }
    
    @PreUpdate
    protected void onUpdate() {
        updatedAt = LocalDateTime.now();
    }
}