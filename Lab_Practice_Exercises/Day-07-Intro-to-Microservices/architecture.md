# Monolithic Architecture & Microservices Comparison

```mermaid
flowchart TB
    Client["Client (Browser / Postman / Mobile)"]
    subgraph Monolith["Single Spring Boot Application (Port 8080)"]
        SC["Student Module"]
        CC["Course Module"]
        MC["Marks Module"]
        DC["Department Module"]
        SC --> DC
        SC --> CC
        CC --> DC
        MC --> SC
        MC --> CC
    end
    DB[("Single Shared MySQL DB: studentdb")]
    Client -->|HTTP/REST| Monolith
    Monolith -->|JDBC / JPA| DB
```

| Aspect | Monolith | Microservices |
|--------|----------|---------------|
| Deployment | Single JAR/WAR | Independent services |
| Database | Shared schema | Database-per-service |
| Scalability | Whole app | Per-service scaling |
| Fault Isolation | Low | High (Circuit Breaker) |
