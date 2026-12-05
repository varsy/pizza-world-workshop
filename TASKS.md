# Workshop tasks

Three tasks for Act 2: **delegate** two of them to agents, **review** what comes back in IntelliJ IDEA, and **own** the result of the third.

Before you start, get the latest version of this branch and check that everything is green:

```bash
git pull
./gradlew test
```

Every agent reads `AGENTS.md`, the team rules file, so you don't have to repeat the conventions in your prompts. Everything stays local: no push, no deploy.

## Task A: pizza ratings (feature)

Give this to one agent, for example Claude Code, Codex or Antigravity.

> Add ratings to pizzas. Each pizza has a rating from 0 to 5 with one decimal; give the seed pizzas realistic ratings. Add `GET /api/pizzas/top?limit=3`, which returns the highest-rated pizzas, best first. On the menu page, show each pizza's rating next to its price. Follow AGENTS.md.

Done when:
- `GET /api/pizzas` returns a `rating` for every pizza, and `/api/pizzas/top` returns the best ones in order.
- The menu shows ratings, also without a running backend (mock data).
- `./gradlew test` and, in `frontend/`, `npm run lint && npm run build && npm test` pass.

## Task B: the missing pizza (bug)

Give this to a second agent **at the same time**, for example Junie.

> Bug report: a customer put two Margheritas and one Diavola in the cart and placed the order. The kitchen got an order with one Margherita and one Diavola, and the customer was charged for two pizzas, not three. Reproduce it with a failing test first, then fix it. Also check what happens when one of the pizza ids in an order doesn't exist. Follow AGENTS.md.

Done when:
- There's a test that failed before the fix and passes after it.
- An order for two Margheritas and a Diavola contains three pizzas and its total covers all three.
- `./gradlew test` passes.

## Review A and B in the IDE

Don't accept the changes on trust and don't read every line either. For each change:

1. Open the diff in IntelliJ IDEA.
2. Put the caret on a method or field the agent changed and run **Find Usages**. Did it update every caller?
3. Look at the tests it added or changed. Do they check the behaviour, or only that the code runs?
4. Run the tests yourself.
5. Select the part you don't like and ask the agent to rework it. Accept the rest.

## Task C: own the result

A teammate's agent picked up this ticket overnight:

> **Compute order totals in integer cents.** Money as `double` picks up rounding errors. `PricingService` should work in cents; the API keeps returning dollars.

Its summary says: *"Done. PricingService now uses cents. All tests pass."* The change is in `tasks/task-c-agent-change.patch`. Commit or stash your work from Tasks A and B first, then apply it:

```bash
git apply --3way tasks/task-c-agent-change.patch
./gradlew test
```

(In IntelliJ IDEA: **Git | Patch | Apply Patch…** does the same.)

The tests are green. Would you merge it? You have five minutes:

1. Find what's wrong. Use the IDE, not your eyes: Find Usages on what changed, and a close look at what happened to the tests.
2. Fix it, yourself or with an agent, and make the tests prove it.
3. Run the tests and commit.

## If you have time: ask for a second opinion

Ask an agent to do a security review of the backend and to list what it finds, most serious first, without fixing anything. Then check its top finding yourself in the code.

---

A reference solution for all tasks is on the `solution` branch.
