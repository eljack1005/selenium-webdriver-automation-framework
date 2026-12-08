---
name: add-page-object
description: Add a new Selenium WebDriver 4 + TestNG + Allure Page Object class to com.AutomationExercises.pages using live DOM inspection
---

# Add Page Object Workflow

Follow these four phases sequentially when creating or populating a Page Object class in the `com.AutomationExercises` framework.

---

## Phase 1: Inputs & Scope

1. **Collect Required Inputs** before inspecting or writing code (ask the user if any are missing):
   - **Page class name**: PascalCase class name ending in `Page` (e.g., `HomePage`, `ProductsPage`, `CartPage`, `ContactUsPage`). Check whether a skeleton file already exists in `src/main/java/com/AutomationExercises/pages/`.
   - **Target URL or navigation entry point**: Direct URL (e.g., `https://www.automationexercise.com/products`) or the UI action/component path that navigates to it (e.g., `NavigationBar#clickProductsLink()`).
   - **User actions & elements to model**: Forms, buttons, cards, filters, modals, tables, and expected error/status banners.
2. **Check for Shared UI Components**:
   - Determine whether any section of the target UI is reused across multiple pages (such as headers, navigation menus, footers, or recurring modals).
   - Place or reuse shared components under package `com.AutomationExercises.pages.components` (extending `com.AutomationExercises.pages.BasePage`), following [`NavigationBar`](src/main/java/com/AutomationExercises/pages/components/NavigationBar.java).
   - Check [`NavigationBar`](src/main/java/com/AutomationExercises/pages/components/NavigationBar.java) for any `TODO` navigation stubs pointing to the new page and note whether its return type should be updated once the page class is implemented.

---

## Phase 2: Live DOM Inspection

1. **Navigate to the Target URL**:
   - **Primary**: Use the configured Browser MCP tool (or `browser` subagent) to open the live target URL and wait for the page to finish rendering.
   - **Fallback (if Browser MCP is unavailable)**: Use a temporary headless Selenium WebDriver / Chrome inspection script (or `curl` / HTTP fetch for server-rendered HTML) to inspect the live page DOM.
   - If the page requires prior state (e.g., logged-in session or items in cart), perform those prerequisite steps first so the target DOM elements are rendered.
2. **Verify Unique Locators in the Rendered DOM**:
   - Inspect every interactive element, heading, and status/error container you plan to model.
   - Verify that each candidate locator matches **exactly one** intended element on the rendered page (`document.querySelectorAll(...)` or XPath evaluation in the browser) before writing Java code.
   - Enforce the strict locator priority order:
     1. `data-qa` attribute (e.g., `By.cssSelector("input[data-qa='login-email']")`)
     2. `id` (e.g., `By.id("collapse1")`)
     3. `name` (e.g., `By.name("email")`)
     4. Stable CSS selector using semantic classes/attributes (e.g., `By.cssSelector("div.login-form h2")`)
     5. Relative XPath (e.g., `By.xpath("//h2[contains(@class,'title')]//b[text()='APIs List for practice']")`)
   - **Never** use brittle absolute XPaths (`/html/body/...`) or fragile positional/index-based XPaths (`//div[3]/span[2]`).
3. **Identify Landmark Element(s) for Synchronization**:
   - Select 1–2 unique, critical landmark elements that only appear once the target page has finished rendering (for example, the primary page title heading or main form container).
   - These locators will be used inside `waitForPageLoad()`.

---

## Phase 3: Page Object Generation Rules

Create (or update) the class in `src/main/java/com/AutomationExercises/pages/<PageName>.java` (or `src/main/java/com/AutomationExercises/pages/components/<ComponentName>.java` for shared components) adhering to every rule below:

1. **Package, Inheritance & Constructor**:
   - Package: `com.AutomationExercises.pages` (or `com.AutomationExercises.pages.components` for shared components).
   - Extend `com.AutomationExercises.pages.BasePage`.
   - `BasePage` exposes:
     - `protected final WebDriver driver;`
     - `protected final ElementActions elementActions;`
     - `public BasePage(WebDriver driver)` — initializes `elementActions = new ElementActions(driver)` and immediately invokes `waitForPageLoad()`.
   - Provide a matching constructor:
     ```java
     public <PageName>(WebDriver driver) {
         super(driver);
     }
     ```
2. **Mandatory Load Synchronization (`waitForPageLoad`)**:
   - Override `protected void waitForPageLoad()` and wait on the verified landmark element(s) using `elementActions.getWaitManager()` (`com.AutomationExercises.utils.WaitManager`):
     - `elementActions.getWaitManager().waitForVisibility(By locator)` (or `waitForVisibility(By locator, Duration timeout)`)
     - Other available `WaitManager` helpers: `waitForVisibilityOfAll(By)`, `waitForPresence(By)`, `waitForClickability(By)`, `waitForInvisibility(By)`, `waitForUrlContains(String)`, `waitForUrlToBe(String)`, `waitForTitleContains(String)`, `waitForTitleIs(String)`, `isElementPresentQuickly(By)`.
   - Do **not** swallow exceptions with empty `catch` blocks in `waitForPageLoad()`; let `FrameworkException` propagate on load timeouts.
3. **Locator Declarations**:
   - Declare all locators at the top of the class as `private static final By` constants (matching `ApiTestingPage`, `LoginPage`, and `NavigationBar`), grouped logically by page section if the page has multiple forms or regions.
4. **Interactions via `ElementActions` & `BrowserActions` Only**:
   - Route all element interactions through `elementActions` (`com.AutomationExercises.utils.actions.ElementActions`):
     - Clicking & typing: `click(By)`, `type(By, String)`, `jsClick(By)`
     - Dropdowns: `selectByVisibleText(By, String)`, `selectByValue(By, String)`, `selectByIndex(By, int)`, `getSelectedOptionText(By)`, `getAllOptionTexts(By)`, `isDropdownMultiple(By)`
     - Mouse & JS actions: `hover(By)`, `contextClick(By)`, `doubleClick(By)`, `moveToElementAndClick(By)`, `dragAndDrop(By, By)`
     - State reads: `getText(By)`, `getAttribute(By, String)`, `isDisplayed(By)`, `isEnabled(By)`, `isSelected(By)`
   - If browser-level operations are needed inside a page method (e.g., alerts, frames, window/tab switching, `getCurrentUrl()`, `getPageTitle()`, `waitForPageToLoad()`), instantiate and use `new BrowserActions(driver)` (`com.AutomationExercises.utils.actions.BrowserActions`).
   - **Prohibited**: Never call raw `driver.findElement(...)`, `driver.findElements(...)`, `Thread.sleep(...)`, or instantiate raw `new WebDriverWait(...)` inside Page Objects (for element lists, use `elementActions.getWaitManager().waitForVisibilityOfAll(By)`).
5. **Fluent Method Design**:
   - Actions that remain on the same page must return `this` (typed as `<PageName>`).
   - Actions that navigate to another page must return a new instance of the destination `BasePage` subclass (e.g., `return new LoginPage(driver);`).
6. **Allure `@Step` Annotations**:
   - Annotate every public user-facing action and state-query method with `@Step("...")` (`io.qameta.allure.Step`), including parameter placeholders where useful (e.g., `@Step("Entering email: {email}")`).
7. **Keep Assertions Out of Page Objects**:
   - Page Objects must **not** perform TestNG assertions or call `VerificationHelper` / `SoftVerificationHelper`.
   - Instead, expose clean state-getter methods (`isDisplayed` / `getText` / `getAttribute` / count / list getters) such as `isErrorMessageDisplayed()` or `getErrorMessageText()`.
   - Test classes under `src/test/java/com/AutomationExercises/tests/` consume those getters and assert via:
     - `VerificationHelper` (`com.AutomationExercises.validation.VerificationHelper`): `verifyEquals(String, String, String)`, `verifyEquals(int, int, String)`, `verifyTrue(boolean, String)`, `verifyFalse(boolean, String)`
     - `SoftVerificationHelper` (`com.AutomationExercises.validation.SoftVerificationHelper`): `softVerifyEquals(...)`, `softVerifyTrue(...)`, `verifyAll()`

---

## Phase 4: Verification Gate

1. **Compile Check**:
   - Run `mvn test-compile` in the workspace root (`c:\Users\Jack\IdeaProjects\TAF`) and confirm exit code `0` with zero compilation or Java 25 syntax errors.
   - Do not mark the task complete until `mvn test-compile` passes cleanly after your final edit.
2. **Summary Report**:
   - List the created/updated file path and package.
   - List the verified locators (with their selector strategies and landmark elements used in `waitForPageLoad()`).
   - List the public fluent action methods and state-getter methods exposed.
   - Note any follow-up `NavigationBar` or test wiring left to do.

