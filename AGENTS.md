# Agent Guidelines

## Project Overview

Pizza World is a fullstack app: Spring Boot 4 (Java 21, H2) backend + React 19 (Vite, TypeScript) frontend. The frontend is deployed to Vercel; the backend is not deployed. The frontend uses mock data fallback when the API is unavailable (see `frontend/src/api.ts`).

## Tech Stack

- **Backend:** Spring Boot 4, Java 21, Spring Data JPA, H2 in-memory database
- **Frontend:** React 19, TypeScript, Vite, plain CSS (no UI libraries)
- **Build:** Gradle (backend), npm (frontend)
- **Deploy:** Vercel (frontend only)

## Issues (GitHub)

Tasks for this repository are **GitHub issues** on `varsy/pizza-world-workshop`. There is no Jira for this copy.

- When given an issue (e.g. `#12`), read it first: title, description, acceptance criteria.
- Include the issue number in the branch name and every commit message:
  - Branch: `feature/12-short-name` (use `fix/12-short-name` for bugs)
  - Commit: `#12: Add pizza ratings endpoint`
- Open a pull request into `main` whose description contains `Closes #12`.
- When done: comment on the issue with a short summary, the branch name, the PR link and the preview URL (if a preview was deployed).

## Vercel (optional until access is set up)

Deploy steps below apply only when the Vercel CLI is authenticated (`vercel whoami` succeeds). If it isn't, skip every Vercel step, do not try to log in or link a project, and write `**Preview:** not deployed (no Vercel access)` in the summary.

## Runtime logs & incidents

The frontend calls a Vercel Function, `frontend/api/checkout.ts` (`POST /api/checkout`), that prices the cart. It writes **one JSON log line per request** to Vercel runtime logs:

```json
{"ts":"…","level":"error","service":"checkout","event":"checkout","requestId":"…","status":500,"durationMs":3,"fault":null,"errorType":"TypeError","error":"…","stack":"…","deploymentId":"dpl_…"}
```

- `level`: `info` (200), `warn` (400, bad input), `error` (500, a bug). A function timeout shows up as a 504 with no JSON line.
- Read logs: `cd frontend && vercel logs <deployment-url>`
- Chaos API (fault injection for demos, no redeploy): `GET https://pizza-world-workshop.vercel.app/api/chaos` shows the current fault on the demo deployment (this copy's stand-in production, a preview behind a fixed alias). Previews use Edge Config key `chaos-preview` and production uses `chaos`, so faults on the demo never reach `pizza-world-github.vercel.app`, the original's live site. Never run `vercel --prod` from this copy; `POST`/`DELETE` need `Authorization: Bearer $CHAOS_TOKEN`. Scenarios: `error` | `slow` | `bad-promo`. Do not change it unless the task asks you to.
- Skills (open Agent Skills format, any agent): `.agents/skills/chaos-trigger/SKILL.md` (provoke an incident) and `.agents/skills/incident-fix/SKILL.md` (handle an incident end to end) — follow them step by step. `.claude/skills` is a symlink to the same folder.
- Synthetic monitor: `BASE_URL=<deployment-url> npm run synthetic --prefix frontend` — exits non-zero if checkout is broken. It also runs every 15 minutes against production.

When fixing an incident: reproduce it from the log line (`error`, `stack`, `requestId`), add a regression test in `frontend/tests/`, deploy a preview, and run the synthetic monitor against the **preview URL**. Include the result in the issue comment.

## How to Work on Tasks

### 1. Create a feature branch

```
git checkout -b feature/<issue-number>-<short-name>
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
- **Important:** When adding new API calls, always provide mock data fallback using `tryFetch()` so the feature works on Vercel without a live backend
- Server code (Vercel Functions) in `frontend/api/`, its tests in `frontend/tests/`
- Run `cd frontend && npm run lint && npm run build && npm test` to verify

### 4. CI

GitHub Actions (`.github/workflows/ci.yml`) runs on every push and PR: backend `./gradlew test`, frontend `npm ci`, `npm run lint`, `npm run build`, `npm test`. A PR is ready for review only when CI is green — if it fails, read the job log and fix it before asking for review.

### 5. Code Style

- Frontend: minimal, clean UI inspired by [Studio Pallesh](https://www.studiopallesh.nl/) — lots of whitespace, serif headings (DM Serif Display), sans-serif body (Inter), neutral palette
- Backend: standard Spring Boot conventions, no Lombok
- Keep changes focused — one feature per branch
- Write tests for new endpoints

### 6. Push and Deploy

Push the feature branch:

```
git push -u origin feature/<issue-number>-<short-name>
```

Open a pull request into `main` with `Closes #<issue-number>` in its description (for example `gh pr create --base main --fill`).

If Vercel access is set up (see above), deploy a preview using the Vercel CLI and grab the URL. The `frontend/` directory is already linked to the Vercel project via the committed `frontend/.vercel/project.json` — do not run `vercel link` and do not change the project:
```bash
cd frontend
vercel --yes 2>&1 | grep -oE 'https://[^ ]+\.vercel\.app' | tail -1
```

This prints the preview URL (e.g. `https://pizza-world-github-<hash>-junie.vercel.app`). The hash is generated by Vercel — always use the real URL from the CLI output.

### 7. Summary

**Always** end your task summary in this format:

```
## Done

#12 — Added pizza ratings feature:
- Backend: `rating` field on Pizza entity, `GET /api/pizzas/top` endpoint, tests
- Frontend: star rating display in gallery items with mock fallback

**Issue:** https://github.com/varsy/pizza-world-workshop/issues/12
**PR:** https://github.com/varsy/pizza-world-workshop/pull/13
**Branch:** `feature/12-pizza-ratings`
**Preview:** https://pizza-world-github-abc123-junie.vercel.app
```

When a preview is deployed, its URL **must** come from the `vercel` CLI output (see above). Do not guess or construct the URL manually — always use the real URL. It must be a full clickable link, not inside a code block.
