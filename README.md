<div align="center">

<h1>💳 FinTrack</h1>
<p><strong>Production-Grade Personal Finance Tracker — Microservice SaaS Boilerplate</strong></p>

[![Java](https://img.shields.io/badge/Java-21-ED8B00?style=flat-square&logo=openjdk&logoColor=white)](https://openjdk.org/projects/jdk/21/)
[![Spring Boot](https://img.shields.io/badge/Spring_Boot-3.x-6DB33F?style=flat-square&logo=spring-boot&logoColor=white)](https://spring.io/projects/spring-boot)
[![Angular](https://img.shields.io/badge/Angular-17+-DD0031?style=flat-square&logo=angular&logoColor=white)](https://angular.io/)
[![Kafka](https://img.shields.io/badge/Apache_Kafka-Event_Broker-231F20?style=flat-square&logo=apache-kafka)](https://kafka.apache.org/)
[![Keycloak](https://img.shields.io/badge/Keycloak-IAM-4D4D4D?style=flat-square&logo=keycloak)](https://www.keycloak.org/)
[![Docker](https://img.shields.io/badge/Docker-Compose-2496ED?style=flat-square&logo=docker&logoColor=white)](https://docs.docker.com/compose/)
[![License: MIT](https://img.shields.io/badge/License-MIT-yellow?style=flat-square)](LICENSE)

<br/>

<p>
  A fully containerised, event-driven microservices platform built to demonstrate<br/>
  production patterns: JWT-secured API Gateway, Kafka async messaging, Keycloak IAM,<br/>
  and automated CI/CD — all deployable on <strong>free-tier cloud infrastructure</strong>.
</p>

</div>

---

## Table of Contents

- [Overview](#overview)
- [Architecture](#architecture)
- [Services](#services)
- [Tech Stack](#tech-stack)
- [Quick Start (Docker Compose)](#quick-start-docker-compose)
- [Environment Variables](#environment-variables)
- [API Reference](#api-reference)
- [Kafka Topics](#kafka-topics)
- [CI/CD](#cicd)
- [Deployment (Free Tier)](#deployment-free-tier)
- [Project Structure](#project-structure)
- [Contributing](#contributing)
- [License](#license)

---

## Overview

FinTrack is a **portfolio/boilerplate project** that demonstrates how to build a real-world microservice platform. The business domain (personal finance tracking) is intentionally simple so that the **architectural quality** remains the focus:

| Goal | How |
|------|-----|
| Centralised auth | Keycloak (JWT/OIDC, RBAC) |
| API Gateway | Spring Cloud Gateway + JWT enforcement |
| Service discovery | Netflix Eureka |
| Async events | Apache Kafka (2 topics) |
| Persistent storage | PostgreSQL (JPA + Flyway) & MongoDB |
| Local dev | Single `docker compose up` |
| Cloud deploy | Free-tier (Railway / Render / Supabase / Vercel) |
| CI/CD | GitHub Actions — one workflow per service |

---

## Architecture

```
                        ┌─────────────────────┐
                        │   Angular Frontend   │
                        │     (port 4200)      │
                        └──────────┬──────────┘
                                   │ HTTPS / HTTP
                                   ▼
                        ┌─────────────────────┐
                        │     API Gateway      │   ← Spring Cloud Gateway
                        │      (port 8080)     │   ← validates JWT via Keycloak
                        └──────┬───────┬───────┘
                               │       │
               ┌───────────────┘       └──────────────────┐
               ▼                                           ▼
  ┌────────────────────┐               ┌────────────────────────────┐
  │   user-service     │               │   transaction-service      │
  │     (port 8081)    │               │       (port 8082)          │
  │   PostgreSQL       │               │   PostgreSQL  │  Kafka ──► │
  └────────────────────┘               └───────────────┼────────────┘
                                                        │ transaction.created
               ┌────────────────────────────────────────┘
               ▼
  ┌────────────────────┐
  │   budget-service   │   ◄── consumes transaction.created
  │     (port 8083)    │   ──► publishes budget.alert
  │   PostgreSQL       │
  └────────────────────┘
               │ budget.alert
               ▼
  ┌────────────────────────┐
  │  notification-service  │   ◄── consumes budget.alert
  │      (port 8084)       │
  │       MongoDB          │
  └────────────────────────┘

  ┌────────────────────┐       ┌─────────────────────┐
  │   Keycloak :8180   │       │   Eureka Server      │
  │    (IAM / Auth)    │       │      :8761           │
  └────────────────────┘       └─────────────────────┘
```

---

## Services

| Service | Port | DB | Role |
|---------|------|----|------|
| `eureka-server` | 8761 | — | Service registry (Netflix Eureka) |
| `api-gateway` | 8080 | — | JWT validation + routing |
| `user-service` | 8081 | PostgreSQL | User profile management |
| `transaction-service` | 8082 | PostgreSQL | CRUD transactions + Kafka producer |
| `budget-service` | 8083 | PostgreSQL | Budget rules + Kafka consumer/producer |
| `notification-service` | 8084 | MongoDB | Budget alerts + notification log |
| `frontend` | 4200 | — | Angular SPA with Keycloak-js |

---

## Tech Stack

### Backend
- **Java 21** + **Spring Boot 3.x**
- **Spring Cloud Gateway** — API Gateway with JWT enforcement
- **Spring Cloud Netflix Eureka** — Service Discovery
- **Spring Security** (OAuth2 Resource Server)
- **Spring Data JPA** + **Flyway** — relational persistence & migrations
- **Spring Data MongoDB** — document persistence
- **Apache Kafka** — async event streaming

### Frontend
- **Angular 17+** (standalone components)
- **Angular Material** — UI component library
- **Keycloak-js** — browser-side auth

### Infrastructure
- **Keycloak 24** — Identity Provider (JWT, OIDC, RBAC)
- **PostgreSQL 16** — relational database
- **MongoDB 7** — document store
- **Apache Kafka + Zookeeper** — event broker
- **Docker + Docker Compose** — local orchestration

### DevOps
- **GitHub Actions** — CI/CD (one workflow per service)
- **Docker Hub** — image registry
- **Railway / Render** — cloud hosting (free tier)
- **Supabase** — managed PostgreSQL (free tier)
- **MongoDB Atlas** — managed MongoDB (free tier)
- **Vercel** — Angular frontend hosting (free tier)

---

## Quick Start (Docker Compose)

### Prerequisites

- [Docker Desktop](https://www.docker.com/products/docker-desktop/) ≥ 24
- `docker compose` v2 (bundled with Docker Desktop)

### 1. Clone the repository

```bash
git clone https://github.com/elyesbensaid1919-cyber/fintrack.git
cd fintrack
```

### 2. Start the full stack

```bash
docker compose up --build
```

> First run takes ~3–5 min — Maven downloads dependencies and Docker pulls base images.

### 3. Access the services

| Service | URL |
|---------|-----|
| Angular Frontend | http://localhost:4200 |
| API Gateway | http://localhost:8080 |
| Keycloak Admin | http://localhost:8180 (admin / admin) |
| Eureka Dashboard | http://localhost:8761 |
| Kafka (external) | localhost:9092 |

### 4. Default Keycloak credentials

| Field | Value |
|-------|-------|
| Realm | `fintrack` |
| Test user | `user@fintrack.dev` / `password` |
| Admin console | http://localhost:8180 (`admin` / `admin`) |

### Tear down

```bash
docker compose down -v   # -v removes named volumes (DB data)
```

### Makefile shortcuts

```bash
make up        # docker compose up --build -d
make down      # docker compose down
make logs      # docker compose logs -f
make ps        # docker compose ps
```

---

## Environment Variables

Each service follows [12-factor](https://12factor.net/) config: environment variables override `application.yml` values. For local development, Docker Compose injects them directly. For cloud deployment, set them in your hosting dashboard.

| Variable | Example | Description |
|----------|---------|-------------|
| `SPRING_DATASOURCE_URL` | `jdbc:postgresql://host:5432/db` | PostgreSQL JDBC URL |
| `SPRING_DATASOURCE_USERNAME` | `fintrack` | DB username |
| `SPRING_DATASOURCE_PASSWORD` | `secret` | DB password |
| `SPRING_KAFKA_BOOTSTRAPSERVERS` | `kafka:29092` | Kafka bootstrap address |
| `SPRING_SECURITY_OAUTH2_RESOURCESERVER_JWT_ISSUERURI` | `https://keycloak/realms/fintrack` | Keycloak issuer URI |
| `EUREKA_CLIENT_SERVICEURL_DEFAULTZONE` | `http://eureka:8761/eureka/` | Eureka registry URL |
| `SPRING_DATA_MONGODB_URI` | `mongodb://user:pass@host/db` | MongoDB connection URI |

> **Never commit secrets.** Use `.env` files locally (already gitignored) and your hosting provider's secret management for production.

---

## API Reference

All routes go through the API Gateway at `http://localhost:8080`. Every endpoint requires a valid Bearer JWT.

```
Authorization: Bearer <access_token>
```

### User Service — `/api/v1/users`

| Method | Path | Description |
|--------|------|-------------|
| `GET` | `/api/v1/users/me` | Get current user profile |
| `PUT` | `/api/v1/users/me` | Update current user profile |

### Transaction Service — `/api/v1/transactions`

| Method | Path | Description |
|--------|------|-------------|
| `GET` | `/api/v1/transactions` | List user's transactions |
| `POST` | `/api/v1/transactions` | Create a transaction |
| `PUT` | `/api/v1/transactions/{id}` | Update a transaction |
| `DELETE` | `/api/v1/transactions/{id}` | Delete a transaction |

### Budget Service — `/api/v1/budgets`

| Method | Path | Description |
|--------|------|-------------|
| `GET` | `/api/v1/budgets` | List user's budgets |
| `POST` | `/api/v1/budgets` | Create a budget rule |
| `PUT` | `/api/v1/budgets/{id}` | Update a budget rule |
| `DELETE` | `/api/v1/budgets/{id}` | Delete a budget rule |

### Notification Service — `/api/v1/notifications`

| Method | Path | Description |
|--------|------|-------------|
| `GET` | `/api/v1/notifications` | List user's budget alerts |

> User ID is always extracted from the JWT — it is never accepted in the request body.

---

## Kafka Topics

| Topic | Producer | Consumer | Payload |
|-------|----------|----------|---------|
| `transaction.created` | `transaction-service` | `budget-service` | `{ userId, category, amount, date }` |
| `budget.alert` | `budget-service` | `notification-service` | `{ userId, category, budgetLimit, spent }` |

All messages use **JSON serialization**.

---

## CI/CD

GitHub Actions runs a pipeline for each service, triggered only when its directory changes:

```
push to main
  └─ paths: ['user-service/**']
       ├── Set up JDK 21
       ├── mvn clean verify
       ├── Docker build & push → Docker Hub
       └── Deploy hook → Railway / Render
```

Workflow files live in [`.github/workflows/`](.github/workflows/).

### Required GitHub Secrets

| Secret | Description |
|--------|-------------|
| `DOCKERHUB_USERNAME` | Docker Hub username |
| `DOCKERHUB_TOKEN` | Docker Hub access token |
| `DEPLOY_HOOK_USER_SERVICE` | Render/Railway deploy webhook |
| `DEPLOY_HOOK_TRANSACTION_SERVICE` | Render/Railway deploy webhook |
| `DEPLOY_HOOK_BUDGET_SERVICE` | Render/Railway deploy webhook |
| `DEPLOY_HOOK_NOTIFICATION_SERVICE` | Render/Railway deploy webhook |
| `DEPLOY_HOOK_API_GATEWAY` | Render/Railway deploy webhook |

---

## Deployment (Free Tier)

| Component | Platform | Notes |
|-----------|----------|-------|
| PostgreSQL | [Supabase](https://supabase.com) | Free 500MB — one project per service or shared |
| MongoDB | [MongoDB Atlas](https://www.mongodb.com/atlas) | Free 512MB M0 cluster |
| Keycloak | [Railway](https://railway.app) | Free $5/month credit |
| Microservices | Railway / [Render](https://render.com) | Free tier with cold starts |
| Frontend | [Vercel](https://vercel.com) | Free tier — Angular static build |
| Images | [Docker Hub](https://hub.docker.com) | Free public repositories |

---

## Project Structure

```
fintrack/
├── .github/
│   └── workflows/           # CI/CD — one file per service
├── api-gateway/             # Spring Cloud Gateway (JWT + routing)
├── eureka-server/           # Netflix Eureka (service discovery)
├── user-service/            # User profile CRUD (PostgreSQL)
├── transaction-service/     # Transaction CRUD + Kafka producer
├── budget-service/          # Budget rules + Kafka consumer/producer
├── notification-service/    # Alerts log + Kafka consumer (MongoDB)
├── frontend/                # Angular 17+ SPA
├── keycloak/
│   └── realms/
│       └── fintrack-realm.json   # Realm export — auto-imported on startup
├── postgres-init/
│   └── init-dbs.sql         # Creates one DB per service on first boot
├── docker-compose.yml       # Full-stack local orchestration
├── Makefile                 # Convenience shortcuts
└── README.md
```

Each Java service follows this layout:

```
<service>/
├── Dockerfile               # Multi-stage Maven → JRE build
├── .dockerignore
├── pom.xml
└── src/
    └── main/
        ├── java/dev/fintrack/<service>/
        │   ├── config/
        │   ├── controller/
        │   ├── dto/         # Java records
        │   ├── entity/
        │   ├── repository/
        │   └── service/
        └── resources/
            ├── application.yml          # default + docker profile
            └── db/migration/            # Flyway migrations (V1__*.sql)
```

---

## Contributing

1. Fork the repository
2. Create a feature branch: `git checkout -b feat/my-feature`
3. Commit using conventional commits: `git commit -m "feat(user): add avatar upload endpoint"`
4. Push and open a pull request

---

## License

This project is licensed under the [MIT License](LICENSE).

---

<div align="center">
  <sub>Built with ❤️ as a production-grade portfolio project by <a href="https://github.com/elyesbensaid1919-cyber">Elyes Bensaid</a></sub>
</div>
