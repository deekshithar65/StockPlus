package com.stockpulse.commerce.strategy;

import com.stockpulse.commerce.CommerceAdvisor;
import com.stockpulse.entities.Product;
import com.stockpulse.entities.PricingSuggestion;
import com.stockpulse.entities.ReorderSuggestion;
import org.springframework.stereotype.Component;
import java.math.BigDecimal;

@Component("ruleBasedCommerceAdvisor")
public class RuleBasedCommerceAdvisor implements CommerceAdvisor {
    
    @Override
    public PricingSuggestion recommendPricing(Product product, String triggerReason) {
        PricingSuggestion suggestion = new PricingSuggestion();
        suggestion.setProduct(product);
        suggestion.setCurrentPrice(product.getCurrentPrice());
        suggestion.setTriggerReason(triggerReason);
        
        BigDecimal recommendedPrice = product.getCurrentPrice();
        String direction = "HOLD";
        
        // Rule-based pricing logic
        if (product.getStockLevel() < product.getReorderThreshold()) {
            // Low stock - increase price by 10%
            recommendedPrice = product.getCurrentPrice().multiply(BigDecimal.valueOf(1.10));
            direction = "INCREASE";
        } else if (product.getDemandVelocity() > getCategoryAverageDemand(product.getCategory()) * 2) {
            // High demand - increase price by 5%
            recommendedPrice = product.getCurrentPrice().multiply(BigDecimal.valueOf(1.05));
            direction = "INCREASE";
        }
        // Else HOLD current price
        
        suggestion.setRecommendedPrice(recommendedPrice);
        suggestion.setDirection(direction);
        suggestion.setConfidence(BigDecimal.valueOf(0.8)); // Rule-based confidence
        suggestion.setReasoning(generatePricingReasoning(product, direction, triggerReason));
        
        return suggestion;
    }
    
    @Override
    public ReorderSuggestion recommendReorder(Product product, String triggerReason) {
        ReorderSuggestion suggestion = new ReorderSuggestion();
        suggestion.setProduct(product);
        suggestion.setCurrentStock(product.getStockLevel());
        suggestion.setTriggerReason(triggerReason);
        
        // Rule-based reorder logic
        int recommendedQuantity = Math.max(1, (product.getReorderThreshold() * 3) - product.getStockLevel());
        
        suggestion.setRecommendedQuantity(recommendedQuantity);
        suggestion.setSuggestedLeadTimeDays(7); // Default lead time
        suggestion.setConfidence(BigDecimal.valueOf(0.7)); // Rule-based confidence
        suggestion.setReasoning(generateReorderReasoning(product, recommendedQuantity, triggerReason));
        
        return suggestion;
    }
    
    private double getCategoryAverageDemand(String category) {
        // Simplified category average calculation
        // In a real implementation, this would come from historical data
        switch (category.toUpperCase()) {
            case "ELECTRONICS": return 5.0;
            case "APPAREL": return 8.0;
            case "HOME": return 3.0;
            default: return 5.0;
        }
    }
    
    private String generatePricingReasoning(Product product, String direction, String triggerReason) {
        StringBuilder reasoning = new StringBuilder();
        reasoning.append("Rule-based pricing recommendation triggered by ").append(triggerReason).append(". ");
        
        if ("INCREASE".equals(direction)) {
            if (product.getStockLevel() < product.getReorderThreshold()) {
                reasoning.append("Stock level (").append(product.getStockLevel())
                         .append(") is below reorder threshold (").append(product.getReorderThreshold())
                         .append("). Increasing price by 10% to protect remaining inventory.");
            } else if (product.getDemandVelocity() > getCategoryAverageDemand(product.getCategory()) * 2) {
                reasoning.append("Demand velocity (").append(product.getDemandVelocity())
                         .append(") is significantly higher than category average (")
                         .append(getCategoryAverageDemand(product.getCategory()) * 2)
                         .append("). Increasing price by 5% to capitalize on high demand.");
            }
        } else {
            reasoning.append("No significant pricing factors detected. Maintaining current price.");
        }
        
        return reasoning.toString();
    }
    
    private String generateReorderReasoning(Product product, int recommendedQuantity, String triggerReason) {
        StringBuilder reasoning = new StringBuilder();
        reasoning.append("Rule-based reorder recommendation triggered by ").append(triggerReason).append(". ");
        
        reasoning.append("Current stock (").append(product.getStockLevel())
                 .append(") needs replenishment. Recommended quantity calculated as (threshold × 3) - current stock = ")
                 .append("(").append(product.getReorderThreshold()).append(" × 3) - ")
                 .append(product.getStockLevel()).append(" = ").append(recommendedQuantity)
                 .append(". Minimum quantity enforced at 1.");
        
        return reasoning.toString();
    }
}