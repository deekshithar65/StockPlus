package com.stockpulse.entities;

import jakarta.persistence.*;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.AllArgsConstructor;
import java.math.BigDecimal;

@Entity
@Table(name = "products")
@Data
@NoArgsConstructor
@AllArgsConstructor
public class Product {
    
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    
    @Column(unique = true, nullable = false)
    private String sku;
    
    @Column(nullable = false)
    private String name;
    
    @Column(nullable = false)
    private String category;
    
    @Column(precision = 10, scale = 2, nullable = false)
    private BigDecimal currentPrice;
    
    @Column(nullable = false)
    private Integer stockLevel;
    
    @Column(nullable = false)
    private Integer reorderThreshold;
    
    @Column(nullable = false)
    private Integer demandVelocity;
    
    @Column(nullable = false)
    private String status;
    
    @Column(precision = 10, scale = 2)
    private BigDecimal costPrice;
    
    private Long supplierId;
}