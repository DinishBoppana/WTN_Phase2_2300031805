# University Placement Management System — Architecture & Operations

## Request Flow

```mermaid
flowchart LR
    UI["React + TS Frontend (5173 / 3000)"] --> GW["Spring Cloud API Gateway (8080)"]
    GW --> EUREKA["Eureka Service Discovery (8761)"]
    GW --> AUTH["auth-service (8081)"]
    GW --> USER["user-service (8082)"]
    GW --> STU["student-service (8083)"]
    GW --> COMP["company-service (8084)"]
    GW --> PLC["placement-service (8085)"]
    GW --> ELIG["eligibility-service (8086)"]
    GW --> APP["application-service (8087)"]
    GW --> NOTIF["notification-service (8088)"]
    GW --> CORE["core-business-service (8089)"]
    GW --> BOOK["booking-service (8090)"]
    GW --> PAY["payment-service (8091)"]

    CORE --> STU
    CORE --> COMP
    CORE --> PLC
    CORE --> ELIG
    CORE --> APP

    AUTH --> KAFKA["Apache Kafka (9092)"]
    COMP --> KAFKA
    PLC --> KAFKA
    ELIG --> KAFKA
    APP --> KAFKA
    STU --> KAFKA
    KAFKA --> NOTIF
    KAFKA --> USER
    KAFKA --> STU
```

## Security Model

- Passwords hashed using `BCryptPasswordEncoder(12)`.
- Stateless JWT authentication signed with HMAC-SHA256 (`jjwt 0.12.6`).
- Access tokens carry `userId`, `sub` (email), `fullName`, `role`, and `type=access`.
- Refresh tokens carry `type=refresh` and are persisted in `upms_auth.refresh_tokens` with revocation on logout, password change, rotation, or account deactivation.
- API Gateway validates JWTs and forwards `X-Correlation-Id`, `X-User-Id`, `X-User-Email`, and `X-User-Role`.
- Every downstream microservice enforces its own `SecurityFilterChain` and `@PreAuthorize` RBAC annotations independently (defense-in-depth).

## Database Isolation

Each microservice owns a dedicated MySQL schema initialized by `infrastructure/mysql/init-databases.sql`:
`upms_auth`, `upms_users`, `upms_students`, `upms_companies`, `upms_placements`, `upms_eligibility`, `upms_applications`, `upms_notifications`, `upms_core`, `upms_bookings`, `upms_payments`.

## Troubleshooting

- **Maven / Java version**: Ensure `JAVA_HOME` points to JDK 21.
- **Kafka unreachable locally**: Services log a warning and continue serving synchronous REST requests cleanly without crashing.
- **Resume uploads**: Stored on disk under `RESUMES_DIR` (default `./uploads/resumes`) with extension whitelist (`.pdf`, `.doc`, `.docx`), 5 MB max size, and path-traversal protection.
- **MySQL credentials**: Override via `DB_URL`, `DB_USERNAME`, and `DB_PASSWORD` environment variables.
