# Junie Guidelines — Pizza World (workshop)

## Project

Fullstack app: Spring Boot 4 (Java 21, H2) + React 19 (Vite, TypeScript).
The frontend uses mock data fallback when the backend isn't running.

## Workshop mode

This repository is used in a hands-on workshop. Work **locally only**: no Jira, no push, no pull requests, no Vercel deploys. Tasks come from the person you're working with, or from `TASKS.md` if it exists. See AGENTS.md for file locations.

## Task workflow

1. Optionally create a branch: `git checkout -b <short-name>`.
2. Implement changes in backend and/or frontend (see AGENTS.md for file locations).
3. Run checks:
   ```
   ./gradlew test
   cd frontend && npm run lint && npm run build && npm test
   ```
4. Commit locally when asked: `git add -A && git commit -m "<description>"`. Don't push.

## Summary format

```
## Done

<What was changed — bullet points for backend and frontend>

**Checks:** <which checks you ran and their result>
```

## Important rules

- **Mock data fallback:** Every new API call in `frontend/src/api.ts` must use `tryFetch()` with a fallback value so the feature works without a running backend.
- **One feature per branch.** Don't mix unrelated changes.
- **Tests required** for every new backend endpoint.
- **No Lombok.** Standard Java getters/setters.
- **UI style:** Minimal, lots of whitespace. Serif headings (DM Serif Display), sans-serif body (Inter). See current `App.css` for reference.
- **English only** in code, comments, and UI text. Prices in USD ($).
