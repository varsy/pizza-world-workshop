---
name: incident-fix
description: Investigate and resolve a production incident in Pizza World from Vercel runtime logs — open a GitHub issue, mitigate, fix with a regression test, verify on a preview with the synthetic monitor and open a PR. Use when Vercel logs show level "error" or 5xx on /api/*, the synthetic monitor fails, or you are asked to handle an incident.
---

# Incident fix

## Context

| What | Value |
|---|---|
| Production URL | `https://pizza-world-workshop.vercel.app` (Vercel project `pizza-world-workshop`, team `pizza-world`; linked in `frontend/.vercel/project.json`) |
| Issues | GitHub issues on `varsy/pizza-world-workshop` (`gh issue …`), label `incident` |
| Logs | `cd frontend && vercel logs --environment production --query 'level:error' --since 30m --json` |
| Synthetic monitor | `BASE_URL=<url> node frontend/scripts/synthetic-checkout.mjs` (exit 1 = broken) |
| Injected faults | `CHECKOUT_FAULT` env var on production (see the `chaos-trigger` skill); current value: `curl -s https://pizza-world-workshop.vercel.app/api/chaos` → `envFault` |

Every `/api/checkout` request writes one JSON line: `level`, `status`, `errorType`, `error`, `stack`, `requestId`, `deploymentId`, `fault`.

This skill needs the Vercel CLI (`vercel whoami` must succeed; in the factory it reads `VERCEL_TOKEN`) to read logs and deploy. If it doesn't, stop after step 1 and report that Vercel access is missing.

## Steps

### 1. Collect evidence
- Pull error logs (command above; they can lag by up to a minute, so retry if empty). Group by `errorType` + `error`; count occurrences and note the first timestamp.
- Keep 2–3 `requestId`s, the `deploymentId`, one full `stack`, and the `fault` field.
- Reproduce: `BASE_URL=https://pizza-world-workshop.vercel.app node frontend/scripts/synthetic-checkout.mjs` — which scenarios fail?

### 2. Check for an existing issue
```bash
gh issue list --label incident --state open --search "<error text>"
```
If one matches, comment there instead of opening a new one.

### 3. Open the GitHub issue
```bash
gh label create incident --color B60205 --description "Production incident" 2>/dev/null || true
gh issue create --label incident --label bug \
  --title "[Incident] <errorType>: <error> on /api/checkout" \
  --body "<evidence>"
```
- Body: error counts and time window, sample log line, `requestId`s, `deploymentId`, failing synthetic scenarios, whether `CHECKOUT_FAULT` is set.
- Assign it to yourself (`gh issue edit <n> --add-assignee @me`) to show it is being worked on.

### 4. Classify and mitigate
Check `envFault` from `curl -s https://pizza-world-workshop.vercel.app/api/chaos` and the `fault` field in the logs:

- **Injected fault** (`fault` / `envFault` is not null):
  1. Mitigate: `cd frontend && vercel env update CHECKOUT_FAULT --environment production --value off --yes && vercel deploy --prod --yes`, then wait ~15 s. Don't delete the variable (the CLI blocks deletes by agents).
  2. Verify: synthetic on production → `PASS`; no new `level:"error"` lines for 5 minutes.
  3. Look for a real resilience gap the fault exposed (e.g. the UI should fall back when checkout is slow, or an unknown promo code should give 400, not 500). If there is one, continue with step 5 for it; otherwise comment the evidence on the issue and close it (`gh issue close <n> --comment "Injected via CHECKOUT_FAULT, mitigated. …"`).
- **Real bug** (`fault` is null): go to step 5. If the error rate is high and it started with the latest production deployment, roll back first (`cd frontend && vercel rollback`) and note it on the issue.

### 5. Fix
1. Branch: `fix/<n>-<short-name>` from `main`.
2. Write a **regression test first** in `frontend/tests/` that reproduces the failing input from the log; watch it fail.
3. Fix the code (`frontend/api/` for server code).
4. Checks: `cd frontend && npm run lint && npm run build && npm test`.
5. Commit `#<n>: <what was fixed>`, push.

### 6. Verify on a preview
```bash
cd frontend && PREVIEW=$(vercel --yes 2>&1 | grep -oE 'https://[^ ]+\.vercel\.app' | tail -1)
BASE_URL=$PREVIEW node scripts/synthetic-checkout.mjs   # must PASS
```

### 7. Open the PR
- Title `#<n>: Fix <error>`; body: `Closes #<n>`, incident evidence (log line, counts, `requestId`s), root cause, fix, regression test, preview URL, synthetic result.
- CI must be green before asking for review.
- Comment on the issue with the PR link, preview URL and synthetic result.

### 8. After merge
Merging closes the issue (`Closes #<n>`). Deploy `main` to production and check it:
```bash
cd frontend && git checkout main && git pull && vercel deploy --prod --yes
BASE_URL=https://pizza-world-workshop.vercel.app node scripts/synthetic-checkout.mjs   # must PASS
```
Add the result to the issue.

## Rules
- Only this copy's project `pizza-world-workshop` (team `pizza-world`). Never use `--scope junie` and never touch `pizza-world-github` / `pizza-world-github.vercel.app`: that is the original repository's project and live site.
- Never close an incident without a passing synthetic run on production.
- Never print secrets (`VERCEL_TOKEN`, GitHub tokens).
- Don't disable or delete the synthetic monitor to "fix" an incident.
