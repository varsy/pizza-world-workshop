---
name: incident-fix
description: Investigate and resolve an incident on the Pizza World demo deployment in Pizza World from Vercel runtime logs — open a GitHub issue, mitigate, fix with a regression test, verify on a preview with the synthetic monitor and open a PR. Use when Vercel logs show level "error" or 5xx on /api/*, the synthetic monitor fails, or you are asked to handle an incident.
---

# Incident fix

## Context

| What | Value |
|---|---|
| Demo URL (stands in for production) | `https://pizza-world-workshop.vercel.app`: a preview of this repo's `main` behind a fixed alias. Its faults use Edge Config key `chaos-preview`, so they never reach `pizza-world-github.vercel.app`, the original repository's live site. |
| Issues | GitHub issues on `varsy/pizza-world-workshop` (`gh issue …`), label `incident` |
| Logs | `cd frontend && vercel logs --deployment https://pizza-world-workshop.vercel.app --query 'level:error' --since 30m --json` |
| Synthetic monitor | `BASE_URL=<url> node frontend/scripts/synthetic-checkout.mjs` (exit 1 = broken) |
| Chaos API | `GET https://pizza-world-workshop.vercel.app/api/chaos` (state) · `DELETE` with `Authorization: Bearer $CHAOS_TOKEN` (switch off) |

Every `/api/checkout` request writes one JSON line: `level`, `status`, `errorType`, `error`, `stack`, `requestId`, `deploymentId`, `fault`.

This skill needs the Vercel CLI (`vercel whoami` must succeed) to read logs and deploy previews. If it doesn't, stop after step 1 and report that Vercel access is missing.

## Steps

### 1. Collect evidence
- Pull error logs (command above). Group by `errorType` + `error`; count occurrences and note the first timestamp.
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
- Body: error counts and time window, sample log line, `requestId`s, `deploymentId`, failing synthetic scenarios, `GET /api/chaos` result.
- Assign it to yourself (`gh issue edit <n> --add-assignee @me`) to show it is being worked on.

### 4. Classify and mitigate
Check `GET https://pizza-world-workshop.vercel.app/api/chaos` and the `fault` field in the logs:

- **Injected fault** (`fault` is not null / chaos `active: true`):
  1. Mitigate: `DELETE https://pizza-world-workshop.vercel.app/api/chaos` (with `CHAOS_TOKEN`), wait ~15 s.
  2. Verify: synthetic on the demo URL → `PASS`; no new `level:"error"` lines for 5 minutes.
  3. Look for a real resilience gap the fault exposed (e.g. the UI should fall back when checkout is slow, or an unknown promo code should give 400, not 500). If there is one, continue with step 5 for it; otherwise comment the evidence on the issue and close it (`gh issue close <n> --comment "Injected via Chaos API, mitigated. …"`).
- **Real bug** (`fault` is null): go to step 5. Do **not** roll back or redeploy anything by hand (see Rules); comment on the issue that a human needs to decide on a rollback if the error rate is high.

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
Merging closes the issue (`Closes #<n>`). Deploy a preview of `main` and move the demo alias to it:
```bash
cd frontend && git checkout main && git pull && PREVIEW=$(vercel --yes 2>&1 | grep -oE 'https://[^ ]+\.vercel\.app' | tail -1)
vercel alias set $PREVIEW pizza-world-workshop.vercel.app
BASE_URL=https://pizza-world-workshop.vercel.app node scripts/synthetic-checkout.mjs   # must PASS
```
Add the result to the issue.

## Rules
- **Previews only.** Never run `vercel --prod`, `vercel rollback` or `vercel promote`, and never touch `pizza-world-github.vercel.app`: production of that project is the original repository's live site. The demo URL is this copy's stand-in production.
- Never close an incident without a passing synthetic run on the demo URL.
- Never print secrets (`CHAOS_TOKEN`, Vercel/GitHub tokens).
- Don't disable or delete the synthetic monitor or the Chaos API to "fix" an incident.
