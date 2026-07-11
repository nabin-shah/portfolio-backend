# Full-Stack Portfolio Master Specification

## 1. Project Overview
We are building a decoupled, professional full-stack developer portfolio. The application consists of a Java Spring Boot REST API backend and a React (Vite) frontend, designed to be deployed on a self-hosted Linux server using PostgreSQL for persistent data storage.

## 2. Technical Stack
* **Backend:** Java 17+, Spring Boot 3.x (Spring Web, Spring Data JPA, Lombok, Validation).
* **Database:** PostgreSQL (running locally on port 5432).
* **Frontend:** React 19+ initialized with Vite, functional components, React Hooks, and modern CSS (Tailwind CSS or structured CSS modules).
* **Communication:** RESTful JSON APIs (`GET`, `POST`) with global CORS configuration enabled for local frontend development (`http://localhost:5173`).

## 3. Architecture & Coding Standards
* **Backend Structure:** Strictly follow a feature-by-layer package design (`com.nabin.portfolio.<feature>`). Separate Entities, Repositories, Services, and Controllers.
* **Database Naming:** Use `snake_case` for PostgreSQL table and column names via JPA `@Column` mappings. Use `camelCase` for Java properties.
* **Error Handling:** Implement clean exception handling using `@ControllerAdvice` to return standardized JSON error responses.
* **Frontend Structure:** Keep components modular (`src/components/`, `src/features/`, `src/services/`). All API requests must be centralized in an `api.js` service layer.
* **Code Quality:** Do not use deprecated libraries. Write clean, self-documenting code with clear comments explaining architectural decisions.