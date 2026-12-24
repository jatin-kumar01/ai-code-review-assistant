# AI Code Review Assistant

A full-stack automated code review platform that combines **Java static analysis tools** with **live Gemini AI feedback** to detect bugs, security vulnerabilities, code smells, performance issues, and style violations.

## Tech Stack
- **Backend:** Java 21, Spring Boot 3.3.5, Spring Security (JWT), Spring Data JPA / Hibernate, PostgreSQL, Flyway, Maven
- **Static Analysis:** Checkstyle, PMD, SpotBugs
- **AI Integration:** Google Gemini API (`RestClient` + Jackson JSON parsing)
- **Frontend:** React 18, Vite, Tailwind CSS, Axios

## Architecture & Pipeline
1. **Authentication:** JWT-based user registration and login.
2. **Stage 1 – File Processing:** Supports pasted code snippets, single file uploads, and `.zip` project archives (filtering out build/dependency folders like `target/`, `node_modules/`, and `.git/`).
3. **Stage 2 – Static Code Analysis:** Runs Checkstyle, PMD, and SpotBugs asynchronously (`@Async`) and calculates a maintainability score.
4. **Stage 3 – AI-Powered Review:** Sends source code to the Gemini API (`gemini-4-hydrogen`) via `LlmClient.java` and parses structured JSON findings (`lineNumber`, `severity`, `category`, `message`, `suggestion`) with graceful fallback handling.
5. **Dashboard & Report UI:** Polls submission status (`PENDING` → `PROCESSING` → `COMPLETED`) and allows filtering findings by severity and tool.

## Local Setup

### Prerequisites
- Java 21 & Maven
- Node.js 18+ & npm
- PostgreSQL
- Google Gemini API Key (from [Google AI Studio](https://aistudio.google.com/))

### 1. Backend
Create `backend/src/main/resources/application-local.yml` (ignored by Git):

```yaml
spring:
  datasource:
    url: jdbc:postgresql://localhost:5432/code_review_db
    username: postgres
    password: YOUR_DB_PASSWORD

app:
  llm:
    api-key: YOUR_GEMINI_API_KEY
    model: gemini-4-hydrogen