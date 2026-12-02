# Agent Guidelines

## Project Overview

Pizza World is a fullstack app: Spring Boot 4 (Java 21, H2) backend + React 19 (Vite, TypeScript) frontend. The frontend is deployed to Vercel; the backend is not deployed. The frontend uses mock data fallback when the API is unavailable (see `frontend/src/api.ts`).

## Tech Stack

- **Backend:** Spring Boot 4, Java 21, Spring Data JPA, H2 in-memory database
- **Frontend:** React 19, TypeScript, Vite, plain CSS (no UI libraries)
- **Build:** Gradle (backend), npm (frontend)
- **Deploy:** Vercel (frontend only)

## Workshop mode

This copy of the repository is used in a hands-on workshop. Work **locally only**:

- Tasks come from the person you're working with, or from `TASKS.md` if it exists. There is no Jira for this repository: don't look for issues or try to update them.
- Don't push, don't open pull requests, and don't deploy. There is no Vercel access in the workshop.
- Commit locally when the person asks you to. Branch and commit naming are free-form.

## Runtime logs & incidents

The frontend calls a Vercel Function, `frontend/api/checkout.ts` (`POST /api/checkout`), that prices the cart. It writes **one JSON log line per request** to Vercel runtime logs:

```json
{"ts":"…","level":"error","service":"checkout","event":"checkout","requestId":"…","status":500,"durationMs":3,"fault":null,"errorType":"TypeError","error":"…","stack":"…","deploymentId":"dpl_…"}
```

- `level`: `info` (200), `warn` (400, bad input), `error` (500, a bug). A function timeout shows up as a 504 with no JSON line.
- In the workshop there are no runtime logs to read and no access to the Chaos API; the presenter runs the incident demo separately. Don't call `/api/chaos` or the Vercel CLI.
- To check checkout locally, run the frontend tests (`cd frontend && npm test`).

When fixing a checkout bug: reproduce it in a test in `frontend/tests/`, fix it, and run the tests.

## How to Work on Tasks

### 1. Create a branch (optional)

```
git checkout -b <short-name>
```

### 2. Backend changes (Spring Boot)

- Entities go in `src/main/java/com/jetbrains/pizzaworld/model/`
- Repositories in `src/main/java/com/jetbrains/pizzaworld/repository/`
- Controllers in `src/main/java/com/jetbrains/pizzaworld/controller/`
- DTOs in `src/main/java/com/jetbrains/pizzaworld/dto/`
- Seed data in `DataInitializer.java`
- Always add tests in `src/test/java/com/jetbrains/pizzaworld/`
- Run `./gradlew test` to verify

### 3. Frontend changes (React + TypeScript)

- Components in `frontend/src/components/`
- API calls in `frontend/src/api.ts`
- Types in `frontend/src/types.ts`
- Styles in `frontend/src/App.css`
- **Important:** When adding new API calls, always provide mock data fallback using `tryFetch()` so the feature works without a live backend
- Server code (Vercel Functions) in `frontend/api/`, its tests in `frontend/tests/`
- Run `cd frontend && npm run lint && npm run build && npm test` to verify

### 4. Checks

Run the same checks CI would before you say you're done: backend `./gradlew test`; frontend `npm run lint`, `npm run build`, `npm test`. If one fails, fix it before reporting.

### 5. Code Style

- Frontend: minimal, clean UI inspired by [Studio Pallesh](https://www.studiopallesh.nl/) — lots of whitespace, serif headings (DM Serif Display), sans-serif body (Inter), neutral palette
- Backend: standard Spring Boot conventions, no Lombok
- Keep changes focused — one feature per branch
- Write tests for new endpoints

### 6. Summary

End your task summary with:

```
## Done

<What was changed — bullet points for backend and frontend>

**Checks:** <which checks you ran and their result>
```

Don't push or deploy (see Workshop mode).
