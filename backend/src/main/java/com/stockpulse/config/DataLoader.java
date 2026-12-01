package com.stockpulse.config;

import com.stockpulse.entities.Product;
import com.stockpulse.repositories.ProductRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;
import java.math.BigDecimal;

@Component
public class DataLoader implements CommandLineRunner {
    
    @Autowired
    private ProductRepository productRepository;
    
    @Override
    public void run(String... args) throws Exception {
        // Check if products already exist
        if (productRepository.count() == 0) {
            // Load seed data
            createSeedProducts();
        }
    }
    
    private void createSeedProducts() {
        // PRD-003: Organic Cotton T-Shirt
        Product tshirt = new Product();
        tshirt.setSku("PRD-003");
        tshirt.setName("Organic Cotton T-Shirt");
        tshirt.setCategory("APPAREL");
        tshirt.setCurrentPrice(BigDecimal.valueOf(24.99));
        tshirt.setStockLevel(8);
        tshirt.setReorderThreshold(15);
        tshirt.setDemandVelocity(12);
        tshirt.setStatus("Active");
        productRepository.save(tshirt);
        
        // PRD-008: Hoodie – Heather Grey
        Product hoodie = new Product();
        hoodie.setSku("PRD-008");
        hoodie.setName("Hoodie – Heather Grey");
        hoodie.setCategory("APPAREL");
        hoodie.setCurrentPrice(BigDecimal.valueOf(54.99));
        hoodie.setStockLevel(11);
        hoodie.setReorderThreshold(12);
        hoodie.setDemandVelocity(15);
        hoodie.setStatus("Active");
        productRepository.save(hoodie);
        
        // PRD-001: Wireless Earbuds
        Product earbuds = new Product();
        earbuds.setSku("PRD-001");
        earbuds.setName("Wireless Earbuds");
        earbuds.setCategory("ELECTRONICS");
        earbuds.setCurrentPrice(BigDecimal.valueOf(79.99));
        earbuds.setStockLevel(45);
        earbuds.setReorderThreshold(20);
        earbuds.setDemandVelocity(3);
        earbuds.setStatus("Active");
        productRepository.save(earbuds);
        
        // PRD-006: LED Desk Lamp
        Product lamp = new Product();
        lamp.setSku("PRD-006");
        lamp.setName("LED Desk Lamp");
        lamp.setCategory("HOME");
        lamp.setCurrentPrice(BigDecimal.valueOf(39.99));
        lamp.setStockLevel(0);
        lamp.setReorderThreshold(15);
        lamp.setDemandVelocity(0);
        lamp.setStatus("Active");
        productRepository.save(lamp);
        
        // Additional products for completeness
        Product jeans = new Product();
        jeans.setSku("PRD-004");
        jeans.setName("Slim Fit Jeans");
        jeans.setCategory("APPAREL");
        jeans.setCurrentPrice(BigDecimal.valueOf(49.99));
        jeans.setStockLevel(25);
        jeans.setReorderThreshold(10);
        jeans.setDemandVelocity(8);
        jeans.setStatus("Active");
        productRepository.save(jeans);
        
        Product phone = new Product();
        phone.setSku("PRD-002");
        phone.setName("Smartphone Case");
        phone.setCategory("ELECTRONICS");
        phone.setCurrentPrice(BigDecimal.valueOf(19.99));
        phone.setStockLevel(15);
        phone.setReorderThreshold(20);
        phone.setDemandVelocity(5);
        phone.setStatus("Active");
        productRepository.save(phone);
        
        Product mug = new Product();
        mug.setSku("PRD-005");
        mug.setName("Ceramic Coffee Mug");
        mug.setCategory("HOME");
        mug.setCurrentPrice(BigDecimal.valueOf(12.99));
        mug.setStockLevel(30);
        mug.setReorderThreshold(15);
        mug.setDemandVelocity(4);
        mug.setStatus("Active");
        productRepository.save(mug);
        
        Product watch = new Product();
        watch.setSku("PRD-007");
        watch.setName("Fitness Tracker Watch");
        watch.setCategory("ELECTRONICS");
        watch.setCurrentPrice(BigDecimal.valueOf(89.99));
        watch.setStockLevel(18);
        watch.setReorderThreshold(10);
        watch.setDemandVelocity(7);
        watch.setStatus("Active");
        productRepository.save(watch);
    }
}