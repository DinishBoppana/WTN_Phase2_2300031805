# University Placement Management System

An enterprise-grade, microservices-based **University Placement Management System** built with **Java 21**, **Spring Boot 3.3.5**, **Spring Cloud 2023.0.3** (Eureka Service Discovery + API Gateway), **Apache Kafka**, **MySQL 8**, **Docker Compose**, and a **React + TypeScript + Vite** frontend.

---

## Architecture Overview

| Service | Port | Database Schema | Responsibility |
| --- | --- | --- | --- |
| `service-discovery` | `8761` | — | Netflix Eureka Service Registry & Discovery |
| `api-gateway` | `8080` | — | Single API entry point, JWT enforcement, CORS, correlation IDs, dynamic routing |
| `auth-service` | `8081` | `upms_auth` | Registration, login/logout, BCrypt hashing, JWT access + refresh tokens, RBAC, auth audit logs |
| `user-service` | `8082` | `upms_users` | User directory, roles, departments, academic cycle config, central audit logs |
| `student-service` | `8083` | `upms_students` | Student profiles, semester SGPA records, auto-CGPA calculation, secure resume upload/download |
| `company-service` | `8084` | `upms_companies` | Company registration, recruiter details, Placement Officer approval workflow |
| `placement-service` | `8085` | `upms_placements` | Placement drives, job roles, packages, aptitude/technical test results, interview scheduling & outcomes |
| `eligibility-service` | `8086` | `upms_eligibility` | Configurable eligibility rules (CGPA, depts, batch, backlogs, 10th/12th %), live evaluation with reasons |
| `application-service` | `8087` | `upms_applications` | Student applications, duplicate prevention, withdrawal rules, status progression & audit timeline |
| `notification-service` | `8088` | `upms_notifications` | In-app notifications, Kafka event consumption, idempotent deduplication, read status tracking |
| `core-business-service` | `8089` | `upms_core` | Cross-service orchestration (eligibility-gated apply workflow) & live aggregated analytics |
| `booking-service` | `8090` | `upms_bookings` | Interview-slot availability, optimistic locking against double booking, reservations & cancellations |
| `payment-service` | `8091` | `upms_payments` | Optional zero-fee / sandbox fee transactions (`SANDBOX` mode only) |
| `frontend` | `5173` (dev) / `3000` (Docker) | — | React 18 + TypeScript + Vite role-based enterprise portal |

---

## Functional Modules

1. **Student Registration & Profile Management** (`/profile`, `/students`)
2. **Academic Details & CGPA Management** (`/profile` — auto-calculated weighted CGPA)
3. **Company Registration & Verification** (`/companies`)
4. **Placement Drive Creation & Publishing** (`/drives`)
5. **Eligibility Criteria Configuration & Evaluation** (`/drives` modal + `eligibility-service`)
6. **Student Application & Status Tracking** (`/applications` with timeline modal)
7. **Aptitude & Technical Test Results** (`/assessments`)
8. **Interview Scheduling, Slot Booking & Selection Results** (`/assessments`)
9. **Placement Analytics Dashboard** (`/dashboard` — Recharts backed by live DB metrics)

---

## Apache Kafka Event Topics

- `user-registered`
- `student-profile-updated`
- `company-approved`
- `placement-drive-published`
- `eligibility-evaluated`
- `application-submitted`
- `application-status-updated`
- `interview-scheduled`
- `student-selected`
- `student-rejected`
- `notification-requested`

---

## Seeded Development Accounts

| Role | Email | Password |
| --- | --- | --- |
| `ADMIN` | `admin@upms.edu` | `Admin@1234` |
| `PLACEMENT_OFFICER` | `officer@upms.edu` | `Officer@1234` |
| `RECRUITER` | `recruiter@techcorp.com` | `Recruiter@1234` |
| `RECRUITER` | `recruiter@cloudscale.io` | `Recruiter@1234` |
| `STUDENT` | `aarav.sharma@upms.edu` | `Student@1234` |
| `STUDENT` | `priya.patel@upms.edu` | `Student@1234` |
| `STUDENT` | `karthik.reddy@upms.edu` | `Student@1234` |
| `STUDENT` | `diya.menon@upms.edu` | `Student@1234` |

> Disable automatic seeding in production by setting `SEED_ENABLED=false` and providing a strong `JWT_SECRET` environment variable.

---

## Quick Start

### 1. Build Backend Services
```powershell
cd backend
mvn clean package -DskipTests
```

### 2. Run Everything with Docker Compose
```powershell
copy .env.example .env
docker compose up --build -d
```

- **Frontend Portal**: `http://localhost:3000`
- **API Gateway**: `http://localhost:8080/api/v1`
- **Eureka Dashboard**: `http://localhost:8761`

### 3. Local Development Mode (Frontend)
```powershell
cd frontend
npm install
npm run dev
```
Open `http://localhost:5173`. Vite proxies `/api` to `http://localhost:8080`.

### 4. Run Automated Tests
```powershell
cd backend
mvn test
```

See [documentation/ARCHITECTURE.md](documentation/ARCHITECTURE.md) for sequence diagrams, database ownership, and troubleshooting.
