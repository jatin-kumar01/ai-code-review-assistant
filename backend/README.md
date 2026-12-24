# AI Code Review Assistant (Backend)

Spring Boot 3 (Java 21) backend for the **AI Code Review Assistant** project.

## Tech Stack
- Java 21, Spring Boot 3.3.5
- Spring Security + JWT (stateless auth)
- Spring Data JPA + Hibernate + PostgreSQL + Flyway
- OpenAPI / Swagger UI
- Static Analysis Runners: Checkstyle, PMD, SpotBugs
- LLM API integration (`LlmClient`)

## Quick Start (Local Windows - No Docker)
1. Ensure PostgreSQL is running locally and create database `code_review_db`.
2. Update DB credentials and your LLM API key in `src/main/resources/application-local.yml` (or set environment variables `DB_PASSWORD`, `LLM_API_KEY`, `JWT_SECRET`).
3. Run the app:
   ```bash
   mvn spring-boot:run -Dspring-boot.run.profiles=local
   ```
4. Open Swagger UI: `http://localhost:8080/swagger-ui.html`
