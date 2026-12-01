# Architecture Decision Records (ADR)

## 1. Commerce Logic Residency

**Context**: Where should the core commerce logic (pricing and reorder recommendations) reside in the application architecture?

**Options**:
- In the service layer mixed with other business logic
- In a dedicated commerce engine module
- In the controller layer
- In a separate microservice

**Decision**: Implement a dedicated commerce engine module with pluggable strategies.

**Tradeoffs**: 
- PRO: Clear separation of concerns and easy to test
- PRO: Strategy pattern allows easy switching between rule-based and AI implementations
- CON: Additional complexity in initial setup
- CON: More files and interfaces to maintain

## 2. AI Call Strategy

**Context**: Should pricing and reorder recommendations use one combined AI call or separate calls?

**Options**:
- Single AI call with combined analysis
- Separate AI calls for pricing and reorder
- Hybrid approach based on trigger reason

**Decision**: Separate AI calls for pricing and reorder recommendations.

**Tradeoffs**:
- PRO: Better modularity and focused prompts
- PRO: Independent failure handling and retry mechanisms
- PRO: Easier to optimize prompts individually
- CON: Potentially higher API costs
- CON: Multiple network calls

## 3. Runtime Strategy Switching

**Context**: How to enable switching between rule-based and AI strategies without application restart?

**Options**:
- Configuration file reload
- Environment variable change
- Database configuration
- REST API endpoint to change strategy

**Decision**: Configuration property with Spring's built-in configuration refresh capabilities.

**Tradeoffs**:
- PRO: Simple implementation using Spring's @Value injection
- PRO: No external dependencies for configuration storage
- CON: Requires application restart for configuration changes (acceptable trade-off)
- CON: Manual refresh needed in enhanced implementations

## 4. LLM Failure Handling

**Context**: How to handle failures in AI recommendation generation?

**Options**:
- Fail silently and skip recommendation
- Return error to client
- Fallback to rule-based strategy
- Queue for retry later

**Decision**: Immediate fallback to rule-based strategy with comprehensive error logging.

**Tradeoffs**:
- PRO: System continues to function during AI outages
- PRO: Users still get recommendations (though less sophisticated)
- PRO: Preserves human approval workflow
- CON: May mask underlying AI issues
- CON: Rule-based might be suboptimal compared to AI

## 5. Asynchronous Recommendation Generation

**Context**: How to handle the recommendation generation process without blocking API responses?

**Options**:
- Synchronous processing (blocking)
- Spring @Async with CompletableFuture
- Message queue (RabbitMQ/Kafka)
- Reactive programming with WebFlux

**Decision**: Spring Events with @Async processing.

**Tradeoffs**:
- PRO: Leverages existing Spring capabilities
- PRO: Simple to implement and understand
- PRO: No additional infrastructure required
- CON: Limited scalability compared to message queues
- CON: In-memory event processing (no persistence)

## 6. Duplicate Suggestion Prevention

**Context**: How to prevent generation of duplicate pending suggestions for the same product and trigger condition?

**Options**:
- Check for existing pending suggestions before generation
- Database constraints to prevent duplicates
- In-memory caching of recent suggestion requests
- Allow duplicates and deduplicate during display

**Decision**: Check for existing pending suggestions before generation.

**Tradeoffs**:
- PRO: Prevents unnecessary processing and database bloat
- PRO: Maintains clean recommendation queue
- CON: Additional database query per event
- CON: Small window for race conditions (acceptable)

## 7. Future Extension Support

**Context**: How to design the system to accommodate future features like competitor pricing, automatic purchase orders, etc.?

**Options**:
- YAGNI - implement only what's needed now
- Flexible interfaces with extension points
- Plugin architecture
- Microservices from the start

**Decision**: Flexible domain model with interfaces and extension points.

**Tradeoffs**:
- PRO: Easy to add new features without major refactoring
- PRO: Maintains clean architecture principles
- CON: Slightly more complex initial design
- CON: Some upfront design overhead