# UI Test Lab: Selenium vs Playwright (Java)

The same UI tests written twice, once with Selenium and once with Playwright, against two apps:

| App | Where it runs | Why |
|---|---|---|
| **Spring PetClinic** | Locally, from `apps/spring-petclinic` (later: Docker + Postgres) | We own it: tests can create data, results are reproducible, and it gives us an app + DB for docker-compose and Kubernetes |
| **SauceDemo** (`https://www.saucedemo.com`) | Public internet | Zero setup, built for automation practice (`data-test` attributes) |

Stack: Java 17, Maven, JUnit 5, AssertJ, Selenium 4.52.0, Playwright 1.65.0.

```
.
├── pom.xml                 parent: versions + shared deps
├── selenium-tests/         Selenium suite
├── playwright-tests/       Playwright suite
└── apps/spring-petclinic/  app under test (git clone, not our code)
```

Each suite has the same layout and the **same test class and method names**:

```
src/test/java/com/lab/<selenium|playwright>/
├── core/        Config, browser setup, BaseTest, failure screenshots/traces
├── petclinic/   tests + pages/ (page objects)
└── saucedemo/   tests + pages/
```

## Prerequisites

- Java 17+ and Maven 3.6.3+
- Google Chrome (Selenium uses it; Selenium Manager fetches the matching chromedriver itself)
- Playwright downloads its own browsers into `~/Library/Caches/ms-playwright` on first run

## 1. Start PetClinic (needed for the `petclinic` tests)

```bash
cd apps/spring-petclinic && ./mvnw spring-boot:run
```

It serves http://localhost:8080 with an in-memory H2 database, so data resets on every restart.
Health check: http://localhost:8080/actuator/health

## 2. Run the tests

From the repo root:

| What | Command |
|---|---|
| Everything (both suites, both apps) | `mvn test` |
| One suite | `mvn test -pl selenium-tests` or `mvn test -pl playwright-tests` |
| One app | `mvn test -Dgroups=saucedemo` or `mvn test -Dgroups=petclinic` |
| Smoke tests only | `mvn test -Dgroups=smoke` |
| One class / one method | `mvn test -pl playwright-tests -Dtest=CheckoutTest` / `-Dtest=CheckoutTest#completesOrderEndToEnd` |
| Watch the browser | add `-DHEADLESS=false` |
| Other browser | `-DBROWSER=firefox` (Selenium: chrome, firefox; Playwright: chromium, firefox, webkit) |
| Less parallelism | `-Djunit.jupiter.execution.parallel.config.fixed.parallelism=1` |

Results: `*/target/surefire-reports/` (JUnit XML + text).

## Configuration

Every setting is read from `-DNAME=value`, then the `NAME` environment variable, then the default.
Environment variables are what Docker (`-e`) and Kubernetes (ConfigMap/Secret) will set later.

| Name | Default |
|---|---|
| `PETCLINIC_URL` | `http://localhost:8080` |
| `SAUCEDEMO_URL` | `https://www.saucedemo.com` |
| `SAUCE_USERNAME` / `SAUCE_PASSWORD` | `standard_user` / `secret_sauce` (public demo credentials) |
| `BROWSER` | `chrome` (Selenium), `chromium` (Playwright) |
| `HEADLESS` | `true` |
| `TIMEOUT_SECONDS` | `10` |

## Test inventory (identical in both suites)

| App | Class | Tests |
|---|---|---|
| PetClinic | `HomePageTest` | `showsWelcomeMessage` (smoke), `navigatesToEachSectionFromMenu` |
| PetClinic | `VetsPageTest` | `listsVetsWithTheirSpecialties`, `paginatesFiveVetsPerPage` |
| PetClinic | `FindOwnersTest` | `searchByLastNameListsAllMatches` (smoke), `uniqueLastNameOpensOwnerDetails`, `unknownLastNameShowsNotFound` |
| PetClinic | `OwnerTest` | `addOwnerShowsOwnerDetails`, `newOwnerCanBeFoundBySearch`, `invalidTelephoneShowsValidationError` |
| PetClinic | `PetAndVisitTest` | `addPetToOwner`, `bookVisitForPet` |
| PetClinic | `ErrorPageTest` | `crashLinkShowsFriendlyErrorPage` |
| SauceDemo | `LoginTest` | `validUserLandsOnProducts` (smoke), `lockedOutUserSeesError`, `wrongPasswordSeesError`, `logoutReturnsToLogin` |
| SauceDemo | `InventoryTest` | `showsSixProducts`, `sortsByPriceLowToHigh`, `sortsByNameZToA`, `productDetailMatchesListing` |
| SauceDemo | `CartTest` | `addingItemsUpdatesBadgeAndCart`, `removingItemEmptiesCart` |
| SauceDemo | `CheckoutTest` | `completesOrderEndToEnd` (smoke), `missingPostalCodeShowsError` |

25 tests per suite (13 PetClinic + 12 SauceDemo), 50 in total. `mvn test` without `-Dgroups=saucedemo` needs PetClinic running.

## When a test fails

Both suites write to `<suite>/target/failures/`:

- Selenium: `<Class>_<method>.png` + `.html` (page source)
- Playwright: `<Class>_<method>.png` + `.zip` trace. Open the trace (DOM, network, console, every step):

```bash
mvn -q -pl playwright-tests exec:java -Dexec.args="show-trace target/failures/<Class>_<method>.zip"
```

## Selenium vs Playwright: differences visible in this code

| | Selenium | Playwright |
|---|---|---|
| Waiting | Explicit `WebDriverWait` everywhere (`BasePage`), pages wait until loaded in their constructors | Actions auto-wait; `assertThat(locator)` retries until timeout, so page objects return `Locator`s |
| Isolation | New browser per test | One browser per class, new `BrowserContext` (cheap incognito profile) per test |
| Ambiguous locators | Silently uses the first match | Strict mode: fails if a locator matches more than one element |
| Clicking | Clicks at once, so it can land mid-way through a smooth scroll ("click intercepted"); `BasePage.click` scrolls instantly first | Waits until the element is visible, stable (not moving) and able to receive the click |
| Date inputs | `sendKeys` is locale-dependent, so we set the value with JavaScript | `fill("2026-01-31")` works |
| Drivers/browsers | Uses your installed Chrome; Selenium Manager fetches the driver | Downloads its own browser builds, pinned to the library version |
| Debugging | Screenshot + HTML | Trace viewer |
| Parallel safety | `WebDriver` per test instance | `Playwright` objects are not thread-safe: one per class, methods on one thread |
