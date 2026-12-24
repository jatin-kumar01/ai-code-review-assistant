# AI Code Review Assistant (Frontend)

React 18 + Vite + Tailwind CSS + Axios frontend designed to connect directly to `ai-code-review-backend` (Spring Boot 3 on `http://localhost:8080`).

## Features
- JWT Authentication (Login / Register)
- Dashboard with submission history & maintainability scores
- Dual submission modes: Paste code snippet or upload source file / `.zip` project
- Detailed Review Report view with severity filters (HIGH / MEDIUM / LOW) and tool filters (CHECKSTYLE / PMD / SPOTBUGS / AI)
- Auto-polling while a submission status is `PENDING` or `PROCESSING`

## Quick Start
```bash
npm install
npm run dev
```
Open `http://localhost:5173`. API requests to `/api/*` are proxied automatically to `http://localhost:8080`.
