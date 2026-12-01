package com.stockpulse.listeners;

import com.stockpulse.commerce.CommerceAdvisor;
import com.stockpulse.entities.PricingSuggestion;
import com.stockpulse.entities.ReorderSuggestion;
import com.stockpulse.events.InventoryLowEvent;
import com.stockpulse.events.DemandSpikeEvent;
import com.stockpulse.repositories.PricingSuggestionRepository;
import com.stockpulse.repositories.ReorderSuggestionRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.event.EventListener;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Component;

@Component
public class RecommendationEventListener {
    
    @Autowired
    private CommerceAdvisor commerceAdvisor;
    
    @Autowired
    private PricingSuggestionRepository pricingSuggestionRepository;
    
    @Autowired
    private ReorderSuggestionRepository reorderSuggestionRepository;
    
    @EventListener
    @Async
    public void handleInventoryLowEvent(InventoryLowEvent event) {
        try {
            // Generate pricing suggestion
            PricingSuggestion pricingSuggestion = commerceAdvisor.recommendPricing(
                event.getProduct(), event.getTriggerReason());
            pricingSuggestionRepository.save(pricingSuggestion);
            
            // Generate reorder suggestion
            ReorderSuggestion reorderSuggestion = commerceAdvisor.recommendReorder(
                event.getProduct(), event.getTriggerReason());
            reorderSuggestionRepository.save(reorderSuggestion);
        } catch (Exception e) {
            // Log error but don't fail the main transaction
            System.err.println("Error generating recommendations for inventory low event: " + e.getMessage());
        }
    }
    
    @EventListener
    @Async
    public void handleDemandSpikeEvent(DemandSpikeEvent event) {
        try {
            // Generate pricing suggestion
            PricingSuggestion pricingSuggestion = commerceAdvisor.recommendPricing(
                event.getProduct(), event.getTriggerReason());
            pricingSuggestionRepository.save(pricingSuggestion);
            
            // Generate reorder suggestion
            ReorderSuggestion reorderSuggestion = commerceAdvisor.recommendReorder(
                event.getProduct(), event.getTriggerReason());
            reorderSuggestionRepository.save(reorderSuggestion);
        } catch (Exception e) {
            // Log error but don't fail the main transaction
            System.err.println("Error generating recommendations for demand spike event: " + e.getMessage());
        }
    }
}