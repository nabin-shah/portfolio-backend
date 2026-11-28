# Portfolio Backend

REST API behind my personal portfolio website. It serves projects and a photography gallery, handles the contact form with email notifications, and runs a JWT-secured admin area for managing messages and photos.

**🌐 Live site: [shahji.tech](https://shahji.tech)**

Built with **Java 17 · Spring Boot 3.5 · PostgreSQL · Docker**, and self-hosted on a Linux home server. The React frontend lives in a separate repository, [`portfolio-frontend`](https://github.com/nabin-shah/portfolio-frontend).

## Features

- **Projects API**: public list of portfolio projects stored in PostgreSQL
- **Contact form**: validated submissions are saved to the database, then an alert goes to the admin and a confirmation to the sender (sent asynchronously, so the request never waits on SMTP)
- **Admin authentication**: stateless JWT login with BCrypt-hashed credentials; an admin user is seeded on first start
- **Message inbox**: the admin can list, delete and reply to contact messages by email
- **Photography CMS**: multipart photo upload (up to 80 MB), public gallery listing, and deletion that also removes the file from disk
- **Consistent validation errors**: field-level messages returned as JSON

## Tech stack

| Area | Technology |
|---|---|
| Language / framework | Java 17, Spring Boot 3.5 (Web, Data JPA, Validation, Security, Mail) |
| Database | PostgreSQL 16 (Hibernate, snake_case naming) |
| Auth | Spring Security, JWT (jjwt 0.12), BCrypt |
| Email | Spring Mail over SMTP (any provider) |
| Build | Maven (wrapper included), Lombok |
| Deployment | Docker, Docker Compose, Nginx reverse proxy (frontend container) |

## API

Base path: `/api`. Admin endpoints need the header `Authorization: Bearer <token>`.

| Method | Endpoint | Access | Description |
|---|---|---|---|
| `GET` | `/api/projects` | Public | List all projects |
| `GET` | `/api/photos` | Public | List gallery photos, newest first |
| `GET` | `/uploads/photos/{file}` | Public | Serve an uploaded image |
| `POST` | `/api/contact` | Public | Submit a contact message → `201` |
| `POST` | `/api/auth/login` | Public | Log in → `{ "token", "expiresIn" }` |
| `GET` | `/api/admin/messages` | Admin | List contact messages |
| `DELETE` | `/api/admin/messages/{id}` | Admin | Delete a message → `204` |
| `POST` | `/api/admin/messages/{id}/reply` | Admin | Email a reply to the sender |
| `POST` | `/api/admin/photos` | Admin | Upload a photo (`multipart/form-data`: `file`, `title`, `cameraSettings`) → `201` |
| `DELETE` | `/api/admin/photos/{id}` | Admin | Delete a photo and its file → `204` |

<details>
<summary>Example requests</summary>

```bash
# Contact form
curl -X POST http://localhost:8080/api/contact \
  -H 'Content-Type: application/json' \
  -d '{"senderName":"Jane Doe","senderEmail":"jane@example.com","messageBody":"Hello!"}'

# Login, then call an admin endpoint
TOKEN=$(curl -s -X POST http://localhost:8080/api/auth/login \
  -H 'Content-Type: application/json' \
  -d '{"username":"admin","password":"<your password>"}' | jq -r .token)

curl http://localhost:8080/api/admin/messages -H "Authorization: Bearer $TOKEN"
```

A validation error looks like this:

```json
{
  "status": 400,
  "error": "Validation Failed",
  "errors": { "senderEmail": "Sender email must be a valid email address" },
  "timestamp": "2026-11-28T17:43:28"
}
```
</details>

## Configuration

All secrets come from environment variables, and nothing sensitive is committed. Copy the template and fill it in:

```bash
cp .env.example .env
```

| Variable | Purpose |
|---|---|
| `DB_USER`, `DB_PASSWORD` | PostgreSQL credentials |
| `MAIL_HOST`, `MAIL_PORT` | SMTP server (defaults: `smtp.gmail.com`, `587`) |
| `MAIL_USERNAME`, `MAIL_PASSWORD` | SMTP login (for Gmail, use an App Password) |
| `MAIL_FROM` | Sender address for outgoing email |
| `ADMIN_USERNAME`, `ADMIN_PASSWORD` | Admin account created on the **first** start only |
| `JWT_SECRET` | Signing key for tokens, at least 32 random characters |
| `UPLOADS_DIR` | Host folder for uploaded photos (default `/srv/portfolio/uploads`) |

> The admin user is only seeded when the `admin_users` table is empty. Changing `ADMIN_PASSWORD` later does not update an existing account. To change it, follow the steps below.

### Changing the admin password

Passwords are stored as BCrypt hashes, so you change one by writing a new hash into the database. The password is typed at a hidden prompt and never appears on screen, in shell history, or in a file.

```bash
# 1. Generate a BCrypt hash (prompts for the new password twice)
docker run --rm -it httpd:alpine htpasswd -nBC 12 admin \
  | cut -d: -f2 | sed 's/^\$2y\$/$2a$/' | tr -d '\r\n' > /tmp/admin.hash

# 2. Store it (should print UPDATE 1), then delete the temporary file
docker exec -i portfolio_db psql -U "${DB_USER:-postgres}" -d portfolio_db \
  -v hash="$(cat /tmp/admin.hash)" \
  -c "UPDATE admin_users SET password = :'hash' WHERE username = 'admin';"
rm /tmp/admin.hash
```

- No restart is needed, because the next login uses the new password.
- Also update `ADMIN_PASSWORD` in `.env`, so a rebuilt database is seeded with the same password.
- Existing login tokens stay valid until they expire (24 h). To sign out every session immediately, change `JWT_SECRET` and run `docker compose up -d backend`.
- Replace `admin` in both commands if your admin username is different.

## Running locally

**Prerequisites:** JDK 17+ and a PostgreSQL server with a database named `portfolio_db`.

```bash
# Spring Boot does not read .env files by itself, so export the variables first
set -a; source .env; set +a

./mvnw spring-boot:run
```

The API starts on `http://localhost:8080`. By default it connects to `localhost:5432` as `postgres`/`postgres`. Override this with `SPRING_DATASOURCE_USERNAME` / `SPRING_DATASOURCE_PASSWORD` / `SPRING_DATASOURCE_URL`. Tables are created automatically (`ddl-auto=update`).

For frontend development, run the frontend's Vite dev server. It proxies `/api` and `/uploads` to port 8080.

## Deployment (Docker Compose)

`docker-compose.yml` runs the whole stack: PostgreSQL, this API, and the frontend served by Nginx. It expects the frontend repository to be checked out next to this one:

```
parent-folder/
├── portfolio-backend/     ← run docker compose here
└── portfolio-frontend/
```

```bash
cp .env.example .env        # then fill in real values
docker compose up -d --build
```

- The site is served on port **80**. Nginx forwards `/api/` and `/uploads/` to the backend, so no CORS setup is needed in production.
- PostgreSQL is reachable only inside the Docker network; its port is not published.
- **Data lives outside the code:** the database is in the named volume `portfolio-backend_db-data`, and uploaded photos are in `UPLOADS_DIR` on the host. You can delete or replace the project folder and redeploy without losing either.
- ⚠️ `docker compose down -v` deletes the database volume. Use plain `docker compose down`.

## Project structure

```
src/main/java/com/nabin/portfolio/
├── auth/          Login endpoint and DTOs
├── config/        Security (JWT filter chain, CORS) and static /uploads mapping
├── contact/       Contact messages: entity, service, public + admin endpoints
├── exception/     Global validation error handling
├── photography/   Photo entity, repository, gallery + upload endpoints
├── project/       Project entity, service, endpoint
├── security/      JWT utilities, auth filter, user details service
└── service/       Email sending and file storage
```

## License

This is a personal project. You're welcome to read it and learn from it; please ask before reusing substantial parts.
