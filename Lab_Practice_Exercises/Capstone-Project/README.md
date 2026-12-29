# Capstone Project: Enterprise Student Management System

End-to-end Full Stack Microservices application covering Spring Boot, MySQL, Eureka, API Gateway, OpenFeign, Resilience4J, Apache Kafka, Spring Security + JWT RBAC, and React/Angular frontend.

## Structure
- `eureka-server/` – Discovery Server (`:8761`)
- `api-gateway/` – Spring Cloud Gateway (`:8080`)
- `student-service/` – Student Registration, JWT Security, OpenFeign, Resilience4J, Kafka Producer (`:8081`)
- `course-service/` – Course Management (`:8082`)
- `marks-service/` – Marks Management & Kafka Notification Consumer (`:8083`)
- `frontend/` – React Axios & Angular `HttpInterceptorFn` JWT interceptors
- `database/init_schemas.sql` – MySQL schemas for all 3 microservices
- `documentation/` – Architecture diagram & importable Postman collection

## Demonstration Checklist (12 Points)
1. [ ] Project introduction
2. [ ] Problem statement
3. [ ] Architecture diagram
4. [ ] Database design
5. [ ] Frontend application
6. [ ] Backend REST APIs
7. [ ] Microservices communication
8. [ ] JWT authentication & RBAC (`ADMIN`, `FACULTY`, `STUDENT`)
9. [ ] Kafka integration (`student-events` + notification consumer)
10. [ ] Circuit breaker (`CLOSED` -> `OPEN` -> `HALF_OPEN`)
11. [ ] GitHub repository
12. [ ] Testing and documentation
