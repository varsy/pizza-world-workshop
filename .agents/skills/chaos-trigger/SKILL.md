---
name: chaos-trigger
description: Provoke a controlled production incident in Pizza World's checkout by setting the CHECKOUT_FAULT env var and redeploying, generate traffic and confirm the errors show up in Vercel runtime logs; also check or switch off a running fault. Use when asked to "break checkout", "simulate / trigger an incident", "turn on chaos", "what chaos is running" or "stop the chaos".
---

# Chaos trigger

Turns on a fault in `POST /api/checkout` on this copy's own production and proves it is visible. The fault is the `CHECKOUT_FAULT` env var of the Vercel project; changing it needs a production redeploy (about a minute). It does **not** expire on its own, so always switch it off when the demo is over. Switching off sets the value to `off` (never delete the variable: the Vercel CLI blocks deletes by agents until a human approves).

## Inputs

| What | Value |
|---|---|
| Production URL | `https://pizza-world-workshop.vercel.app` (Vercel project `pizza-world-workshop`, team `pizza-world`; linked in `frontend/.vercel/project.json`) |
| Vercel access | env `VERCEL_TOKEN` (factory secret, read by the Vercel CLI; never print it). Locally: `vercel whoami` must succeed. |
| Issues | GitHub issues on `varsy/pizza-world-workshop` — do **not** open one; detecting the incident is the factory's job |

## Scenarios

| `CHECKOUT_FAULT` | Effect | What shows up in Vercel logs |
|---|---|---|
| `bad-promo` | Unknown promo code → **500** instead of 400; other requests keep working | `level:"error"`, `errorType:"TypeError"`, `Cannot read properties of undefined (reading 'discountPercent')`, stack `checkout.ts` |
| `error` | Every checkout → **500** | `level:"error"`, `Pricing service unavailable (injected fault)` |
| `slow` | Every checkout hangs → **504** timeout after 5 s | `Task timed out` / 504 on `/api/checkout` |

Any other value (e.g. `off`) means no fault.

## Steps

Run everything from `frontend/`.

1. **Check current state** — refuse to stack faults:
   ```bash
   curl -s https://pizza-world-workshop.vercel.app/api/chaos   # "envFault": null = no fault
   ```
   If `envFault` is not null, report it and stop unless asked to replace it.

2. **Enable and redeploy production**:
   ```bash
   vercel env update CHECKOUT_FAULT --environment production --value bad-promo --yes \
     || printf 'bad-promo' | vercel env add CHECKOUT_FAULT production   # first time only
   vercel deploy --prod --yes
   ```

3. **Wait ~15 s** after the deploy (the domain switches over), check `envFault` is `bad-promo` via `/api/chaos`, then **generate traffic**:
   ```bash
   BASE_URL=https://pizza-world-workshop.vercel.app ROUNDS=3 node scripts/synthetic-checkout.mjs
   ```
   Expect `FAIL` (for `bad-promo`: the "unknown promo code" scenario returns 500).

4. **Confirm the errors are in Vercel runtime logs**:
   ```bash
   vercel logs --environment production --query 'level:error' --since 5m --json | head -5
   ```
   Each line's `message` is a JSON log with `level`, `errorType`, `error`, `requestId`, `fault`. Logs can lag by up to a minute: if nothing comes back, wait and retry.

5. **Report**: scenario, deployment URL, synthetic result, 1–2 sample `requestId`s, and a reminder that the fault stays on until switched off.

## Switch off

```bash
vercel env update CHECKOUT_FAULT --environment production --value off --yes
vercel deploy --prod --yes
sleep 15; curl -s https://pizza-world-workshop.vercel.app/api/chaos                              # "envFault": null
BASE_URL=https://pizza-world-workshop.vercel.app node scripts/synthetic-checkout.mjs   # must PASS
```

## Rules

- Only this copy's project `pizza-world-workshop` (team `pizza-world`). Never use `--scope junie` and never touch `pizza-world-github` / `pizza-world-github.vercel.app`: that is the original repository's project and live site.
- One fault at a time. Always switch it off at the end of a demo.
- Never print `VERCEL_TOKEN`.
