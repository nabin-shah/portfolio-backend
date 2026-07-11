# Portfolio Backend — Implementation Tracker

> **Last Updated:** 2026-07-11  
> This file tracks all implemented features, configurations, and changes across the backend. Updated after every implementation task.

---

## Project Setup

| Item | Status | Date |
|------|--------|------|
| Spring Boot 3.5.0 initialized (Maven, Java 17) | ✅ Done | 2026-07-11 |
| Dependencies: Web, JPA, Lombok, Validation, PostgreSQL Driver | ✅ Done | 2026-07-11 |
| PostgreSQL `application.properties` configured (localhost:5432, `portfolio_db`) | ✅ Done | 2026-07-11 |
| Hibernate `ddl-auto=update`, snake_case naming strategy, SQL logging | ✅ Done | 2026-07-11 |

---

## Task 1: Domain & Data Access Layer

**Objective:** Create JPA entities, repositories, and service layer for Projects and Contact Messages.

| File | Package | Type | Description | Status |
|------|---------|------|-------------|--------|
| `Project.java` | `com.nabin.portfolio.project` | Entity | Mapped to `projects` table. Fields: `id`, `title`, `description` (TEXT), `techStack` (CSV string with List helpers), `githubUrl`, `liveUrl` | ✅ Done |
| `ProjectRepository.java` | `com.nabin.portfolio.project` | Repository | Extends `JpaRepository<Project, Long>` | ✅ Done |
| `ProjectService.java` | `com.nabin.portfolio.project` | Service | `getAllProjects()`, `saveProject()` | ✅ Done |
| `ContactMessage.java` | `com.nabin.portfolio.contact` | Entity | Mapped to `contact_messages` table. Fields: `id`, `senderName`, `senderEmail`, `messageBody` (TEXT), `createdAt` (auto-set via `@PrePersist`). Includes `@NotBlank` and `@Email` validation. | ✅ Done |
| `ContactMessageRepository.java` | `com.nabin.portfolio.contact` | Repository | Extends `JpaRepository<ContactMessage, Long>` | ✅ Done |

---

## Task 2: REST Controllers, CORS & Exception Handling

**Objective:** Expose REST endpoints, configure CORS for frontend dev server, and add global error handling.

| File | Package | Type | Description | Status |
|------|---------|------|-------------|--------|
| `ProjectController.java` | `com.nabin.portfolio.project` | Controller | `GET /api/projects` → 200 OK with all projects | ✅ Done |
| `ContactMessageService.java` | `com.nabin.portfolio.contact` | Service | `saveMessage()` — persists validated contact messages | ✅ Done |
| `ContactMessageController.java` | `com.nabin.portfolio.contact` | Controller | `POST /api/contact` → `@Valid` body → 201 Created | ✅ Done |
| `CorsConfig.java` | `com.nabin.portfolio.config` | Config | Allows `localhost:5173` & `127.0.0.1:5173`, methods: GET/POST/PUT/DELETE/OPTIONS | ✅ Done |
| `GlobalExceptionHandler.java` | `com.nabin.portfolio.exception` | Exception | `@RestControllerAdvice` catching `MethodArgumentNotValidException` → 400 JSON with field errors | ✅ Done |

---

## API Endpoints

| Method | Endpoint | Description | Status |
|--------|----------|-------------|--------|
| `GET` | `/api/projects` | List all portfolio projects | ✅ Live |
| `POST` | `/api/contact` | Submit a contact form message (validated) | ✅ Live |

---

## Database Tables (auto-created by Hibernate)

| Table | Columns | Source Entity |
|-------|---------|---------------|
| `projects` | `id`, `title`, `description`, `tech_stack`, `github_url`, `live_url` | `Project.java` |
| `contact_messages` | `id`, `sender_name`, `sender_email`, `message_body`, `created_at` | `ContactMessage.java` |

---

## Configuration Files

| File | Key Settings |
|------|-------------|
| `pom.xml` | Spring Boot 3.5.0, Java 17, dependencies: web, jpa, lombok, validation, postgresql |
| `application.properties` | PostgreSQL on `localhost:5432/portfolio_db`, `ddl-auto=update`, snake_case naming, SQL logging, server port 8080 |

---

## Architecture Notes

- **Package structure:** Feature-by-layer (`com.nabin.portfolio.<feature>`) per `PROJECT_SPEC.md`
- **DB naming:** `snake_case` columns via `@Column` + `CamelCaseToUnderscoresNamingStrategy`
- **Validation:** Bean Validation annotations on entities, `@Valid` on controller params
- **Error handling:** `@RestControllerAdvice` returns standardized JSON error envelopes
- **CORS:** Global config via `WebMvcConfigurer`, not per-controller `@CrossOrigin`
- **DI pattern:** Constructor injection via Lombok `@RequiredArgsConstructor`

---

## Pending / Not Yet Implemented

- [ ] Database setup (PostgreSQL `portfolio_db` creation, password configuration)
- [ ] Integration testing of endpoints
- [ ] Additional endpoints (e.g., `POST /api/projects` for admin use)
- [ ] Frontend (React + Vite)
- [ ] Production deployment configuration
