# Capstone System Architecture

```mermaid
flowchart TB
    User["Users (Admin / Faculty / Student)"] --> FE["Frontend (React or Angular SPA)"]
    FE -->|"HTTPS + Bearer JWT"| GW["API Gateway (:8080)"]
    GW --> SS["Student Service (:8081)"]
    GW --> CS["Course Service (:8082)"]
    GW --> MS["Marks Service (:8083)"]
    SS -.->|Register| EUR["Eureka Server (:8761)"]
    CS -.->|Register| EUR
    MS -.->|Register| EUR
    GW -.->|Discover| EUR
    SS -->|"OpenFeign + Resilience4J CB"| CS
    SS -->|"Publish: student-events"| K["Apache Kafka (:9092)"]
    K -->|"Consume"| MS
    K -->|"Consume"| NOTIF["Notification Consumer"]
    SS --> DB1[("student_svc_db")]
    CS --> DB2[("course_svc_db")]
    MS --> DB3[("marks_svc_db")]
```
