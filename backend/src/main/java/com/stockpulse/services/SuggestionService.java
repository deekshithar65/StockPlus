package com.stockpulse.services;

import com.stockpulse.entities.PricingSuggestion;
import com.stockpulse.entities.ReorderSuggestion;
import com.stockpulse.entities.Product;
import com.stockpulse.repositories.PricingSuggestionRepository;
import com.stockpulse.repositories.ReorderSuggestionRepository;
import com.stockpulse.repositories.ProductRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.util.List;
import java.util.Optional;

@Service
@Transactional
public class SuggestionService {
    
    @Autowired
    private PricingSuggestionRepository pricingSuggestionRepository;
    
    @Autowired
    private ReorderSuggestionRepository reorderSuggestionRepository;
    
    @Autowired
    private ProductRepository productRepository;
    
    public PricingSuggestion savePricingSuggestion(PricingSuggestion suggestion) {
        return pricingSuggestionRepository.save(suggestion);
    }
    
    public ReorderSuggestion saveReorderSuggestion(ReorderSuggestion suggestion) {
        return reorderSuggestionRepository.save(suggestion);
    }
    
    public List<PricingSuggestion> getAllPendingPricingSuggestions() {
        return pricingSuggestionRepository.findAllPending();
    }
    
    public List<ReorderSuggestion> getAllPendingReorderSuggestions() {
        return reorderSuggestionRepository.findAllPending();
    }
    
    @Transactional
    public PricingSuggestion updatePricingSuggestionStatus(Long suggestionId, String newStatus) {
        Optional<PricingSuggestion> suggestionOpt = pricingSuggestionRepository.findById(suggestionId);
        if (suggestionOpt.isPresent()) {
            PricingSuggestion suggestion = suggestionOpt.get();
            
            // Validate status transition
            if (!isValidStatusTransition(suggestion.getStatus(), newStatus)) {
                throw new RuntimeException("Invalid status transition from " + suggestion.getStatus() + " to " + newStatus);
            }
            
            suggestion.setStatus(newStatus);
            PricingSuggestion updatedSuggestion = pricingSuggestionRepository.save(suggestion);
            
            // If accepted, update the product price
            if ("ACCEPTED".equals(newStatus)) {
                updateProductPrice(suggestion);
            }
            
            return updatedSuggestion;
        }
        throw new RuntimeException("Pricing suggestion not found with id: " + suggestionId);
    }
    
    @Transactional
    public ReorderSuggestion updateReorderSuggestionStatus(Long suggestionId, String newStatus) {
        Optional<ReorderSuggestion> suggestionOpt = reorderSuggestionRepository.findById(suggestionId);
        if (suggestionOpt.isPresent()) {
            ReorderSuggestion suggestion = suggestionOpt.get();
            
            // Validate status transition
            if (!isValidStatusTransition(suggestion.getStatus(), newStatus)) {
                throw new RuntimeException("Invalid status transition from " + suggestion.getStatus() + " to " + newStatus);
            }
            
            suggestion.setStatus(newStatus);
            ReorderSuggestion updatedSuggestion = reorderSuggestionRepository.save(suggestion);
            
            // If accepted, update the product stock
            if ("ACCEPTED".equals(newStatus)) {
                updateProductStock(suggestion);
            }
            
            return updatedSuggestion;
        }
        throw new RuntimeException("Reorder suggestion not found with id: " + suggestionId);
    }
    
    private boolean isValidStatusTransition(String currentStatus, String newStatus) {
        // PENDING can go to ACCEPTED or REJECTED
        // ACCEPTED or REJECTED cannot change status
        if ("PENDING".equals(currentStatus)) {
            return "ACCEPTED".equals(newStatus) || "REJECTED".equals(newStatus);
        }
        return false; // Already ACCEPTED or REJECTED - no further changes allowed
    }
    
    private void updateProductPrice(PricingSuggestion suggestion) {
        Product product = suggestion.getProduct();
        if (suggestion.getRecommendedPrice() != null) {
            product.setCurrentPrice(suggestion.getRecommendedPrice());
            productRepository.save(product);
        }
    }
    
    private void updateProductStock(ReorderSuggestion suggestion) {
        Product product = suggestion.getProduct();
        int newStock = product.getStockLevel() + suggestion.getRecommendedQuantity();
        product.setStockLevel(newStock);
        productRepository.save(product);
    }
}