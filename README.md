# SauceDemo Playwright E2E Suite

A real-time-style end-to-end test automation project built with **Playwright + JavaScript**,
targeting the public demo app [saucedemo.com](https://www.saucedemo.com) — no local
setup, Docker, or database needed for the app under test itself.

Uses the **Page Object Model (POM)** pattern so tests stay short and page structure
changes only require updates in one place.

## Project structure

```
saucedemo-playwright/
├── pages/                  # Page Object classes
│   ├── LoginPage.js
│   ├── InventoryPage.js
│   ├── CartPage.js
│   └── CheckoutPage.js
├── tests/                  # Test specs
│   ├── login.spec.js       # Auth: valid/invalid/locked-out/empty-field cases
│   ├── inventory.spec.js   # Sorting, add/remove from product grid, logout
│   ├── cart.spec.js        # Cart contents, add/remove
│   └── checkout.spec.js    # Full purchase flow, form validation, totals math
├── utils/
│   └── test-data.js        # Demo users, checkout info, product names
├── playwright.config.js
├── package.json
└── README.md
```

## Setup

Requires Node.js 18+.

```bash
npm install
npx playwright install          # downloads browser binaries (first time only)
```

## Running the tests

```bash
npm test                # headless, all 3 browsers (chromium, firefox, webkit)
npm run test:headed     # watch it run in a real browser window
npm run test:ui         # Playwright's interactive UI mode (great for debugging)
npm run test:debug      # step through with the Playwright inspector

npx playwright test tests/login.spec.js       # run a single file
npx playwright test -g "locked out"           # run tests matching a name
npx playwright test --project=chromium        # run a single browser
```

View the HTML report after a run:

```bash
npm run report
```

## What's covered

- **Login**: successful login, locked-out user, wrong password, required-field
  validation for username/password.
- **Inventory**: sort by price (low↔high) and name (A→Z), add/remove products and
  verify the cart badge count, logout via the burger menu.
- **Cart**: items added on the product grid show up in the cart, items can be
  removed from the cart page, empty-cart state.
- **Checkout**: full purchase flow end to end (login → add items → checkout →
  fill info → review totals → finish → confirmation), step-one required-field
  validation, totals math (subtotal + tax = total), cart clears after a
  completed order.

## Demo accounts used

SauceDemo ships with fixed test accounts (password `secret_sauce` for all):
`standard_user`, `locked_out_user`, `problem_user`, `performance_glitch_user`,
`error_user`, `visual_user`. Only `standard_user` and `locked_out_user` are
exercised here — swap in `utils/test-data.js` to write tests against the others
(e.g. `problem_user` intentionally has broken UI behavior, useful for practicing
failure-diagnosis).

## Extending this project

Good next steps if you want to grow this into a fuller portfolio piece:

- Add a GitHub Actions workflow (`.github/workflows/playwright.yml`) to run the
  suite on every push.
- Add visual regression tests against `visual_user` (intentionally has CSS bugs).
- Add API-level setup (SauceDemo has no public API, but this is a common next
  step on real projects — seed state via API instead of UI clicks).
- Parameterize checkout with multiple data sets using `test.describe.parallel`
  plus a data table.
## QA Test-Generation Agent
# QA Test-Generation Agent — Starter Project

An autonomous agent that opens a page in your app, decides what needs testing,
writes TestNG Page Object Model test classes, runs them, and fixes its own
mistakes before handing you working tests.

## How it fits together

```
Main.java
  └── builds a TestGenerationAgent (LangChain4j AiServices proxy)
        wired with three tool classes the LLM can call on its own:

  SeleniumTools   → see/act on the browser (navigate, read DOM, list elements, click, type)
  FileTools       → write generated .java test files, track what's already covered
  BuildTools      → compile + run a generated test via Maven, return pass/fail + errors

agent-memory/covered-scenarios.json  → simple running list of tested scenarios (avoids duplicates across runs)
src/test/java/com/qaagent/generated/ → where the agent writes its test files
```

The loop: **navigate → read page → check what's already covered → decide new
scenarios → write test → compile & run → fix on failure (up to 3 tries) →
record success → repeat until ~8 scenarios or the page is covered.**

## 1. Prerequisites

- Java 17+
- Maven
- Google Chrome installed (WebDriverManager auto-downloads the matching chromedriver — no manual setup)
- An OpenAI API key with function/tool-calling access (same key you already use for `gpt-4.1-mini`)
- A running target app to point the agent at — a real URL it can load (local dev server, staging, whatever you're testing)

## 2. Set up the project

```bash
# unzip/copy this starter folder, then from inside it:
mvn -q compile
```

If this is going into your **existing** Selenium project instead of standalone:
copy the three files in `tools/`, the `agent/TestGenerationAgent.java`, and
`Main.java` into your existing `src/main/java` tree, adjust the `package`
declarations to match your existing package name, and add the two
`langchain4j-*` dependencies (see `pom.xml`) to your existing `pom.xml`.

## 3. Set your API key

```bash
export OPENAI_API_KEY="sk-..."     # macOS/Linux
setx OPENAI_API_KEY "sk-..."       # Windows
```

## 4. Run it

```bash
mvn compile exec:java -Dexec.mainClass="com.qaagent.Main" \
  -Dexec.args="http://localhost:3000/login"
```

(If `exec:java` isn't wired up, add the `exec-maven-plugin` to `pom.xml`, or
just run `Main.main()` directly from your IDE with the URL as a program
argument.)

What happens:
1. Chrome opens and loads the URL.
2. The agent inspects the page and proposes test scenarios.
3. For each scenario it writes a file into `src/test/java/com/qaagent/generated/`.
4. It runs `mvn test -Dtest=<ClassName>` itself and reads the result.
5. On failure it retries (max 3x) with a fix; on success it logs the scenario
   to `agent-memory/covered-scenarios.json`.
6. It prints a summary when done.

## 5. Where to start narrow

Point it at **one page** first (e.g., your login form), not your whole app.
Full-app autonomous crawling (link discovery, handling auth, avoiding
destructive actions like a "Delete Account" button) is a bigger project to
tackle once this core loop is solid.

## 6. Guardrails already built in

- 8-scenario cap per run, 3-retry cap per scenario (in the agent's system prompt)
- 120-second timeout per `mvn test` invocation (`BuildTools`)
- Page source truncated to 8000 chars per read to control token usage (`SeleniumTools`)
- Coverage file prevents regenerating the same scenario on repeated runs

## 7. Natural next steps once this works

- Swap `OpenAiChatModel` for your local Ollama setup (LangChain4j has an
  `OllamaChatModel` with the same `@Tool` wiring — no other code changes needed)
- Add a tool for reading a Swagger/OpenAPI spec so the agent can generate API
  tests, not just UI tests
- Feed it a Jira ticket/user story as additional context in the prompt so
  generated tests map to actual requirements
- Replace the flat JSON coverage file with a small SQLite/embedded DB once
  the scenario list grows large
