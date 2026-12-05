# Workshop setup

Set up your laptop for "Delegate to Agents and Ship with Confidence with JetBrains Air in IDEs". It takes about 15 minutes. You need three things: IntelliJ IDEA with Air, this repository, and Air Gateway.

Not coding today? You don't need any of this. Sit with a developer and follow along on their screen and the big screen.

AI credits are provided for the workshop. You don't need a paid AI subscription or API keys.

## 1. IntelliJ IDEA with Air

1. Install **IntelliJ IDEA 2026.3 or later**: https://www.jetbrains.com/idea/download/ (the free version is enough).
2. Air is built into IntelliJ IDEA 2026.3. Open it from the right-hand toolbar. If it isn't there, install it from https://plugins.jetbrains.com/plugin/33314-air/
3. Sign in to your JetBrains Account in the IDE with the email you registered with, and check that Air shows the **Air UAE Workshop 2026** organization.

## 2. This repository

You need Git, Node.js 22.18 or later (or Node.js 24) and any recent JDK. The build downloads Java 21 by itself the first time.

```bash
git clone -b workshop https://github.com/varsy/pizza-world-workshop.git
cd pizza-world-workshop/frontend && npm ci
cd .. && ./gradlew test
```

On Windows, use `gradlew.bat test`.

Then open the `pizza-world-workshop` folder in IntelliJ IDEA.

**Quick check:** run `npm run dev` in the `frontend` folder and open http://localhost:3000. You should see the Pizza World menu. The app works without the backend running.

## 3. Air Gateway

Air Gateway is a small command-line tool (`central`) that runs Claude Code, Codex, Junie CLI or Antigravity CLI on the workshop credits.

1. Install it:
   - macOS / Linux: `curl -fsSL https://central-cli.labs.jb.gg/install.sh | bash`
   - Windows (PowerShell): `irm https://central-cli.labs.jb.gg/install.ps1 | iex`
2. Check the version with `central --version`. You need 2.12.0 or later; run `central update` if yours is older.
3. Run `central login`, sign in with the email you registered with and pick **Air UAE Workshop 2026**.
4. Check with `central status` and `central limit`. You should see the workshop organization and its credits.
5. Antigravity only: run `central add antigravity` once.

During the workshop you start your agent with `central run claude` (or `codex`, `junie`, `antigravity`). This routes only that session through the workshop organization and leaves your agent's own settings alone.

## You're ready when

- [ ] IntelliJ IDEA opens Air, signed in to Air UAE Workshop 2026
- [ ] `npm ci` and `./gradlew test` finished, and the app opens at http://localhost:3000
- [ ] `central status` shows the workshop organization

Stuck? Raise a hand and one of us will come to your table. The tasks are in [TASKS.md](TASKS.md).
