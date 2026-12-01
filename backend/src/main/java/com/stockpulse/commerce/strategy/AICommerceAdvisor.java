package com.stockpulse.commerce.strategy;

import com.stockpulse.ai.LLMGateway;
import com.stockpulse.commerce.CommerceAdvisor;
import com.stockpulse.entities.Product;
import com.stockpulse.entities.PricingSuggestion;
import com.stockpulse.entities.ReorderSuggestion;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

@Component("aiCommerceAdvisor")
public class AICommerceAdvisor implements CommerceAdvisor {
    
    @Autowired
    private LLMGateway llmGateway;
    
    @Override
    public PricingSuggestion recommendPricing(Product product, String triggerReason) {
        return llmGateway.generatePricingRecommendation(product, triggerReason);
    }
    
    @Override
    public ReorderSuggestion recommendReorder(Product product, String triggerReason) {
        return llmGateway.generateReorderRecommendation(product, triggerReason);
    }
}