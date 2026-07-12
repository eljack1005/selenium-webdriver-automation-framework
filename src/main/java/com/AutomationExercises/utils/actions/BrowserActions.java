package com.AutomationExercises.utils.actions;

import com.AutomationExercises.utils.exceptions.FrameworkException;
import com.AutomationExercises.utils.WaitManager;
import com.AutomationExercises.utils.logs.LogManager;
import org.apache.logging.log4j.Logger;
import org.openqa.selenium.*;
import org.openqa.selenium.support.ui.WebDriverWait;
import java.time.Duration;
import java.util.Set;

/**
 * BrowserActions is a fluent wrapper for WebDriver browser-level interactions.
 * It provides page synchronization, window control, alert handling, frame context switching,
 * cookie management, and state retrieval, wrapping Selenium exceptions in FrameworkException.
 */
public class BrowserActions {
    private static final Logger log = LogManager.getLogger(BrowserActions.class);
    private final WebDriver driver;
    private final WaitManager wait;
    private String originalWindowHandle;

    public BrowserActions(WebDriver driver) {
        this.driver = driver;
        this.wait = new WaitManager(driver);
        try {
            this.originalWindowHandle = driver.getWindowHandle();
        } catch (Exception e) {
            log.warn("Could not capture initial window handle: {}", e.getMessage());
        }
    }

    public BrowserActions(WebDriver driver, Duration timeout) {
        this.driver = driver;
        this.wait = new WaitManager(driver, timeout);
        try {
            this.originalWindowHandle = driver.getWindowHandle();
        } catch (Exception e) {
            log.warn("Could not capture initial window handle: {}", e.getMessage());
        }
    }

    /**
     * Synchronizes execution with the page state, ensuring document.readyState is 'complete'.
     */
    public BrowserActions waitForPageToLoad() {
        log.info("Synchronizing page state (document.readyState == 'complete')");
        try {
            new WebDriverWait(driver, Duration.ofSeconds(15)).until(
                d -> ((JavascriptExecutor) d).executeScript("return document.readyState").equals("complete")
            );
        } catch (Exception e) {
            throw new FrameworkException("Timeout waiting for document.readyState to be complete", e);
        }
        return this;
    }

    // --- Navigation ---

    public BrowserActions navigateTo(String url) {
        log.info("Navigating to URL: {}", url);
        try {
            driver.get(url);
            waitForPageToLoad();
        } catch (WebDriverException e) {
            throw new FrameworkException("Failed navigating to URL: " + url, e);
        }
        return this;
    }

    public BrowserActions refreshPage() {
        log.info("Refreshing the page");
        try {
            driver.navigate().refresh();
            waitForPageToLoad();
        } catch (WebDriverException e) {
            throw new FrameworkException("Failed refreshing the page", e);
        }
        return this;
    }

    public BrowserActions goBack() {
        log.info("Navigating back in browser history");
        try {
            driver.navigate().back();
            waitForPageToLoad();
        } catch (WebDriverException e) {
            throw new FrameworkException("Failed to navigate back in browser history", e);
        }
        return this;
    }

    public BrowserActions goForward() {
        log.info("Navigating forward in browser history");
        try {
            driver.navigate().forward();
            waitForPageToLoad();
        } catch (WebDriverException e) {
            throw new FrameworkException("Failed to navigate forward in browser history", e);
        }
        return this;
    }

    // --- JavaScript Alerts & Modals ---

    public BrowserActions acceptAlert() {
        log.info("Accepting browser alert modal");
        try {
            wait.waitForAlert();
            driver.switchTo().alert().accept();
        } catch (WebDriverException e) {
            throw new FrameworkException("Failed to accept browser alert", e);
        }
        return this;
    }

    public BrowserActions dismissAlert() {
        log.info("Dismissing browser alert modal");
        try {
            wait.waitForAlert();
            driver.switchTo().alert().dismiss();
        } catch (WebDriverException e) {
            throw new FrameworkException("Failed to dismiss browser alert", e);
        }
        return this;
    }

    public String getAlertText() {
        log.info("Retrieving text from browser alert modal");
        try {
            wait.waitForAlert();
            return driver.switchTo().alert().getText();
        } catch (WebDriverException e) {
            throw new FrameworkException("Failed to get browser alert text", e);
        }
    }

    public BrowserActions typeInAlert(String text) {
        log.info("Typing text '{}' into browser alert modal", text);
        try {
            wait.waitForAlert();
            driver.switchTo().alert().sendKeys(text);
        } catch (WebDriverException e) {
            throw new FrameworkException("Failed to send keys to browser alert", e);
        }
        return this;
    }

    // --- Iframe Management ---

    public BrowserActions switchToFrame(String idOrName) {
        log.info("Switching context to frame: {}", idOrName);
        try {
            driver.switchTo().frame(idOrName);
        } catch (WebDriverException e) {
            throw new FrameworkException("Failed to switch context to frame with ID or Name: " + idOrName, e);
        }
        return this;
    }

    public BrowserActions switchToFrame(WebElement frameElement) {
        log.info("Switching context to frame element");
        try {
            driver.switchTo().frame(frameElement);
        } catch (WebDriverException e) {
            throw new FrameworkException("Failed to switch context to frame element", e);
        }
        return this;
    }

    public BrowserActions switchToDefaultContent() {
        log.info("Switching context back to default/main document content");
        try {
            driver.switchTo().defaultContent();
        } catch (WebDriverException e) {
            throw new FrameworkException("Failed to switch context back to default content", e);
        }
        return this;
    }

    public BrowserActions switchToParentFrame() {
        log.info("Switching context to parent frame");
        try {
            driver.switchTo().parentFrame();
        } catch (WebDriverException e) {
            throw new FrameworkException("Failed to switch context to parent frame", e);
        }
        return this;
    }

    // --- Tab / Window Management ---

    public BrowserActions switchToNewTab() {
        log.info("Capturing original handle and switching to new tab/window context");
        try {
            originalWindowHandle = driver.getWindowHandle();
            Set<String> currentHandles = driver.getWindowHandles();
            for (String handle : currentHandles) {
                if (!handle.equals(originalWindowHandle)) {
                    driver.switchTo().window(handle);
                    log.info("Context switched successfully to handle: {}", handle);
                    waitForPageToLoad();
                    return this;
                }
            }
            log.warn("No alternative window/tab handle found to switch context to.");
        } catch (WebDriverException e) {
            throw new FrameworkException("Failed to switch context to new window/tab", e);
        }
        return this;
    }

    public BrowserActions switchToWindow(String windowHandle) {
        log.info("Switching context to window handle: {}", windowHandle);
        try {
            driver.switchTo().window(windowHandle);
            waitForPageToLoad();
        } catch (WebDriverException e) {
            throw new FrameworkException("Failed to switch context to window handle: " + windowHandle, e);
        }
        return this;
    }

    public BrowserActions switchToOriginalWindow() {
        log.info("Switching context back to original window handle");
        try {
            if (originalWindowHandle != null && !originalWindowHandle.isEmpty()) {
                driver.switchTo().window(originalWindowHandle);
                log.info("Context switched back successfully to: {}", originalWindowHandle);
                waitForPageToLoad();
            } else {
                log.warn("Original window handle untracked. Attempting fallback to first available window.");
                Set<String> handles = driver.getWindowHandles();
                if (!handles.isEmpty()) {
                    String firstHandle = handles.iterator().next();
                    driver.switchTo().window(firstHandle);
                    originalWindowHandle = firstHandle;
                    waitForPageToLoad();
                }
            }
        } catch (WebDriverException e) {
            throw new FrameworkException("Failed to switch context back to original window", e);
        }
        return this;
    }

    // --- Window Layout Control ---

    public BrowserActions maximizeWindow() {
        log.info("Maximizing browser window");
        try {
            driver.manage().window().maximize();
        } catch (WebDriverException e) {
            throw new FrameworkException("Failed to maximize browser window", e);
        }
        return this;
    }

    public BrowserActions minimizeWindow() {
        log.info("Minimizing browser window");
        try {
            driver.manage().window().minimize();
        } catch (WebDriverException e) {
            throw new FrameworkException("Failed to minimize browser window", e);
        }
        return this;
    }

    public BrowserActions fullscreenWindow() {
        log.info("Setting browser window to fullscreen");
        try {
            driver.manage().window().fullscreen();
        } catch (WebDriverException e) {
            throw new FrameworkException("Failed to make browser window fullscreen", e);
        }
        return this;
    }

    public BrowserActions setWindowSize(int width, int height) {
        log.info("Setting browser window size to dimensions: {}x{}", width, height);
        try {
            driver.manage().window().setSize(new Dimension(width, height));
        } catch (WebDriverException e) {
            throw new FrameworkException("Failed to set browser window size to: " + width + "x" + height, e);
        }
        return this;
    }

    // --- Cookie Management ---

    public BrowserActions addCookie(Cookie cookie) {
        log.info("Adding browser cookie: {}", cookie.getName());
        try {
            driver.manage().addCookie(cookie);
        } catch (WebDriverException e) {
            throw new FrameworkException("Failed to add browser cookie: " + cookie.getName(), e);
        }
        return this;
    }

    public BrowserActions deleteCookie(Cookie cookie) {
        log.info("Deleting browser cookie: {}", cookie.getName());
        try {
            driver.manage().deleteCookie(cookie);
        } catch (WebDriverException e) {
            throw new FrameworkException("Failed to delete browser cookie: " + cookie.getName(), e);
        }
        return this;
    }

    public BrowserActions clearAllCookies() {
        log.info("Clearing all browser cookies");
        try {
            driver.manage().deleteAllCookies();
        } catch (WebDriverException e) {
            throw new FrameworkException("Failed to clear all browser cookies", e);
        }
        return this;
    }

    // --- Page State Retrieval ---

    public String getCurrentUrl() {
        log.info("Retrieving current URL");
        try {
            return driver.getCurrentUrl();
        } catch (WebDriverException e) {
            throw new FrameworkException("Failed to retrieve current URL", e);
        }
    }

    public String getPageTitle() {
        log.info("Retrieving page title");
        try {
            return driver.getTitle();
        } catch (WebDriverException e) {
            throw new FrameworkException("Failed to retrieve page title", e);
        }
    }

    public String getPageSource() {
        log.info("Retrieving page source code");
        try {
            return driver.getPageSource();
        } catch (WebDriverException e) {
            throw new FrameworkException("Failed to retrieve page source code", e);
        }
    }
}
