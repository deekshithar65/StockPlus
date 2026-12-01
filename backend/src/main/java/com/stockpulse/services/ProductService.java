package com.stockpulse.services;

import com.stockpulse.entities.Product;
import com.stockpulse.repositories.ProductRepository;
import com.stockpulse.services.RecommendationEventPublisher;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.util.List;
import java.util.Optional;

@Service
@Transactional
public class ProductService {
    
    @Autowired
    private ProductRepository productRepository;
    
    @Autowired
    private RecommendationEventPublisher eventPublisher;
    
    public Product createProduct(Product product) {
        return productRepository.save(product);
    }
    
    public List<Product> getAllProducts() {
        return productRepository.findAll();
    }
    
    public List<Product> getProductsByCategory(String category) {
        return productRepository.findByCategory(category);
    }
    
    public List<Product> getProductsByStatus(String status) {
        return productRepository.findByStatus(status);
    }
    
    public List<Product> getProductsByCategoryAndStatus(String category, String status) {
        return productRepository.findByCategoryAndStatus(category, status);
    }
    
    public Optional<Product> getProductById(Long id) {
        return productRepository.findById(id);
    }
    
    public Optional<Product> getProductBySku(String sku) {
        return productRepository.findBySku(sku);
    }
    
    public Product updateProduct(Product product) {
        return productRepository.save(product);
    }
    
    public void deleteProduct(Long id) {
        productRepository.deleteById(id);
    }
    
    @Transactional
    public Product updateStock(Long productId, Integer newStock) {
        Optional<Product> productOpt = productRepository.findById(productId);
        if (productOpt.isPresent()) {
            Product product = productOpt.get();
            int oldStock = product.getStockLevel();
            product.setStockLevel(newStock);
            
            // Check for inventory low condition
            if (oldStock >= product.getReorderThreshold() && newStock < product.getReorderThreshold()) {
                eventPublisher.publishInventoryLowEvent(product, "INVENTORY_LOW");
            }
            
            return productRepository.save(product);
        }
        throw new RuntimeException("Product not found with id: " + productId);
    }
    
    @Transactional
    public Product simulateSale(Long productId) {
        Optional<Product> productOpt = productRepository.findById(productId);
        if (productOpt.isPresent()) {
            Product product = productOpt.get();
            if (product.getStockLevel() > 0) {
                int oldDemandVelocity = product.getDemandVelocity();
                product.setStockLevel(product.getStockLevel() - 1);
                product.setDemandVelocity(product.getDemandVelocity() + 1);
                
                // Check for inventory low condition
                if (product.getStockLevel() < product.getReorderThreshold() && 
                    (product.getStockLevel() + 1) >= product.getReorderThreshold()) {
                    eventPublisher.publishInventoryLowEvent(product, "INVENTORY_LOW");
                }
                
                // Check for demand spike condition
                double categoryAverage = getCategoryAverageDemand(product.getCategory());
                if (oldDemandVelocity < categoryAverage * 3 && product.getDemandVelocity() >= categoryAverage * 3) {
                    eventPublisher.publishDemandSpikeEvent(product, "DEMAND_SPIKE");
                }
                
                return productRepository.save(product);
            } else {
                throw new RuntimeException("Product out of stock: " + productId);
            }
        }
        throw new RuntimeException("Product not found with id: " + productId);
    }
    
    private double getCategoryAverageDemand(String category) {
        switch (category.toUpperCase()) {
            case "ELECTRONICS": return 5.0;
            case "APPAREL": return 8.0;
            case "HOME": return 3.0;
            default: return 5.0;
        }
    }
}