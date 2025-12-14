# WebTableToCSVAutomation

Automation framework using Java 17, Playwright, and TestNG to scrape market data from a web table and export selected columns to CSV. Configuration is driven by YAML with system property overrides, and logging is via SLF4J Simple.

## Tech Stack
- Java 17, Maven
- Playwright for Java
- TestNG
- Jackson (YAML, Databind, JSR-310)
- SLF4J 1.7.36 + slf4j-simple (console logging)
- Apache Commons CSV

## Project Structure
```
.
├─ pom.xml
├─ testng.xml
├─ src
│  ├─ main
│  │  ├─ java
│  │  │  └─ com/handlewebtable
│  │  │     ├─ core
│  │  │     │  ├─ BrowserManager.java
│  │  │     │  └─ ConfigManager.java
│  │  │     ├─ listeners
│  │  │     │  └─ Slf4jTestListener.java
│  │  │     ├─ models
│  │  │     │  └─ Config.java
│  │  │     ├─ pages
│  │  │     │  ├─ BasePage.java
│  │  │     │  └─ MarketDataPage.java
│  │  │     └─ utilities
│  │  │        └─ CSVWriter.java
│  │  └─ resources
│  │     └─ config
│  │        └─ envsettings.yml
│  └─ test
│     └─ java
│        └─ com/handlewebtable/tests
│           ├─ BaseTest.java
│           └─ MarketDataPageTests.java
└─ target (build artifacts, reports, exports)
```

## Configuration
Primary configuration lives in `src/main/resources/config/envsettings.yml` and is loaded via `ConfigManager`.

Overridable keys via system properties (examples):
- `baseUrl=https://example`
- `browser.name=chrome|chromium|msedge|firefox|webkit`
- `browser.headless=true|false`
- `browser.slowMoMs=50`
- `timeouts.loadMs=45000`
- `timeouts.locatorMs=15000`
- `csv.outputDir=./target/exports`
- `csv.filePrefix=market_data`
- `logging.level=TRACE|DEBUG|INFO|WARN|ERROR`

Maven Surefire already sets sane defaults for local runs in `pom.xml` under `<systemPropertyVariables>`.

## Install Browsers (one-time)
Playwright requires browser binaries. Run:

```powershell
mvn -q exec:java -Dexec.mainClass=com.microsoft.playwright.CLI -Dexec.args=install
```

## How to Run
- Run all tests with defaults:
```powershell
mvn test
```

- Run the TestNG suite XML explicitly (uses `testng.xml` at project root):
```powershell
mvn -Dsurefire.suiteXmlFiles=testng.xml test
```

- Override settings at runtime (examples):
```powershell
mvn test -Dbrowser.headless=true -Dbrowser.name=chromium -Dlogging.level=DEBUG
```

## What the Tests Do
The test `MarketDataPageTests.scrapeAndExportMarketData`:
- Launches a browser and navigates to `baseUrl` (from YAML or overrides)
- Scrapes selected columns (Low, High, Last, Weight Avg.) from the market data table
- Writes rows to a timestamped CSV (default: `target/market-data/market_data_yyyyMMdd_HHmmss.csv`)
- Asserts the CSV file was created and is non-empty

Note: The framework also supports a configurable CSV export directory via YAML (`csv.outputDir`). The example test writes under `target/market-data/` for demonstration.

## Logging
- Binding: SLF4J 1.7.36 with `slf4j-simple` prints to console.
- Level source: `Slf4jTestListener` reads `logging.level` from YAML at suite start and configures `SimpleLogger`.
- You can also set the level from the command line:
```powershell
mvn test -Dorg.slf4j.simpleLogger.defaultLogLevel=debug
```
- To include timestamps and format, ensure these system properties are present (already added in the POM for tests):
    - `org.slf4j.simpleLogger.showDateTime=true`
    - `org.slf4j.simpleLogger.dateTimeFormat=yyyy-MM-dd HH:mm:ss.SSS`

## Parallelism
`testng.xml` currently sets `parallel="false"`. Browser and Playwright lifecycle is managed per-test-class in `BaseTest` (`@BeforeClass`/`@AfterClass`) with fresh contexts in `@BeforeMethod`. If you need parallel execution, consider:
- One `BrowserManager` per thread/test
- Avoid sharing `Page`/`BrowserContext` across threads

## Reports
Built-in TestNG reporters are disabled in `testng.xml` (only the custom SLF4J listener is active). If you need HTML/XML reports, we can re-enable TestNG reporters or integrate Allure/Extent.

## Troubleshooting
- NullPointerException in `beforeMethod` on `browserManager`:
    - Fixed by using class-scoped lifecycle (`@BeforeClass`/`@AfterClass`) so the same instance initializes and uses `browserManager`.
- No logs on console / SLF4J NOP warning:
    - Ensure `slf4j-simple` (1.7.36) is on the classpath.
    - Make sure no SLF4J 2.x API sneaks in; versions must match (API and binding 1.7.x).
- Browsers not found / timeouts opening browser:
    - Install browsers with the Playwright CLI command above.

## Extending
- Add new tests under `src/test/java/com/handlewebtable/tests` and include them in `testng.xml` (e.g., via `<classes>`).
- Add new page objects under `src/main/java/com/handlewebtable/pages`.
- Add/modify YAML fields in `envsettings.yml` and extend `Config` + `ConfigManager` accordingly.

## Quick Commands
```powershell
# Install browsers (one-time)
mvn -q exec:java -Dexec.mainClass=com.microsoft.playwright.CLI -Dexec.args=install

# Build without tests
mvn -DskipTests=true clean compile

# Run all tests
mvn test

# Run with TestNG suite file
mvn -Dsurefire.suiteXmlFiles=testng.xml test

# Example overrides
mvn test -Dbrowser.headless=true -Dlogging.level=DEBUG
```