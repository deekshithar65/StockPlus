package com.stockpulse.services;

import com.stockpulse.entities.Product;
import com.stockpulse.events.InventoryLowEvent;
import com.stockpulse.events.DemandSpikeEvent;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.stereotype.Service;

@Service
public class RecommendationEventPublisher {
    
    @Autowired
    private ApplicationEventPublisher eventPublisher;
    
    public void publishInventoryLowEvent(Product product, String triggerReason) {
        InventoryLowEvent event = new InventoryLowEvent(product, triggerReason);
        eventPublisher.publishEvent(event);
    }
    
    public void publishDemandSpikeEvent(Product product, String triggerReason) {
        DemandSpikeEvent event = new DemandSpikeEvent(product, triggerReason);
        eventPublisher.publishEvent(event);
    }
}