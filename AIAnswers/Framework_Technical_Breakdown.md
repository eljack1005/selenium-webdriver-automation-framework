# Enterprise Test Automation Framework (TAF)
## Technical Architecture Breakdown & Onboarding Guide

> **Author:** Principal QA Architect  
> **Target Audience:** Core Automation Engineers, SDETs, DevOps/Platform Teams, Technical Stakeholders  
> **Status:** Active / Production-Ready Core Architecture  
> **Target Platforms:** Web Applications (Cross-Browser, Responsive), Headless Execution, Selenium Grid / Containerized Distributed Clusters  

---

## 1. High-Level Overview

The **TAF (Test Automation Framework)** is an enterprise-grade, Java 25-based test automation platform engineered to deliver reliable, highly maintainable, and scalable end-to-end (E2E) testing across modern web applications. Built upon a decoupled multi-layered architecture combining **Selenium WebDriver 4**, **TestNG**, and **Allure Reporting**, its design emphasizes complete thread isolation for parallel execution (`ThreadLocal`), resilient dynamic synchronization strategies that eliminate flaky tests, and seamless cross-browser testing across local and remote containerized Selenium Grid nodes. By centralizing configuration, media diagnostics (automatic failure screenshots and screen video recording), and structured assertions into pluggable utility engines, the framework empowers cross-functional teams to author clean, readable tests while delivering deep execution visibility to stakeholders.

---

## 2. Core Components Breakdown

The framework is organized into decoupled, single-responsibility layers adhering to SOLID design principles. The table and detailed sections below break down every tier of the system.

### Architectural Matrix

| Layer / Component | Purpose | Primary Responsibility | Key Technologies & Classes |
| :--- | :--- | :--- | :--- |
| **Test Layer** | Test orchestrator and business specification harness | Defines test scenarios, manages lifecycle hooks (`@BeforeMethod`, `@AfterMethod`), executes hard and soft verifications, and drives execution suites. | • TestNG 7.12.0<br>• [`BaseTest`](file:///src/test/java/com/AutomationExercises/tests/BaseTest.java)<br>• [`AutomationExercisesTest`](file:///src/test/java/com/AutomationExercises/tests/AutomationExercisesTest.java) |
| **Business / Abstraction Layer** | Encapsulates UI structure, element locators, and user journeys | Implements Page Object Model (POM) and Component Object Model. Enforces mandatory page load synchronization upon object construction and exposes fluent action methods. | • Page Object Pattern<br>• [`BasePage`](file:///src/main/java/com/AutomationExercises/pages/BasePage.java)<br>• [`NavigationBar`](file:///src/main/java/com/AutomationExercises/pages/components/NavigationBar.java)<br>• Application Pages (`HomePage`, `LoginPage`, etc.) |
| **Core Engine / Action Utilities** | Driver creation, thread confinement, fluent action wrappers, and wait strategies | Provides thread-safe `WebDriver` lifecycle management, automated JS-click fallbacks for intercepted elements, cross-platform inputs, and resilient explicit waits for SPAs. | • Selenium WebDriver 4.45.0<br>• [`DriverFactory`](file:///src/main/java/com/AutomationExercises/drivers/DriverFactory.java)<br>• [`DriverManager`](file:///src/main/java/com/AutomationExercises/drivers/DriverManager.java)<br>• [`BrowserOptionsBuilder`](file:///src/main/java/com/AutomationExercises/drivers/BrowserOptionsBuilder.java)<br>• [`WaitManager`](file:///src/main/java/com/AutomationExercises/utils/WaitManager.java)<br>• [`BrowserActions`](file:///src/main/java/com/AutomationExercises/utils/actions/BrowserActions.java)<br>• [`ElementActions`](file:///src/main/java/com/AutomationExercises/utils/actions/ElementActions.java) |
| **Configuration & Environment Layer** | Centralized, type-safe settings and multi-source property management | Loads and caches modular properties files on class startup. Exposes typed getters for environment URLs, grid options, wait timeouts, and database credentials. | • Java Properties & I/O<br>• [`ConfigManager`](file:///src/main/java/com/AutomationExercises/utils/ConfigManager.java)<br>• `config.properties`<br>• `grid.properties`<br>• `waits.properties`<br>• `db.properties` |
| **Data Layer** | Externalized test data parsing and file-system automation | Parses structured test inputs from JSON and Excel for data-driven testing; provides robust OS-agnostic file management, cleanup, and download polling. | • Jackson Databind 2.18.0<br>• Apache POI 5.3.0<br>• [`JsonReader`](file:///src/main/java/com/AutomationExercises/utils/datareaders/JsonReader.java)<br>• [`ExcelReader`](file:///src/main/java/com/AutomationExercises/utils/datareaders/ExcelReader.java)<br>• [`PropertiesReader`](file:///src/main/java/com/AutomationExercises/utils/datareaders/PropertiesReader.java)<br>• [`FileIOUtils`](file:///src/main/java/com/AutomationExercises/utils/FileIOUtils.java) |
| **Validation & Assertion Layer** | Standardized test assertion logging and soft validation | Standardizes assertion failure diagnostics, attaches verification outcomes to Allure steps, and supports thread-safe soft assertions that batch verifications. | • TestNG Assert & SoftAssert<br>• Allure `@Step`<br>• [`VerificationHelper`](file:///src/main/java/com/AutomationExercises/validation/VerificationHelper.java)<br>• [`SoftVerificationHelper`](file:///src/main/java/com/AutomationExercises/validation/SoftVerificationHelper.java)<br>• [`AbstractVerificationHelper`](file:///src/main/java/com/AutomationExercises/validation/AbstractVerificationHelper.java) |
| **Reporting & Diagnostics Layer** | Test telemetry, rich media capture, historical trends, and report compilation | Intercepts suite and test lifecycle events to capture screenshots on failure, records full-motion AVI video, generates Allure metadata, and serves interactive HTML dashboards. | • Allure TestNG 2.24.0<br>• Monte Media Screen Recorder<br>• Log4j2 2.26.1 (Rolling file + console)<br>• Java SPI (`META-INF/services`)<br>• [`TestExecutionListener`](file:///src/main/java/com/AutomationExercises/customListener/TestExecutionListener.java)<br>• [`ScreenshotManager`](file:///src/main/java/com/AutomationExercises/utils/mediaCapture/ScreenshotManager.java)<br>• [`VideoRecorderManager`](file:///src/main/java/com/AutomationExercises/utils/mediaCapture/VideoRecorderManager.java)<br>• [`AllureReportGenerator`](file:///src/main/java/com/AutomationExercises/utils/report/AllureReportGenerator.java)<br>• [`AllureEnvironmentManager`](file:///src/main/java/com/AutomationExercises/utils/report/AllureEnvironmentManager.java) |

---

### Detailed Component Analysis

#### 1. Test Layer (`com.AutomationExercises.tests`)
- **`BaseTest`**: Serves as the foundational superclass for all test classes. Uses `@BeforeMethod` with `@Parameters` (`browserName`, `headless`) to instantiate a fresh, isolated `WebDriver` session via `DriverFactory`, registers it to `DriverManager`, and attaches fluent `BrowserActions` and `ElementActions` helper instances. Uses `@AfterMethod` to cleanly invoke `driver.quit()` and unload the current thread from `DriverManager`.
- **Test Implementation Classes** (e.g., `AutomationExercisesTest`): Clean, declarative test methods focused entirely on the user journey and assertions. Tests interact with the browser exclusively through page objects or fluent action helpers (`browser.navigateTo(...)`, `actions.selectByVisibleText(...)`).

#### 2. Business / Abstraction Layer (`com.AutomationExercises.pages`)
- **`BasePage`**: Abstract base class requiring all page objects to implement `protected abstract void waitForPageLoad()`. This architectural contract guarantees that no interaction occurs before the page's critical DOM elements have stabilized, resolving race conditions.
- **Component Objects** (e.g., `NavigationBar`): Encapsulates global reusable components across the application (e.g., header, navigation menus, footer) rather than duplicating locators across individual pages.
- **Fluent Page Objects** (e.g., `LoginPage`, `HomePage`): Return the next appropriate page object upon navigation actions (e.g., `clickSignupLoginLink()` returns `LoginPage`), facilitating readable method chaining.

#### 3. Core Engine & Utilities (`com.AutomationExercises.drivers`, `com.AutomationExercises.utils`)
- **`DriverManager`**: Maintains a private static `ThreadLocal<WebDriver>`. Ensures that concurrent threads running in parallel never experience shared-state collision or driver leakage.
- **`DriverFactory` & `BrowserOptionsBuilder`**: Reads browser specifications (`CHROME`, `FIREFOX`, `EDGE`) and headless flags from properties or runtime parameters. Applies modern flags (`--headless=new`, `--no-sandbox`, `--disable-dev-shm-usage`, `--window-size=1920,1080`). Seamlessly routes session creation to either a local binary driver or a remote `RemoteWebDriver` connected to a Dockerized Selenium Grid (`run.on.grid=true`).
- **`WaitManager`**: Replaces fragile `Thread.sleep()` with configurable `WebDriverWait` polling (default: 10s timeout, 500ms polling). Explicitly ignores `NoSuchElementException` and `StaleElementReferenceException` during polling to accommodate dynamic Single Page Applications (React, Angular). Wraps Selenium timeout exceptions into clear, descriptive `FrameworkException` messages.
- **`ElementActions` & `BrowserActions`**: High-level fluent wrappers:
  - `ElementActions`: Provides automatic fallback from native clicks to JavaScript clicks (`jsClick`) if an `ElementClickInterceptedException` occurs. Implements OS-aware text clearing (using `Command+A` on macOS vs `Ctrl+A` on Windows/Linux) and handles dropdowns, hover, context-clicks, and drag-and-drop.
  - `BrowserActions`: Manages page state (`document.readyState == 'complete'`), tab/window switching with automatic tracking of the original window handle (`switchToNewTab()`, `switchToOriginalWindow()`), iframe context traversal, alerts, cookies, and resizing.

#### 4. Configuration & Environment Management (`com.AutomationExercises.utils.ConfigManager`)
- **Eager Singleton Loading**: Automatically parses four modular configuration files on class initialization:
  - `config.properties`: Target environment URL (`env.url`), headless flags, reporting switches.
  - `grid.properties`: Remote Selenium Grid hub URL, thread pool settings.
  - `waits.properties`: Explicit wait durations, page load limits, script timeouts, and polling frequencies.
  - `db.properties`: Database connectivity parameters (`db.url`, credentials).
- **Strictly Typed Retrieval**: Methods like `getIntProperty(key)` and `getBooleanProperty(key)` parse values cleanly (interpreting `"true"`, `"yes"`, `"1"`, and `"on"` as true) and provide descriptive errors if a required key is missing.

#### 5. Data Layer (`com.AutomationExercises.utils.datareaders`, `FileIOUtils`)
- **`JsonReader`**: Utilizes Jackson `ObjectMapper` to deserialize test datasets directly into strongly typed Java POJOs (`readPojo`) or collections of maps (`readList`).
- **`ExcelReader`**: Leverages Apache POI `WorkbookFactory` and `DataFormatter` to convert spreadsheet sheets (`.xlsx`) into standard `Object[][]` matrices, ready for TestNG `@DataProvider` injection.
- **`PropertiesReader`**: Implements a `ConcurrentHashMap` cache over property files, preventing redundant disk I/O when reading localized datasets.
- **`FileIOUtils`**: Handles directory creation, recursive folder cleaning, operating system detection (`isWindows()`, `isMac()`, `isLinux()`), path resolution, and asynchronous download synchronization with file size stabilization polling.

#### 6. Validation & Assertion Layer (`com.AutomationExercises.validation`)
- **Unified Diagnostic Formatting**: Formats failures consistently:  
  `[Verification Failed] | Message: <label> | Expected: [<val>] | Actual: [<val>]`
- **`VerificationHelper` (Hard Assertions)**: Wraps TestNG assertions with instant log output (`✅ PASS` / `❌ FAIL`) and Allure `@Step` annotations, giving visibility into passing assertions within the Allure test timeline.
- **`SoftVerificationHelper` (Soft Assertions)**: Employs a `ThreadLocal<SoftAssert>` container to allow tests to record multiple UI verification checks in a single run without halting early. The calling test triggers `verifyAll()` at the end of the test step.

#### 7. Reporting & Diagnostics Layer (`com.AutomationExercises.customListener`, `mediaCapture`, `report`)
- **SPI Auto-Registration**: Registered via Java ServiceLoader in `src/main/resources/META-INF/services/org.testng.ITestListener`, meaning `TestExecutionListener` is automatically active across all test executions without requiring manual XML configuration.
- **Intelligent Media Capture**:
  - **Screenshots**: Automatically triggered on failure via `ScreenshotManager`, saving PNG files to `target/screenshots` and injecting them into the Allure report via `AllureAttachmentManager.attachScreenshot`.
  - **Video Recording**: When `video.recording.enabled=true`, `VideoRecorderManager` records a full-motion `.avi` video of the test via Monte Media Library. If the test passes, the video is deleted to save storage. If the test fails, the video is preserved and attached directly into the Allure report.
- **Report Generation & Persistent History**:
  - `AllureEnvironmentManager`: Dynamically exports execution context (OS name/version/architecture, Java version/vendor, active Browser, environment URL) to `target/allure-results/environment.properties`.
  - `AllureReportGenerator`: Backups historical test run analytics to `allure-history/` and injects them back into subsequent runs, providing trend charts (Pass/Fail history, Flakiness metrics) before launching an asynchronous local Allure server.
- **Structured Logging (`LogManager`)**: Log4j2 configuration with dual appenders: formatted console output and a size-and-time rolled compressed file (`logs/application-%d{yyyy-MM-dd}-%i.log.gz`).

---

## 3. End-to-End Execution Flow (Chronological)

The complete lifecycle of a test run progresses through five distinct stages:

```
[1. Trigger & Setup] ➔ [2. Driver Init] ➔ [3. Test Execution & Checks] ➔ [4. Teardown & Diagnostics] ➔ [5. Report Aggregation]
```

### Stage 1: Trigger & Setup
1. **Invocation**: A developer triggers a local run (`mvn clean test`, IDE runner) or a CI/CD pipeline (GitHub Actions, GitLab CI, Jenkins) initiates execution.
2. **Environment & Configuration Loading**:
   - The JVM loads `ConfigManager` via its static initializer.
   - The class loader scans `src/main/resources` and parses `config.properties`, `grid.properties`, `waits.properties`, and `db.properties` into in-memory properties.
   - System properties and CLI parameters (e.g., `-Dbrowser.type=FIREFOX`, `-Dbrowser.headless=true`) override defaults.
3. **SPI Listener Discovery**:
   - TestNG boots up and detects `src/main/resources/META-INF/services/org.testng.ITestListener`.
   - TestNG automatically instantiates and binds `TestExecutionListener` to the execution context.
   - `TestExecutionListener.onStart(ISuite)` logs the initiation of the test suite.

### Stage 2: Driver & Client Initialization
1. **Method Level Setup**: TestNG invokes `BaseTest.setUp(browserName, headless)` before each `@Test` method.
2. **Driver Instantiation**:
   - `BaseTest` queries `DriverFactory.createDriver(...)`.
   - `BrowserOptionsBuilder` builds browser-specific capability configurations (e.g., `--headless=new`, window size 1920x1080).
   - If `run.on.grid=true`, a `RemoteWebDriver` session is requested from the Selenium Grid Hub URL.
   - If `run.on.grid=false`, a local driver instance (`ChromeDriver`, `FirefoxDriver`, or `EdgeDriver`) is spawned.
3. **Thread-Confinement Binding**:
   - The active `WebDriver` is registered with `DriverManager.setDriver(driver)`, storing it safely within the current thread's `ThreadLocal` context.
4. **Action Helper Binding**:
   - Thread-isolated instances of `BrowserActions` and `ElementActions` are instantiated and assigned to protected references accessible by the test method.
5. **Media Recording Initialization**:
   - `TestExecutionListener.onTestStart(ITestResult)` fires.
   - If `video.recording.enabled=true` and a display is available, `VideoRecorderManager.startRecording(testName)` initializes a Monte ScreenRecorder recording to `target/videos/<testName>.avi`.

### Stage 3: Test Execution & Lifecycle
1. **Page Navigation & Synchronization**:
   - The test method invokes `browser.navigateTo(envUrl)`.
   - `BrowserActions` issues `driver.get(url)` and immediately synchronizes using `waitForPageToLoad()` by executing `return document.readyState == 'complete'`.
2. **Page Object Interaction**:
   - The test instantiates or receives Page Objects (e.g., `NavigationBar`).
   - The constructor of `BasePage` executes `waitForPageLoad()`, ensuring required elements (e.g., `HOME_LINK`) are visible before any action proceeds.
3. **Fluent Action Execution**:
   - Actions like `actions.selectByVisibleText(...)` or `actions.click(...)` query `WaitManager`.
   - `WaitManager` evaluates `ExpectedConditions`, transparently ignoring `NoSuchElementException` and `StaleElementReferenceException` until conditions match or the timeout expires.
   - If an element click is intercepted, `ElementActions` automatically recovers by executing `jsClick` via `JavascriptExecutor`.
4. **Verifications & Assertions**:
   - Hard assertions executed via `VerificationHelper.verifyEquals(...)` log execution outcomes with emojis (`✅ PASS` / `❌ FAIL`) and create entries in the Allure step hierarchy.
   - Soft assertions executed via `SoftVerificationHelper` record non-fatal discrepancies into a thread-safe container, failing the test only when `verifyAll()` is invoked.

### Stage 4: Teardown & Cleanup
1. **Listener Evaluation**:
   - **On Test Success (`onTestSuccess`)**:
     - `TestExecutionListener` logs `✅ PASS`.
     - `VideoRecorderManager.stopRecording()` finalizes the recording.
     - The video file in `target/videos/` is deleted from disk to optimize storage.
   - **On Test Failure (`onTestFailure`)**:
     - `TestExecutionListener` logs `❌ FAIL` with the full stack trace.
     - `ScreenshotManager.captureFullPageAsBytes(driver)` captures the viewport and saves a PNG to `target/screenshots/`.
     - `AllureAttachmentManager.attachScreenshot(...)` attaches the screenshot byte stream directly into the Allure report payload.
     - `VideoRecorderManager.stopRecording()` halts recording and `AllureAttachmentManager.attachVideo(...)` binds the recorded `.avi` video to the test report.
2. **Driver Teardown**:
   - `BaseTest.tearDown()` executes.
   - Retrieves the thread driver via `DriverManager.getDriver()`.
   - Executes `driver.quit()`.
   - Invokes `DriverManager.unload()` to purge the `ThreadLocal` reference, preventing memory leaks in worker thread pools.

### Stage 5: Aggregation & Publishing
1. **Suite Completion**:
   - `TestExecutionListener.onFinish(ISuite)` executes.
   - Gathers host runtime details (OS name/architecture, Java version, browser type, tested URL) and calls `AllureEnvironmentManager.generateEnvironmentFile(...)`, writing `target/allure-results/environment.properties`.
2. **Report Compilation & Trend Synchronization**:
   - `AllureReportGenerator.generateAndServeReport()` (or `mvn allure:report`) executes.
   - Historical test trends located in `allure-history/` are merged into `target/allure-results/history/`.
   - The Allure Maven plugin compiles raw JSON/XML execution artifacts into an interactive single-page HTML report under `target/site/allure-maven-plugin/`.
   - Updated trend analytics are synced back into `allure-history/` for subsequent test cycles.
3. **CI/CD Notification (Extensible Hook)**:
   - Pipeline artifacts (Allure HTML reports, failure screenshots, video recordings) are published to CI storage (GitHub Pages, AWS S3, Jenkins Artifacts).
   - Slack/Microsoft Teams webhooks post execution summaries (Pass Rate, Failed Tests, Direct Report Link).

---

## 4. Framework Architecture Diagrams

### System Architecture Flowchart
The diagram below illustrates the structural relationships between the layers, data sources, and reporting mechanisms:

```mermaid
flowchart TD
    subgraph Config_And_Data["Configuration & Data Tier"]
        CP[config.properties]
        GP[grid.properties]
        WP[waits.properties]
        DP[db.properties]
        TD_JSON[(user.json / users.json)]
        TD_XLSX[(test_data.xlsx)]
        
        CM[ConfigManager]
        JR[JsonReader]
        ER[ExcelReader]
        
        CP --> CM
        GP --> CM
        WP --> CM
        DP --> CM
        TD_JSON --> JR
        TD_XLSX --> ER
    end

    subgraph Core_Engine["Core Driver & Utilities Engine"]
        DF[DriverFactory]
        DM[DriverManager - ThreadLocal]
        BOB[BrowserOptionsBuilder]
        WM[WaitManager]
        BA[BrowserActions]
        EA[ElementActions]
        
        CM -->|Browser, Grid, Timeouts| DF
        BOB --> DF
        DF -->|Instantiates| DM
        DM -->|Supplies WebDriver| BA
        DM -->|Supplies WebDriver| EA
        WM -->|Synchronizes| BA
        WM -->|Synchronizes| EA
    end

    subgraph Business_Layer["Page Object & Abstraction Tier"]
        BP[BasePage\n+waitForPageLoad]
        NB[NavigationBar Component]
        Pages[Application Pages\nHomePage, LoginPage, etc.]
        
        BP --> NB
        BP --> Pages
        EA -->|DOM Actions| BP
        BA -->|Page & Window Actions| BP
    end

    subgraph Test_Harness["Execution & Verification Tier"]
        BT[BaseTest\n@BeforeMethod / @AfterMethod]
        TC[Test Cases\nAutomationExercisesTest]
        VH[VerificationHelper\nHard Assertions]
        SVH[SoftVerificationHelper\nThreadLocal Soft Assertions]
        
        JR -.->|Data Injection| TC
        ER -.->|DataProviders| TC
        BT --> TC
        Pages -->|Returns Page State| TC
        TC -->|Validates| VH
        TC -->|Validates| SVH
    end

    subgraph Diagnostics_And_Reporting["Diagnostics, Media & Reporting"]
        TEL[TestExecutionListener\nITestListener & ISuiteListener]
        SM[ScreenshotManager]
        VRM[VideoRecorderManager]
        AEM[AllureEnvironmentManager]
        AAM[AllureAttachmentManager]
        ARG[AllureReportGenerator]
        AR[(Allure Results & History)]
        L4J[Log4j2 Logger\nConsole + Rolling File]
        
        TEL -->|On Test Start| VRM
        TEL -->|On Test Failure| SM
        TEL -->|On Test Success| VRM
        TEL -->|On Suite Finish| AEM
        
        SM -->|Failure Screenshot| AAM
        VRM -->|Failure Video| AAM
        VH -->|Step Logging| AAM
        
        AAM --> AR
        AEM --> AR
        AR --> ARG
        ARG -->|mvn allure:serve| Dash[Interactive Allure Dashboard]
    end

    TC -.->|Logs Events| L4J
    TEL -.->|Listens via SPI| TC
```

---

### Runtime Execution Sequence Diagram
The diagram below details the chronological message exchange across classes during a typical test run:

```mermaid
sequenceDiagram
    autonumber
    participant CLI as Maven / CI Runner
    participant SPI as TestExecutionListener (SPI)
    participant BaseTest as BaseTest
    participant Factory as DriverFactory & DriverManager
    participant Test as Test Method (@Test)
    participant Page as Page Object (BasePage)
    participant Actions as ElementActions / WaitManager
    participant Browser as Browser (Local / Grid)
    participant Media as Screenshot & Video Managers
    participant Report as Allure Report Engine

    CLI->>SPI: Bootstrap Suite (onStart)
    CLI->>BaseTest: Trigger @BeforeMethod (setUp)
    BaseTest->>Factory: createDriver(browser, headless)
    Factory->>Browser: Launch Browser Session
    Factory->>Factory: Bind WebDriver to ThreadLocal
    BaseTest-->>Test: Helpers ready (browser, actions)
    
    SPI->>Media: onTestStart -> startRecording(testName)
    Media-->>Browser: Begin AWT/Monte Screen Recording

    Test->>Page: Navigate & instantiate page
    Page->>Actions: waitForPageLoad()
    Actions->>Browser: Poll document.readyState == 'complete'
    
    Test->>Page: User Journey (e.g. select dropdown, click submit)
    Page->>Actions: selectByVisibleText(locator, value)
    Actions->>Actions: WaitManager.waitForVisibility(locator)
    Actions->>Browser: Interact with WebElement
    
    alt Assertion Succeeded
        Test->>Test: VerificationHelper.verifyEquals(actual, expected)
        Test-->>Report: Record ✅ PASS Step
        CLI->>SPI: onTestSuccess
        SPI->>Media: stopRecording()
        Media->>Media: Delete temporary .avi recording
    else Assertion or Action Failed (Exception)
        Browser-->>Actions: TimeoutException or ElementNotFound
        Actions-->>Test: Throw FrameworkException / AssertionError
        CLI->>SPI: onTestFailure(ITestResult)
        SPI->>Media: captureFullPageAsBytes(driver)
        Media-->>SPI: Raw Screenshot Bytes
        SPI->>Report: AllureAttachmentManager.attachScreenshot()
        SPI->>Media: stopRecording()
        SPI->>Report: AllureAttachmentManager.attachVideo(videoPath)
    end

    CLI->>BaseTest: Trigger @AfterMethod (tearDown)
    BaseTest->>Factory: driver.quit()
    Factory->>Browser: Terminate Browser Session
    BaseTest->>Factory: DriverManager.unload() (Purge ThreadLocal)

    CLI->>SPI: onFinish(ISuite)
    SPI->>Report: AllureEnvironmentManager.generateEnvironmentFile()
    CLI->>Report: AllureReportGenerator.generateAndServeReport()
    Report-->>CLI: Compile HTML Dashboard & Trends
```

---

## 5. Engineer Quick-Start & Onboarding Guide

### Prerequisites
- **JDK**: Java 25 installed and configured on your `PATH`.
- **Maven**: Version 3.9+ installed.
- **Browsers**: Google Chrome, Mozilla Firefox, or Microsoft Edge installed locally.

### Key Commands

```bash
# 1. Run all tests in headless mode (default configured in config.properties)
mvn clean test

# 2. Run tests overriding browser and headless state via CLI
mvn test -Dbrowser.type=FIREFOX -Dbrowser.headless=false

# 3. Run tests against a Selenium Grid instance
mvn test -Drun.on.grid=true -Dgrid.url=http://grid-server:4444/wd/hub

# 4. Generate and launch the interactive Allure Report dashboard
mvn allure:serve

# 5. Compile static Allure report with historical trend retention
mvn allure:report
```

### Authoring Your First Test

```java
package com.AutomationExercises.tests;

import com.AutomationExercises.pages.components.NavigationBar;
import com.AutomationExercises.validation.VerificationHelper;
import org.testng.annotations.Test;

public class SampleUserJourneyTest extends BaseTest {

    @Test(description = "Verify user can access login page from top navigation")
    public void testNavigationToLogin() {
        // 1. Navigate to target URL
        browser.navigateTo("https://automationexercise.com");

        // 2. Interact with component/page
        NavigationBar navBar = new NavigationBar(DriverManager.getDriver());
        navBar.clickSignupLoginLink();

        // 3. Verify outcomes using standardized assertion helper
        VerificationHelper.verifyTrue(browser.getCurrentUrl().contains("login"), 
            "Verify browser redirected to login endpoint");
    }
}
```

---

### Architectural Highlights Summary
1. **Thread Confinement**: Complete thread safety via `ThreadLocal<WebDriver>` and `ThreadLocal<SoftAssert>`.
2. **Zero-Configuration SPI Listeners**: Test execution listeners automatically register via Java ServiceLoader.
3. **Resilient Synchronization**: Dynamic explicit waiting (`WaitManager`) eliminates brittle sleeps and handles SPA re-rendering gracefully.
4. **Automated Media Forensics**: Full-page screenshots and full-motion video recordings generated automatically on failure, keeping disk usage lean by discarding passed runs.
5. **Historical Reporting**: Persistent trend analytics merged automatically across consecutive Allure test executions.

