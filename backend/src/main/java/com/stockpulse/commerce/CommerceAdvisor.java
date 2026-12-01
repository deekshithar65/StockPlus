package com.stockpulse.commerce;

import com.stockpulse.entities.Product;
import com.stockpulse.entities.PricingSuggestion;
import com.stockpulse.entities.ReorderSuggestion;

public interface CommerceAdvisor {
    
    PricingSuggestion recommendPricing(Product product, String triggerReason);
    
    ReorderSuggestion recommendReorder(Product product, String triggerReason);
}