package com.stockpulse.entities;

import jakarta.persistence.*;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.AllArgsConstructor;
import java.math.BigDecimal;
import java.time.LocalDateTime;

@Entity
@Table(name = "inventory_snapshots")
@Data
@NoArgsConstructor
@AllArgsConstructor
public class InventorySnapshot {
    
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "product_id", nullable = false)
    private Product product;
    
    @Column(nullable = false)
    private Integer stockQuantity;
    
    @Column(precision = 10, scale = 2)
    private BigDecimal priceAtSnapshot;
    
    @Column(nullable = false)
    private LocalDateTime snapshotTimestamp;
    
    @PrePersist
    protected void onCreate() {
        snapshotTimestamp = LocalDateTime.now();
    }
}