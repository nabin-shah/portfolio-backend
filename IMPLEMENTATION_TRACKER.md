# Portfolio Backend — Implementation Tracker

> **Last Updated:** 2026-07-12 (T01:18)  
> This file tracks all implemented features, configurations, and changes across the backend. Updated after every implementation task.

---

## Project Setup

| Item | Status | Date |
|------|--------|------|
| Spring Boot 3.5.0 initialized (Maven, Java 17) | ✅ Done | 2026-07-11 |
| Dependencies: Web, JPA, Lombok, Validation, PostgreSQL Driver | ✅ Done | 2026-07-11 |
| Dependencies: Mail, Security, JJWT (api/impl/jackson 0.12.6) | ✅ Done | 2026-07-12 |
| PostgreSQL `application.properties` configured (localhost:5432, `portfolio_db`) | ✅ Done | 2026-07-11 |
| Hibernate `ddl-auto=update`, snake_case naming strategy, SQL logging | ✅ Done | 2026-07-11 |
| SMTP config (Gmail, env vars: `MAIL_USERNAME`, `MAIL_PASSWORD`) | ✅ Done | 2026-07-12 |
| JWT config (env var: `JWT_SECRET`, 24h expiration) | ✅ Done | 2026-07-12 |
| Admin seed config (env vars: `ADMIN_USERNAME`, `ADMIN_PASSWORD`) | ✅ Done | 2026-07-12 |
| `@EnableAsync` on main application class | ✅ Done | 2026-07-12 |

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
| `ContactMessageController.java` | `com.nabin.portfolio.contact` | Controller | `POST /api/contact` → `@Valid` body → 201 Created + async emails | ✅ Done |
| `GlobalExceptionHandler.java` | `com.nabin.portfolio.exception` | Exception | `@RestControllerAdvice` catching `MethodArgumentNotValidException` → 400 JSON with field errors | ✅ Done |

---

## Task 3: SMTP Email Notifications

**Objective:** Send async email alerts to admin and confirmation to visitors on contact form submission.

| File | Package | Type | Description | Status |
|------|---------|------|-------------|--------|
| `EmailService.java` | `com.nabin.portfolio.service` | Service | `@Async sendAdminAlert()` — alerts `mr.shahnabin@gmail.com` with sender info + DB ID. `@Async sendUserConfirmation()` — professional auto-reply to visitor. Both fire-and-forget with error logging. | ✅ Done |
| `ContactMessageController.java` | `com.nabin.portfolio.contact` | Controller | **Modified** — injects `EmailService`, triggers both emails after successful DB save | ✅ Done |
| `PortfolioApplication.java` | `com.nabin.portfolio` | Entry point | **Modified** — added `@EnableAsync` for async email execution | ✅ Done |

---

## Task 4: JWT Authentication & Spring Security

**Objective:** Implement stateless JWT auth with role-based access control using Spring Security 6.

### Admin Domain Layer

| File | Package | Type | Description | Status |
|------|---------|------|-------------|--------|
| `AdminUser.java` | `com.nabin.portfolio.admin` | Entity | Mapped to `admin_users` table. Fields: `id`, `username` (unique), `password` (BCrypt), `role` (default `ROLE_ADMIN`) | ✅ Done |
| `AdminUserRepository.java` | `com.nabin.portfolio.admin` | Repository | Extends `JpaRepository<AdminUser, Long>` + `findByUsername()` | ✅ Done |
| `AdminSeedConfig.java` | `com.nabin.portfolio.admin` | Config | `CommandLineRunner` — seeds default admin on first startup, BCrypt-hashes password, logs warning | ✅ Done |

### Security Infrastructure

| File | Package | Type | Description | Status |
|------|---------|------|-------------|--------|
| `JwtUtil.java` | `com.nabin.portfolio.security` | Utility | Generate, parse, validate JWT tokens. HMAC-SHA256, 24h expiration. | ✅ Done |
| `JwtAuthenticationFilter.java` | `com.nabin.portfolio.security` | Filter | `OncePerRequestFilter` — extracts Bearer token, validates, sets `SecurityContextHolder` | ✅ Done |
| `AdminUserDetailsService.java` | `com.nabin.portfolio.security` | Service | `UserDetailsService` — loads `AdminUser` from DB, converts to Spring Security `UserDetails` | ✅ Done |

### Security Configuration

| File | Package | Type | Description | Status |
|------|---------|------|-------------|--------|
| `SecurityConfig.java` | `com.nabin.portfolio.config` | Config | `@EnableWebSecurity` — CSRF disabled, stateless sessions, CORS (replaces old CorsConfig), JWT filter registration, authorization rules | ✅ Done |
| `CorsConfig.java` | `com.nabin.portfolio.config` | Config | **DELETED** — CORS moved into `SecurityConfig` to work correctly with Spring Security's filter chain | ✅ Removed |

### Auth Controller

| File | Package | Type | Description | Status |
|------|---------|------|-------------|--------|
| `AuthController.java` | `com.nabin.portfolio.auth` | Controller | `POST /api/auth/login` → validates credentials → returns `{ token, expiresIn }` or 401 | ✅ Done |
| `LoginRequest.java` | `com.nabin.portfolio.auth` | DTO | `@NotBlank username` + `@NotBlank password` | ✅ Done |
| `LoginResponse.java` | `com.nabin.portfolio.auth` | DTO | `String token` + `long expiresIn` | ✅ Done |

---

## Task 5: Admin Messages Endpoint & Auth Bugfix

**Objective:** Fix 403 on GET `/api/admin/messages` — the endpoint didn't exist. Also improved JWT filter diagnostics.

| File | Package | Type | Description | Status |
|------|---------|------|-------------|--------|
| `ContactMessageController.java` | `com.nabin.portfolio.contact` | Controller | **Modified** — added `GET /api/admin/messages` (admin-only), removed class-level `@RequestMapping` to support dual paths | ✅ Done |
| `ContactMessageService.java` | `com.nabin.portfolio.contact` | Service | **Modified** — added `getAllMessages()` | ✅ Done |
| `JwtAuthenticationFilter.java` | `com.nabin.portfolio.security` | Filter | **Modified** — improved logging: logs authorities on success, specific exception types on failure | ✅ Done |

---

## API Endpoints

| Method | Endpoint | Auth | Description | Status |
|--------|----------|------|-------------|--------|
| `GET` | `/api/projects` | Public | List all portfolio projects | ✅ Live |
| `GET` | `/api/certificates/**` | Public | (Future) List certificates | 🔜 Planned |
| `GET` | `/api/photos/**` | Public | (Future) List photos | 🔜 Planned |
| `POST` | `/api/contact` | Public | Submit contact form + trigger emails | ✅ Live |
| `POST` | `/api/auth/login` | Public | Admin login → JWT token | ✅ Live |
| `GET` | `/api/admin/messages` | `ROLE_ADMIN` | Retrieve all contact messages | ✅ Live |
| `DELETE` | `/api/admin/messages/{id}` | `ROLE_ADMIN` | Delete a contact message | ✅ Live |
| `GET` | `/api/photos` | Public | List all photos | ✅ Live |
| `POST` | `/api/admin/photos` | `ROLE_ADMIN` | Upload a photo (multipart/form-data) | ✅ Live |
| `DELETE` | `/api/admin/photos/{id}` | `ROLE_ADMIN` | Delete a photo | ✅ Live |
| `GET` | `/uploads/**` | Public | Serve static uploaded files | ✅ Live |
| `*` | All other endpoints | `ROLE_ADMIN` | Protected by JWT authentication | ✅ Enforced |

---

## Database Tables (auto-created by Hibernate)

| Table | Columns | Source Entity |
|-------|---------|---------------|
| `projects` | `id`, `title`, `description`, `tech_stack`, `github_url`, `live_url` | `Project.java` |
| `contact_messages` | `id`, `sender_name`, `sender_email`, `message_body`, `created_at` | `ContactMessage.java` |
| `admin_users` | `id`, `username`, `password`, `role` | `AdminUser.java` |

---

## Configuration Files

| File | Key Settings |
|------|-------------|
| `pom.xml` | Spring Boot 3.5.0, Java 17, deps: web, jpa, lombok, validation, postgresql, mail, security, jjwt |
| `application.properties` | PostgreSQL, SMTP (Gmail), JWT (HMAC-SHA256, 24h), admin seed (env vars), server port 8080 |

---

## Environment Variables Required

| Variable | Purpose | Default |
|----------|---------|---------|
| `MAIL_USERNAME` | Gmail address for SMTP | *(none — required)* |
| `MAIL_PASSWORD` | Gmail App Password | *(none — required)* |
| `JWT_SECRET` | HMAC-SHA256 signing key (min 32 chars) | `default-dev-secret-key...` |
| `ADMIN_USERNAME` | Seeded admin username | `admin` |
| `ADMIN_PASSWORD` | Seeded admin password | `***REMOVED***` |

---

## Architecture Notes

- **Package structure:** Feature-by-layer (`com.nabin.portfolio.<feature>`) per `PROJECT_SPEC.md`
- **DB naming:** `snake_case` columns via `@Column` + `CamelCaseToUnderscoresNamingStrategy`
- **Validation:** Bean Validation annotations on entities, `@Valid` on controller params
- **Error handling:** `@RestControllerAdvice` returns standardized JSON error envelopes
- **CORS:** Configured inside `SecurityConfig` via `CorsConfigurationSource` (not WebMvcConfigurer)
- **Auth:** Stateless JWT, CSRF disabled, sessions STATELESS, BCrypt password hashing
- **Email:** Async (`@Async` + `@EnableAsync`), fire-and-forget with error logging
- **DI pattern:** Constructor injection via Lombok `@RequiredArgsConstructor`

---

## Task 6: Photography Gallery & File Uploads

**Objective:** Implement image upload capabilities for the photography tab and expose public static file serving.

| File | Package | Type | Description | Status |
|------|---------|------|-------------|--------|
| `Photo.java` | `com.nabin.portfolio.photography` | Entity | Mapped to `photos` table. Fields: `id`, `title`, `cameraSettings`, `imageUrl`, `uploadedAt`. | ✅ Done |
| `PhotoRepository.java` | `com.nabin.portfolio.photography` | Repository | Extends `JpaRepository` with `findAllByOrderByUploadedAtDesc()` | ✅ Done |
| `PhotoController.java` | `com.nabin.portfolio.photography` | Controller | `GET /api/photos`, `POST /api/admin/photos`, `DELETE /api/admin/photos/{id}` | ✅ Done |
| `FileStorageService.java` | `com.nabin.portfolio.service` | Service | Saves multipart files to `/uploads/photos/` generating unique UUID filenames. | ✅ Done |
| `WebConfig.java` | `com.nabin.portfolio.config` | Config | `addResourceHandlers` exposes `file:uploads/` directory to `/uploads/**` URL path. | ✅ Done |

---

## Task 7: Dockerization & Orchestration

**Objective:** Containerize the full stack and use Docker Compose for zero-configuration deployments.

| File | Type | Description | Status |
|------|------|-------------|--------|
| `Dockerfile` (Backend) | Build script | Multi-stage build using `eclipse-temurin:17-jdk-alpine`. Resolves dependencies offline and packages jar. | ✅ Done |
| `docker-compose.yml` | Orchestrator | Defines `portfolio_db` (Postgres 16), `portfolio_backend`, and `portfolio_frontend` (Nginx). Bridges them via `portfolio-network`. Persists DB and `uploads` via volumes. | ✅ Done |
| `.env` | Environment | Externalized sensitive secrets (`DB_USER`, `DB_PASSWORD`, `MAIL_PASSWORD`, `JWT_SECRET`, etc) out of the codebase. | ✅ Done |
| `SecurityConfig.java` | Security | Allowed CORS origins mapped to `http://localhost` and `http://127.0.0.1` for Nginx reverse proxy compatibility. | ✅ Done |

---

## Pending / Not Yet Implemented

- [x] Database setup (PostgreSQL `portfolio_db` creation, password configuration)
- [x] Gmail App Password setup for SMTP
- [x] Frontend admin panel (login page, protected routes)
- [x] Certificate & Photo endpoints (currently future-proofed in security rules)
- [x] Production deployment configuration (Dockerized)
- [ ] Integration testing of all endpoints
- [ ] Project entity schema alignment with frontend (`bulletPoints`, `liveDemoUrl`)
