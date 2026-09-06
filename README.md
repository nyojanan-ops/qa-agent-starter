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
