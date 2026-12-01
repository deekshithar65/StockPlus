package com.stockpulse.controllers;

import com.stockpulse.commerce.CommerceAdvisor;
import com.stockpulse.entities.Product;
import com.stockpulse.entities.PricingSuggestion;
import com.stockpulse.entities.ReorderSuggestion;
import com.stockpulse.services.ProductService;
import com.stockpulse.services.SuggestionService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import java.util.Optional;

@RestController
@RequestMapping("/api")
@CrossOrigin(origins = "*")
public class SuggestionController {
    
    @Autowired
    private ProductService productService;
    
    @Autowired
    private SuggestionService suggestionService;
    
    @Autowired
    private CommerceAdvisor commerceAdvisor;
    
    @PostMapping("/products/{id}/suggest-pricing")
    public ResponseEntity<PricingSuggestion> generatePricingSuggestion(
            @PathVariable Long id,
            @RequestParam(defaultValue = "MANUAL") String triggerReason) {
        
        Optional<Product> productOpt = productService.getProductById(id);
        if (productOpt.isPresent()) {
            PricingSuggestion suggestion = commerceAdvisor.recommendPricing(productOpt.get(), triggerReason);
            PricingSuggestion savedSuggestion = suggestionService.savePricingSuggestion(suggestion);
            return ResponseEntity.ok(savedSuggestion);
        }
        return ResponseEntity.notFound().build();
    }
    
    @PostMapping("/products/{id}/suggest-reorder")
    public ResponseEntity<ReorderSuggestion> generateReorderSuggestion(
            @PathVariable Long id,
            @RequestParam(defaultValue = "MANUAL") String triggerReason) {
        
        Optional<Product> productOpt = productService.getProductById(id);
        if (productOpt.isPresent()) {
            ReorderSuggestion suggestion = commerceAdvisor.recommendReorder(productOpt.get(), triggerReason);
            ReorderSuggestion savedSuggestion = suggestionService.saveReorderSuggestion(suggestion);
            return ResponseEntity.ok(savedSuggestion);
        }
        return ResponseEntity.notFound().build();
    }
    
    @PatchMapping("/pricing-suggestions/{id}")
    public ResponseEntity<PricingSuggestion> updatePricingSuggestionStatus(
            @PathVariable Long id,
            @RequestBody SuggestionStatusUpdateRequest request) {
        
        try {
            PricingSuggestion updatedSuggestion = suggestionService.updatePricingSuggestionStatus(id, request.getStatus());
            return ResponseEntity.ok(updatedSuggestion);
        } catch (RuntimeException e) {
            return ResponseEntity.notFound().build();
        }
    }
    
    @PatchMapping("/reorder-suggestions/{id}")
    public ResponseEntity<ReorderSuggestion> updateReorderSuggestionStatus(
            @PathVariable Long id,
            @RequestBody SuggestionStatusUpdateRequest request) {
        
        try {
            ReorderSuggestion updatedSuggestion = suggestionService.updateReorderSuggestionStatus(id, request.getStatus());
            return ResponseEntity.ok(updatedSuggestion);
        } catch (RuntimeException e) {
            return ResponseEntity.notFound().build();
        }
    }
    
    @GetMapping("/pricing-suggestions/pending")
    public ResponseEntity<Iterable<PricingSuggestion>> getPendingPricingSuggestions() {
        return ResponseEntity.ok(suggestionService.getAllPendingPricingSuggestions());
    }
    
    @GetMapping("/reorder-suggestions/pending")
    public ResponseEntity<Iterable<ReorderSuggestion>> getPendingReorderSuggestions() {
        return ResponseEntity.ok(suggestionService.getAllPendingReorderSuggestions());
    }
    
    // Helper class for status update request
    public static class SuggestionStatusUpdateRequest {
        private String status; // ACCEPTED or REJECTED
        
        public String getStatus() {
            return status;
        }
        
        public void setStatus(String status) {
            this.status = status;
        }
    }
}