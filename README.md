# Pizza World: workshop copy

Sample app for the workshop **Delegate to Agents and Ship with Confidence with JetBrains Air in IDEs** (Agentic AI in Action, Dubai, 6 December 2026).

## Doing the workshop?

1. **Set up your laptop: [SETUP.md](SETUP.md).** About 15 minutes: IntelliJ IDEA with Air, this repository, Air Gateway.
2. **Do the tasks: [TASKS.md](TASKS.md).** Three tasks, with every command and prompt ready to copy and paste.

Get this branch:

```bash
git clone -b workshop https://github.com/varsy/pizza-world-workshop.git
```

Already cloned it? Get the latest task sheet:

```bash
git pull
```

## What's here

- Spring Boot 4 (Java 21) backend and a React 19 / Vite / TypeScript frontend.
- `AGENTS.md`: the team rules every agent reads.
- `SETUP.md`: how to set up your laptop.
- `TASKS.md`: the workshop tasks.
- `solution` branch: a reference solution for all tasks.

Run the app without the backend:

```bash
cd frontend && npm ci && npm run dev
```

Then open http://localhost:3000.
