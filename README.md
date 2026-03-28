# Bookmark Manager API

[![gitcgr](https://gitcgr.com/badge/vanessazlh/bookmark-api.svg)](https://gitcgr.com/vanessazlh/bookmark-api)

A production-ready RESTful API for managing web bookmarks, built with **Spring Boot 3** and **Java 17**.

## Features

- **JWT Authentication** — Secure signup/login with stateless token-based auth
- **CRUD Bookmarks** — Create, read, update, and delete bookmarks with URLs, titles, and descriptions
- **Tag System** — Organize bookmarks with flexible many-to-many tagging
- **Search & Filter** — Full-text search across titles/descriptions, filter by tags
- **Pagination** — Paginated responses for all list endpoints
- **Input Validation** — Request validation with descriptive error messages
- **Global Exception Handling** — Consistent error response format
- **API Documentation** — Auto-generated OpenAPI/Swagger UI
- **Integration Tests** — Testcontainers with real PostgreSQL
- **Docker Compose** — One-command local development setup

## Tech Stack

| Layer | Technology |
|-------|-----------|
| Framework | Spring Boot 3.2 |
| Language | Java 17 |
| Database | PostgreSQL 16 |
| ORM | Spring Data JPA / Hibernate |
| Auth | Spring Security + JWT (jjwt) |
| Docs | SpringDoc OpenAPI (Swagger UI) |
| Testing | JUnit 5, Testcontainers |
| Containerization | Docker, Docker Compose |

## Architecture

```
┌─────────────┐     ┌──────────────┐     ┌──────────────┐     ┌────────────┐
│  Controller  │────▶│   Service    │────▶│  Repository  │────▶│ PostgreSQL │
│   (REST)     │     │  (Business)  │     │   (JPA)      │     │            │
└─────────────┘     └──────────────┘     └──────────────┘     └────────────┘
       │
       ▼
┌─────────────┐
│  Security   │
│ (JWT Filter)│
└─────────────┘
```

## Getting Started

### Prerequisites

- Java 17+
- Docker & Docker Compose
- Maven 3.8+

### Run with Docker Compose

```bash
# Clone the repo
git clone https://github.com/vanessazlh/bookmark-api.git
cd bookmark-api

# Start PostgreSQL + the app
docker compose up -d

# The API is now running at http://localhost:8080
# Swagger UI: http://localhost:8080/swagger-ui.html
```

### Run Locally (dev)

```bash
# Start only PostgreSQL
docker compose up -d postgres

# Run the app
./mvnw spring-boot:run
```

### Run Tests

```bash
./mvnw test
```

> Tests use Testcontainers — Docker must be running.

## API Endpoints

### Auth
| Method | Endpoint | Description |
|--------|----------|-------------|
| POST | `/api/auth/signup` | Register a new user |
| POST | `/api/auth/login` | Login and receive JWT |

### Bookmarks (requires JWT)
| Method | Endpoint | Description |
|--------|----------|-------------|
| GET | `/api/bookmarks` | List bookmarks (paginated) |
| GET | `/api/bookmarks/{id}` | Get a single bookmark |
| POST | `/api/bookmarks` | Create a bookmark |
| PUT | `/api/bookmarks/{id}` | Update a bookmark |
| DELETE | `/api/bookmarks/{id}` | Delete a bookmark |
| GET | `/api/bookmarks/search?q=keyword` | Search bookmarks |
| GET | `/api/bookmarks/tag/{tagName}` | Filter by tag |

### Tags (requires JWT)
| Method | Endpoint | Description |
|--------|----------|-------------|
| GET | `/api/tags` | List all user tags |

## Example Requests

```bash
# Sign up
curl -X POST http://localhost:8080/api/auth/signup \
  -H "Content-Type: application/json" \
  -d '{"username": "vanessa", "email": "vanessa@example.com", "password": "securePass123"}'

# Login
curl -X POST http://localhost:8080/api/auth/login \
  -H "Content-Type: application/json" \
  -d '{"username": "vanessa", "password": "securePass123"}'

# Create a bookmark (use the token from login)
curl -X POST http://localhost:8080/api/bookmarks \
  -H "Authorization: Bearer <YOUR_JWT_TOKEN>" \
  -H "Content-Type: application/json" \
  -d '{"url": "https://spring.io", "title": "Spring Framework", "description": "Official Spring site", "tags": ["java", "spring"]}'
```

## Project Structure

```
src/main/java/com/vanessa/bookmarkapi/
├── BookmarkApiApplication.java
├── config/           # OpenAPI, app config
├── controller/       # REST controllers
├── dto/              # Request/Response DTOs
├── entity/           # JPA entities
├── exception/        # Custom exceptions + global handler
├── repository/       # Spring Data JPA repositories
├── security/         # JWT filter, provider, SecurityConfig
└── service/          # Business logic
```
