# StockPulse - AI Inventory & Dynamic Pricing Engine

## Overview
StockPulse is an AI-powered inventory management and dynamic pricing recommendation system that helps e-commerce businesses optimize their inventory levels and pricing strategies.

## Features
- Real-time inventory tracking
- AI-powered pricing recommendations
- Automated reorder suggestions
- Human-in-the-loop approval workflow
- Comprehensive merchandising dashboard

## Technology Stack
- **Backend**: Java 17+, Spring Boot 3.x, Spring Data JPA, H2 Database
- **Frontend**: React 18 with Vite
- **AI Integration**: Gemini API
- **Architecture**: REST APIs, Spring Events, Async Processing

## Project Structure
```
StockPulse/
├── backend/     # Spring Boot application
├── frontend/    # React dashboard
├── README.md    # Project documentation
└── ADR.md       # Architecture Decision Records
```

## Getting Started

### Prerequisites
- Java 17 or higher
- Node.js 16 or higher
- Maven 3.8 or higher

### Backend Setup
1. Navigate to the backend directory:
   ```bash
   cd backend
   ```
2. Build the project:
   ```bash
   mvn clean install
   ```
3. Run the application:
   ```bash
   mvn spring-boot:run
   ```
4. The backend will be available at `http://localhost:8080`
5. H2 Console available at `http://localhost:8080/h2-console` (JDBC URL: jdbc:h2:mem:testdb)

### Frontend Setup
1. Navigate to the frontend directory:
   ```bash
   cd frontend
   ```
2. Install dependencies:
   ```bash
   npm install
   ```
3. Start the development server:
   ```bash
   npm run dev
   ```
4. The frontend will be available at `http://localhost:5173`

## API Endpoints

### Product Management
- `POST /api/products` - Create a new product
- `GET /api/products` - Get all products
- `GET /api/products?category=APPAREL&status=Active` - Filter products
- `GET /api/products/{id}` - Get product by ID
- `PATCH /api/products/{id}/stock` - Update product stock
- `POST /api/products/{id}/orders` - Simulate a product sale

### Suggestion Management
- `POST /api/products/{id}/suggest-pricing?triggerReason=MANUAL` - Generate pricing suggestion
- `POST /api/products/{id}/suggest-reorder?triggerReason=MANUAL` - Generate reorder suggestion
- `PATCH /api/pricing-suggestions/{id}` - Accept/reject pricing suggestion
- `PATCH /api/reorder-suggestions/{id}` - Accept/reject reorder suggestion
- `GET /api/pricing-suggestions/pending` - Get pending pricing suggestions
- `GET /api/reorder-suggestions/pending` - Get pending reorder suggestions

## Development Progress
### Project Setup
- [x] Create project structure
- [x] Create Spring Boot backend
- [x] Create React frontend
- [x] Configure database and CORS

### Domain and APIs
- [x] Create Product entity
- [x] Create InventorySnapshot entity
- [x] Create PricingSuggestion entity
- [x] Create ReorderSuggestion entity
- [x] Create repositories and services
- [x] Implement all required REST APIs

### Commerce Engine
- [x] Create commerce strategy interface
- [x] Implement rule-based pricing
- [x] Implement rule-based reorder
- [x] Implement AI-based pricing and reorder
- [x] Implement runtime strategy switching

### AI Integration
- [x] Configure LLM Gateway
- [x] Create inventory-low prompt
- [x] Create demand-spike prompt
- [x] Parse and validate AI responses
- [x] Implement rule-based fallback

### Agentic Loop
- [x] Implement inventory-low event
- [x] Implement demand-spike event
- [x] Implement asynchronous processing
- [x] Prevent duplicate pending suggestions
- [x] Verify human approval workflow

### Frontend
- [x] Create product inventory table
- [x] Display pricing suggestions
- [x] Display reorder suggestions
- [x] Add accept/reject buttons
- [x] Add trigger badges
- [x] Add simulate sale and refresh

### Final Submission
- [ ] Test complete workflows
- [ ] Write ADR.md
- [ ] Write README.md
- [ ] Push public GitHub repository
- [ ] Record 5-minute demo video