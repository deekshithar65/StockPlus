package com.stockpulse.config;

import com.stockpulse.commerce.CommerceAdvisor;
import com.stockpulse.commerce.strategy.RuleBasedCommerceAdvisor;
import com.stockpulse.commerce.strategy.AICommerceAdvisor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Primary;

@Configuration
public class CommerceConfig {
    
    @Value("${commerce.strategy:RULE_BASED}")
    private String strategy;
    
    @Bean
    @Primary
    public CommerceAdvisor commerceAdvisor(
            RuleBasedCommerceAdvisor ruleBasedCommerceAdvisor,
            AICommerceAdvisor aiCommerceAdvisor) {
        
        switch (strategy.toUpperCase()) {
            case "AI":
                return aiCommerceAdvisor;
            case "RULE_BASED":
            default:
                return ruleBasedCommerceAdvisor;
        }
    }
}