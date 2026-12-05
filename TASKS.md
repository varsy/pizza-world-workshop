# Workshop tasks

Every command and prompt on this page is in a box with a copy button (top right of the box): copy, paste, run.

Three tasks, one at a time: **delegate** the first two to agents, **review** what comes back in IntelliJ IDEA, and **own** the result of the third.

Laptop not set up yet? Start with [SETUP.md](SETUP.md).

Before you start, get the latest version of this branch and check that everything is green:

```bash
git pull
```

```bash
./gradlew test
```

(On Windows use `gradlew.bat` wherever this page says `./gradlew`.)

Every agent reads `AGENTS.md`, the team rules file, so you don't have to repeat the conventions in your prompts. Everything stays local: no push, no deploy.

**One agent at a time.** Wait until an agent has finished and you've committed its work before you start the next task.

## Task 1: the missing pizza (bug, from the terminal)

Start a CLI agent through Air Gateway in the project folder:

```bash
central run claude
```

(`codex`, `junie` or `antigravity` work the same way. No Air Gateway on your laptop? Give the prompt to an agent in Air inside IntelliJ IDEA.)

Copy this bug report and paste it into the agent:

```text
Bug report: a customer put two Margheritas and one Diavola in the cart and placed the order. The kitchen got an order with one Margherita and one Diavola, and the customer was charged for two pizzas, not three. Reproduce it with a failing test first, then fix it. Also check what happens when one of the pizza ids in an order doesn't exist. Follow AGENTS.md.
```

Done when:
- There's a test that failed before the fix and passes after it.
- An order for two Margheritas and a Diavola contains three pizzas and its total covers all three.
- `./gradlew test` passes.

Then quit the agent and commit:

```bash
git add -A && git commit -m "Keep quantities in orders"
```

## Task 2: pizza ratings (feature, in the IDE)

Open Air in IntelliJ IDEA and give this to an agent, for example Claude Code, Codex, Junie or Antigravity. Copy the prompt below, paste it, start it straight away and **let it run**: it takes a few minutes, and you'll review Task 1 while it works. You don't have to finish this task to do Task 3.

```text
Add ratings to pizzas. Each pizza has a rating from 0 to 5 with one decimal; give the seed pizzas realistic ratings. Add `GET /api/pizzas/top?limit=3`, which returns the highest-rated pizzas, best first. On the menu page, show each pizza's rating next to its price. Follow AGENTS.md.
```

Done when:
- `GET /api/pizzas` returns a `rating` for every pizza, and `/api/pizzas/top` returns the best ones in order.
- The menu shows ratings, also without a running backend (mock data).
- `./gradlew test` and, in `frontend/`, `npm run lint && npm run build && npm test` pass.

## Review in the IDE

While the Task 2 agent works, review your Task 1 commit (**Git | Show History**, or the Git tool window). When Task 2 is done, review that change the same way. Don't accept a change on trust and don't read every line either:

1. Open the diff in IntelliJ IDEA. If the project is still importing (progress bar at the bottom right), wait for it to finish, or the IDE can't find everything yet.
2. Run **Find Usages** (Alt+F7, or ⌥F7 on macOS) on what the changed code calls or reads, for example `applyPricing` in `OrderController`. Does every other place that uses it still work? An endpoint method like `createOrder` shows "Nothing found": its callers are HTTP requests, not Java code.
3. Look at the tests it added or changed. Do they check the behaviour, or only that the code runs?
4. Run the tests yourself.
5. Select the part you don't like and ask the agent to rework it. Accept the rest.

When you're happy with Task 2, commit it:

```bash
git add -A && git commit -m "Pizza ratings"
```

Not finished when Task 3 starts? That's fine: stop the agent and put the work aside:

```bash
git stash -u
```

You can come back to it later with `git switch workshop` and `git stash pop`.

## Task 3: own the result

**First make sure no agent is running and `git status` shows nothing to commit** (commit, or `git stash -u`).

Task 3 starts from a clean copy of the project, on its own branch, so it works the same whatever your agents did in Tasks 1 and 2:

```bash
git switch -c task-3 origin/workshop
```

A teammate's agent picked up this ticket overnight:

> **Compute order totals in integer cents.** Money as `double` picks up rounding errors. `PricingService` should work in cents; the API keeps returning dollars.

Its summary says: *"Done. PricingService now uses cents. All tests pass."* The change is in `tasks/task-3-agent-change.patch`. Apply it:

```bash
git apply tasks/task-3-agent-change.patch
```

```bash
./gradlew test
```

(In IntelliJ IDEA: **Git | Patch | Apply Patch…** does the same.)

The tests are green. Would you merge it? You have five minutes:

1. Find what's wrong. Use the IDE, not your eyes: Find Usages on what changed, and a close look at what happened to the tests.
2. Fix it, yourself or with an agent, and make the tests prove it.
3. Run the tests and commit.

Your Task 1 and Task 2 work is still on the `workshop` branch: `git switch workshop` takes you back.

## If you have time: ask for a second opinion

Give an agent this prompt:

```text
Do a security review of the backend. List what you find, most serious first. Don't fix anything.
```

Then check its top finding yourself in the code.

---

A reference solution for all tasks is on the `solution` branch.
