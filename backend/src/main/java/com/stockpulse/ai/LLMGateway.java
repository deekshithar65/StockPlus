
package com.stockpulse.ai;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.stockpulse.model.Product;
import com.stockpulse.model.PricingSuggestion;
import com.stockpulse.model.ReorderSuggestion;
import com.stockpulse.model.enums.Direction;
import com.stockpulse.model.enums.SuggestionStatus;
import com.stockpulse.model.enums.TriggerReason;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestClient;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.Map;

@Service
public class LLMGateway {

    private final RestClient restClient;
    private final ObjectMapper objectMapper;

    @Value("${gemini.api.key:}")
    private String geminiApiKey;

    @Value("${groq.api.key:}")
    private String groqApiKey;

    @Value("${ollama.base.url:http://localhost:11434}")
    private String ollamaBaseUrl;

    @Value("${ai.provider:GEMINI}")
    private String aiProvider;

    public LLMGateway(ObjectMapper objectMapper) {
        this.objectMapper = objectMapper;
        this.restClient = RestClient.builder().build();
    }

    // --------------------------------------------------
    // Public recommendation methods
    // --------------------------------------------------

    public PricingSuggestion generatePricingRecommendation(
            Product product, String triggerReason) {

        try {
            String prompt = createPricingPrompt(product, triggerReason);
            String response = callLLM(prompt);

            return parsePricingResponse(response, product, triggerReason);

        } catch (Exception e) {
            return createFallbackPricingSuggestion(
                    product, triggerReason, e.getMessage());
        }
    }

    public ReorderSuggestion generateReorderRecommendation(
            Product product, String triggerReason) {

        try {
            String prompt = createReorderPrompt(product, triggerReason);
            String response = callLLM(prompt);

            return parseReorderResponse(response, product, triggerReason);

        } catch (Exception e) {
            return createFallbackReorderSuggestion(
                    product, triggerReason, e.getMessage());
        }
    }

    // --------------------------------------------------
    // Prompt creation
    // --------------------------------------------------

    private String createPricingPrompt(Product product, String triggerReason) {

        StringBuilder prompt = new StringBuilder();

        prompt.append("You are an expert e-commerce pricing analyst.\n");
        prompt.append("Analyze this product:\n\n");

        prompt.append("Product: ").append(product.getName()).append("\n");
        prompt.append("Category: ").append(product.getCategory()).append("\n");
        prompt.append("Current Price: ").append(product.getPrice()).append("\n");
        prompt.append("Current Stock: ").append(product.getStockQuantity()).append("\n");
        prompt.append("Reorder Threshold: ").append(product.getReorderThreshold()).append("\n");
        prompt.append("Demand Velocity: ").append(product.getDemandVelocity()).append("\n");
        prompt.append("Category Average Demand: ")
                .append(getCategoryAverageDemand(product.getCategory().name()))
                .append("\n");

        prompt.append("Trigger Reason: ").append(triggerReason).append("\n\n");

        if ("LOW_STOCK".equalsIgnoreCase(triggerReason)
                || "INVENTORY_LOW".equalsIgnoreCase(triggerReason)) {

            prompt.append("Stock is running low. Decide whether to increase, ");
            prompt.append("decrease, or hold the current price.\n");

        } else if ("HIGH_DEMAND".equalsIgnoreCase(triggerReason)
                || "DEMAND_SPIKE".equalsIgnoreCase(triggerReason)) {

            prompt.append("Demand is increasing. Decide whether to increase, ");
            prompt.append("decrease, or hold the current price.\n");
        }

        prompt.append("\nReturn only valid JSON:\n");
        prompt.append("{\n");
        prompt.append("  \"recommendedPrice\": 100.00,\n");
        prompt.append("  \"direction\": \"UP\",\n");
        prompt.append("  \"confidence\": 0.90,\n");
        prompt.append("  \"reasoning\": \"Brief explanation\"\n");
        prompt.append("}\n");

        return prompt.toString();
    }

    private String createReorderPrompt(Product product, String triggerReason) {

        StringBuilder prompt = new StringBuilder();

        prompt.append("You are an expert supply chain analyst.\n");
        prompt.append("Analyze this product:\n\n");

        prompt.append("Product: ").append(product.getName()).append("\n");
        prompt.append("Category: ").append(product.getCategory()).append("\n");
        prompt.append("Current Stock: ").append(product.getStockQuantity()).append("\n");
        prompt.append("Reorder Threshold: ").append(product.getReorderThreshold()).append("\n");
        prompt.append("Demand Velocity: ").append(product.getDemandVelocity()).append("\n");
        prompt.append("Trigger Reason: ").append(triggerReason).append("\n\n");

        prompt.append("Recommend a suitable reorder quantity considering ");
        prompt.append("demand, lead time, and safety stock.\n\n");

        prompt.append("Return only valid JSON:\n");
        prompt.append("{\n");
        prompt.append("  \"recommendedQuantity\": 20,\n");
        prompt.append("  \"confidence\": 0.90,\n");
        prompt.append("  \"reasoning\": \"Brief explanation\"\n");
        prompt.append("}\n");

        return prompt.toString();
    }

    // --------------------------------------------------
    // AI provider selection
    // --------------------------------------------------

    private String callLLM(String prompt) {

        switch (aiProvider.toUpperCase()) {
            case "GEMINI":
                return callGemini(prompt);

            case "GROQ":
                return callGroq(prompt);

            case "OLLAMA":
                return callOllama(prompt);

            default:
                throw new IllegalArgumentException(
                        "Unsupported AI provider: " + aiProvider);
        }
    }

    // --------------------------------------------------
    // Gemini
    // --------------------------------------------------

    private String callGemini(String prompt) {

        if (geminiApiKey == null || geminiApiKey.isBlank()) {
            throw new IllegalStateException("Gemini API key not configured");
        }

        String url =
                "https://generativelanguage.googleapis.com/v1beta/models/"
                + "gemini-2.0-flash:generateContent?key=" + geminiApiKey;

        Map<String, Object> requestBody = new HashMap<>();

        Map<String, Object> contents = new HashMap<>();
        contents.put("parts", new Object[]{
                Map.of("text", prompt)
        });

        requestBody.put("contents", new Object[]{contents});

        ResponseEntity<String> response = restClient.post()
                .uri(url)
                .contentType(MediaType.APPLICATION_JSON)
                .body(requestBody)
                .retrieve()
                .toEntity(String.class);

        return response.getBody();
    }

    // --------------------------------------------------
    // Groq
    // --------------------------------------------------

    private String callGroq(String prompt) {

        if (groqApiKey == null || groqApiKey.isBlank()) {
            throw new IllegalStateException("Groq API key not configured");
        }

        String url = "https://api.groq.com/openai/v1/chat/completions";

        Map<String, Object> requestBody = new HashMap<>();

        requestBody.put("model", "llama-3.3-70b-versatile");
        requestBody.put("messages", new Object[]{
                Map.of("role", "user", "content", prompt)
        });
        requestBody.put("temperature", 0.7);

        ResponseEntity<String> response = restClient.post()
                .uri(url)
                .header("Authorization", "Bearer " + groqApiKey)
                .contentType(MediaType.APPLICATION_JSON)
                .body(requestBody)
                .retrieve()
                .toEntity(String.class);

        return response.getBody();
    }

    // --------------------------------------------------
    // Ollama
    // --------------------------------------------------

    private String callOllama(String prompt) {

        String url = ollamaBaseUrl + "/api/chat";

        Map<String, Object> requestBody = new HashMap<>();

        requestBody.put("model", "llama3");
        requestBody.put("messages", new Object[]{
                Map.of("role", "user", "content", prompt)
        });
        requestBody.put("stream", false);

        ResponseEntity<String> response = restClient.post()
                .uri(url)
                .contentType(MediaType.APPLICATION_JSON)
                .body(requestBody)
                .retrieve()
                .toEntity(String.class);

        return response.getBody();
    }

    // --------------------------------------------------
    // Response parsing
    // --------------------------------------------------

    private String extractContent(String response) throws Exception {

        if (response == null || response.isBlank()) {
            throw new IllegalArgumentException("Empty AI response");
        }

        JsonNode jsonNode = objectMapper.readTree(response);

        // Gemini response
        JsonNode contentNode = jsonNode.path("candidates")
                .path(0)
                .path("content")
                .path("parts")
                .path(0)
                .path("text");

        // Groq response
        if (contentNode.isMissingNode()) {
            contentNode = jsonNode.path("choices")
                    .path(0)
                    .path("message")
                    .path("content");
        }

        // Ollama response
        if (contentNode.isMissingNode()) {
            contentNode = jsonNode.path("message").path("content");
        }

        if (contentNode.isMissingNode()) {
            throw new IllegalArgumentException("Unable to extract AI response content");
        }

        String content = contentNode.asText();

        int startIndex = content.indexOf("{");
        int endIndex = content.lastIndexOf("}");

        if (startIndex < 0 || endIndex < startIndex) {
            throw new IllegalArgumentException("AI response does not contain valid JSON");
        }

        return content.substring(startIndex, endIndex + 1);
    }

    private PricingSuggestion parsePricingResponse(
            String response, Product product, String triggerReason) throws Exception {

        JsonNode json = objectMapper.readTree(extractContent(response));

        PricingSuggestion suggestion = new PricingSuggestion();

        BigDecimal recommendedPrice =
                new BigDecimal(json.path("recommendedPrice").asText());

        suggestion.setProductId(product.getId());
        suggestion.setCurrentPrice(product.getPrice());
        suggestion.setSuggestedPrice(recommendedPrice);
        suggestion.setPriceDirection(parseDirection(
                json.path("direction").asText()));
        suggestion.setConfidenceScore(new BigDecimal(
                json.path("confidence").asText()));
        suggestion.setTriggerReason(parseTriggerReason(triggerReason));
        suggestion.setRationale(json.path("reasoning").asText());
        suggestion.setStatus(SuggestionStatus.PENDING);
        suggestion.setCreatedAt(LocalDateTime.now());
        suggestion.setExpiresAt(LocalDateTime.now().plusHours(24));

        return suggestion;
    }

    private ReorderSuggestion parseReorderResponse(
            String response, Product product, String triggerReason) throws Exception {

        JsonNode json = objectMapper.readTree(extractContent(response));

        ReorderSuggestion suggestion = new ReorderSuggestion();

        int recommendedQuantity =
                json.path("recommendedQuantity").asInt();

        if (recommendedQuantity < 1) {
            throw new IllegalArgumentException("Invalid recommended reorder quantity");
        }

        suggestion.setProductId(product.getId());
        suggestion.setSuggestedQuantity(recommendedQuantity);
        suggestion.setCurrentStock(product.getStockQuantity());
        suggestion.setReorderPoint(product.getReorderThreshold());
        suggestion.setEconomicOrderQuantity(recommendedQuantity);
        suggestion.setConfidenceScore(new BigDecimal(
                json.path("confidence").asText()));
        suggestion.setTriggerReason(parseTriggerReason(triggerReason));
        suggestion.setRationale(json.path("reasoning").asText());
        suggestion.setStatus(SuggestionStatus.PENDING);
        suggestion.setCreatedAt(LocalDateTime.now());
        suggestion.setExpiresAt(LocalDateTime.now().plusHours(24));

        return suggestion;
    }

    // --------------------------------------------------
    // Rule-based fallback
    // --------------------------------------------------

    private PricingSuggestion createFallbackPricingSuggestion(
            Product product, String triggerReason, String errorMessage) {

        PricingSuggestion suggestion = new PricingSuggestion();

        BigDecimal recommendedPrice = product.getPrice();
        Direction direction = Direction.STABLE;

        if (product.getStockQuantity() <= product.getReorderThreshold()) {

            recommendedPrice = product.getPrice()
                    .multiply(BigDecimal.valueOf(1.10));

            direction = Direction.UP;

        } else if (product.getDemandVelocity()
                > getCategoryAverageDemand(product.getCategory().name()) * 2) {

            recommendedPrice = product.getPrice()
                    .multiply(BigDecimal.valueOf(1.05));

            direction = Direction.UP;
        }

        suggestion.setProductId(product.getId());
        suggestion.setCurrentPrice(product.getPrice());
        suggestion.setSuggestedPrice(
                recommendedPrice.setScale(2, java.math.RoundingMode.HALF_UP));
        suggestion.setPriceDirection(direction);
        suggestion.setConfidenceScore(BigDecimal.valueOf(0.60));
        suggestion.setTriggerReason(parseTriggerReason(triggerReason));
        suggestion.setRationale(
                "Rule-based fallback because AI was unavailable: " + errorMessage);
        suggestion.setStatus(SuggestionStatus.PENDING);
        suggestion.setCreatedAt(LocalDateTime.now());
        suggestion.setExpiresAt(LocalDateTime.now().plusHours(24));

        return suggestion;
    }

    private ReorderSuggestion createFallbackReorderSuggestion(
            Product product, String triggerReason, String errorMessage) {

        ReorderSuggestion suggestion = new ReorderSuggestion();

        int recommendedQuantity = Math.max(
                1,
                (product.getReorderThreshold() * 3) - product.getStockQuantity()
        );

        suggestion.setProductId(product.getId());
        suggestion.setSuggestedQuantity(recommendedQuantity);
        suggestion.setCurrentStock(product.getStockQuantity());
        suggestion.setReorderPoint(product.getReorderThreshold());
        suggestion.setEconomicOrderQuantity(recommendedQuantity);
        suggestion.setConfidenceScore(BigDecimal.valueOf(0.60));
        suggestion.setTriggerReason(parseTriggerReason(triggerReason));
        suggestion.setRationale(
                "Rule-based fallback because AI was unavailable: " + errorMessage);
        suggestion.setStatus(SuggestionStatus.PENDING);
        suggestion.setCreatedAt(LocalDateTime.now());
        suggestion.setExpiresAt(LocalDateTime.now().plusHours(24));

        return suggestion;
    }

    // --------------------------------------------------
    // Helpers
    // --------------------------------------------------

    private Direction parseDirection(String direction) {

        if (direction == null) {
            return Direction.STABLE;
        }

        switch (direction.trim().toUpperCase()) {
            case "UP":
            case "INCREASE":
                return Direction.UP;

            case "DOWN":
            case "DECREASE":
                return Direction.DOWN;

            default:
                return Direction.STABLE;
        }
    }

    private TriggerReason parseTriggerReason(String reason) {

        if (reason == null) {
            return TriggerReason.LOW_STOCK;
        }

        switch (reason.trim().toUpperCase()) {
            case "INVENTORY_LOW":
            case "LOW_STOCK":
                return TriggerReason.LOW_STOCK;

            case "DEMAND_SPIKE":
            case "HIGH_DEMAND":
                return TriggerReason.HIGH_DEMAND;

            default:
                return TriggerReason.valueOf(reason.trim().toUpperCase());
        }
    }

    private double getCategoryAverageDemand(String category) {

        switch (category.toUpperCase()) {
            case "ELECTRONICS":
                return 5.0;

            case "CLOTHING":
                return 8.0;

            case "HOME_AND_GARDEN":
                return 3.0;

            case "SPORTS":
                return 5.0;

            case "BOOKS":
                return 4.0;

            default:
                return 5.0;
        }
    }
}
