---
name: chaos-trigger
description: Provoke a controlled production incident in Pizza World's checkout via the Chaos API (/api/chaos), generate traffic and confirm the errors show up in Vercel runtime logs; also check or switch off a running fault. Use when asked to "break checkout", "simulate / trigger an incident", "turn on chaos", "what chaos is running" or "stop the chaos".
---

# Chaos trigger

Turns on a fault in `POST /api/checkout` at runtime (no redeploy) and proves it is visible. The fault lives in Vercel Edge Config and **always expires** after `ttlMinutes`.

## Inputs

| What | Value |
|---|---|
| Demo URL (stands in for production) | `https://pizza-world-workshop.vercel.app`: a preview of this repo's `main` behind a fixed alias. Its faults use Edge Config key `chaos-preview`, so they never reach `pizza-world-github.vercel.app`, the original repository's live site. |
| Chaos token | env `CHAOS_TOKEN` (factory secret — never print it, never commit it) |
| Issues | GitHub issues on `varsy/pizza-world-workshop` — do **not** open one; detecting the incident is the factory's job |

## Scenarios

| `scenario` | Effect | What shows up in Vercel logs |
|---|---|---|
| `bad-promo` | Unknown promo code → **500** instead of 400; other requests keep working | `level:"error"`, `errorType:"TypeError"`, `Cannot read properties of undefined (reading 'discountPercent')`, stack `checkout.ts` |
| `error` | Every checkout → **500** | `level:"error"`, `Pricing service unavailable (injected fault)` |
| `slow` | Every checkout hangs → **504** timeout after 5 s | `Task timed out` / 504 on `/api/checkout` |

`rate` (0–1] limits the share of affected requests — `0.3` looks more realistic than `1`.

## Steps

1. **Check current state** — refuse to stack faults:
   ```bash
   curl -s https://pizza-world-workshop.vercel.app/api/chaos
   ```
   If `"active": true`, report it and stop unless asked to replace it.

2. **Enable** (defaults: `rate` 1, `ttlMinutes` 30, max 240):
   ```bash
   curl -s -X POST https://pizza-world-workshop.vercel.app/api/chaos \
     -H "Authorization: Bearer $CHAOS_TOKEN" -H "Content-Type: application/json" \
     -d '{"scenario":"bad-promo","rate":1,"ttlMinutes":30,"reason":"factory demo"}'
   ```
   Expect `{"ok":true,...}`. `401` = wrong token, `503` = Chaos API not configured.

3. **Wait ~15 s** for Edge Config to propagate, then **generate traffic**:
   ```bash
   BASE_URL=https://pizza-world-workshop.vercel.app ROUNDS=3 node frontend/scripts/synthetic-checkout.mjs
   ```
   Expect `FAIL` (for `bad-promo`: the "unknown promo code" scenario returns 500).

4. **Confirm the errors are in Vercel runtime logs** (the alias resolves to the current demo deployment):
   ```bash
   cd frontend && vercel logs --deployment https://pizza-world-workshop.vercel.app --query 'level:error' --since 5m --json | head -5
   ```
   Each line's `message` is a JSON log with `level`, `errorType`, `error`, `requestId`, `fault`.

5. **Report**: scenario, rate, expiry time (`until`), synthetic result, 1–2 sample `requestId`s.

## Switch off

```bash
curl -s -X DELETE https://pizza-world-workshop.vercel.app/api/chaos -H "Authorization: Bearer $CHAOS_TOKEN"
```
Wait ~15 s and verify: `BASE_URL=https://pizza-world-workshop.vercel.app node frontend/scripts/synthetic-checkout.mjs` → `PASS`.

## Rules

- Only the demo URL (`https://pizza-world-workshop.vercel.app`) or a preview URL of this repo. Never `pizza-world-github.vercel.app`: that is the original's live production.
- Never set `ttlMinutes` above 240. Default to 30.
- One fault at a time.
- Never print `CHAOS_TOKEN`.
