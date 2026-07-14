package com.AutomationExercises.utils;

import com.AutomationExercises.utils.exceptions.FrameworkException;
import org.openqa.selenium.*;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;
import java.time.Duration;
import java.util.List;
import java.util.function.Supplier;

/**
 * WaitManager manages explicit waits for WebDriver operations.
 * It translates standard Selenium TimeoutException and WebDriverException into FrameworkException
 * to provide descriptive details in execution reports.
 */
public class WaitManager {
    private final WebDriver driver;
    private final Duration defaultTimeout;
    private final Duration pollingInterval;

    public WaitManager(WebDriver driver) {
        this.driver = driver;
        this.defaultTimeout = Duration.ofSeconds(ConfigManager.getIntProperty("default.explicit.wait.seconds"));
        this.pollingInterval = Duration.ofMillis(ConfigManager.getIntProperty("polling.interval.milliseconds"));
    }

    public WaitManager(WebDriver driver, Duration defaultTimeout) {
        this.driver = driver;
        this.defaultTimeout = defaultTimeout;
        this.pollingInterval = Duration.ofMillis(ConfigManager.getIntProperty("polling.interval.milliseconds"));
    }

    private WebDriverWait getWait(Duration timeout) {
        WebDriverWait wait = new WebDriverWait(driver, timeout, pollingInterval);
        // to handle React or Angular reload or update the DOM at the same time
        wait.ignoring(NoSuchElementException.class);
        wait.ignoring(StaleElementReferenceException.class);
        return wait;
    }

    /**
     * Helper to safely execute a wait condition and throw descriptive FrameworkExceptions.
     */
    private <T> T executeWait(Supplier<T> waitCondition, String description, Duration timeout) {
        try {
            return waitCondition.get();
        } catch (TimeoutException e) {
            throw new FrameworkException("Timeout waiting for " + description + " (configured timeout: " + timeout.toSeconds() + "s)", e);
        } catch (WebDriverException e) {
            throw new FrameworkException("WebDriver exception occurred during wait for " + description, e);
        }
    }

    // --- Visibility Waits ---

    public WebElement waitForVisibility(By locator) {
        return executeWait(() -> getWait(defaultTimeout).until(ExpectedConditions.visibilityOfElementLocated(locator)),
                "visibility of element located by: " + locator, defaultTimeout);
    }

    public WebElement waitForVisibility(By locator, Duration timeout) {
        return executeWait(() -> getWait(timeout).until(ExpectedConditions.visibilityOfElementLocated(locator)),
                "visibility of element located by: " + locator, timeout);
    }

    public WebElement waitForVisibility(WebElement element) {
        return executeWait(() -> getWait(defaultTimeout).until(ExpectedConditions.visibilityOf(element)),
                "visibility of web element", defaultTimeout);
    }

    public WebElement waitForVisibility(WebElement element, Duration timeout) {
        return executeWait(() -> getWait(timeout).until(ExpectedConditions.visibilityOf(element)),
                "visibility of web element", timeout);
    }

    public List<WebElement> waitForVisibilityOfAll(By locator) {
        return executeWait(() -> getWait(defaultTimeout).until(ExpectedConditions.visibilityOfAllElementsLocatedBy(locator)),
                "visibility of all elements located by: " + locator, defaultTimeout);
    }

    public List<WebElement> waitForVisibilityOfAll(By locator, Duration timeout) {
        return executeWait(() -> getWait(timeout).until(ExpectedConditions.visibilityOfAllElementsLocatedBy(locator)),
                "visibility of all elements located by: " + locator, timeout);
    }

    // --- Presence Waits ---

    public WebElement waitForPresence(By locator) {
        return executeWait(() -> getWait(defaultTimeout).until(ExpectedConditions.presenceOfElementLocated(locator)),
                "presence of element located by: " + locator, defaultTimeout);
    }

    public WebElement waitForPresence(By locator, Duration timeout) {
        return executeWait(() -> getWait(timeout).until(ExpectedConditions.presenceOfElementLocated(locator)),
                "presence of element located by: " + locator, timeout);
    }

    // --- Clickability Waits ---

    public WebElement waitForClickability(By locator) {
        return executeWait(() -> getWait(defaultTimeout).until(ExpectedConditions.elementToBeClickable(locator)),
                "clickability of element located by: " + locator, defaultTimeout);
    }

    public WebElement waitForClickability(By locator, Duration timeout) {
        return executeWait(() -> getWait(timeout).until(ExpectedConditions.elementToBeClickable(locator)),
                "clickability of element located by: " + locator, timeout);
    }

    public WebElement waitForClickability(WebElement element) {
        return executeWait(() -> getWait(defaultTimeout).until(ExpectedConditions.elementToBeClickable(element)),
                "clickability of web element", defaultTimeout);
    }

    public WebElement waitForClickability(WebElement element, Duration timeout) {
        return executeWait(() -> getWait(timeout).until(ExpectedConditions.elementToBeClickable(element)),
                "clickability of web element", timeout);
    }

    // --- Invisibility Waits ---

    public Boolean waitForInvisibility(By locator) {
        return executeWait(() -> getWait(defaultTimeout).until(ExpectedConditions.invisibilityOfElementLocated(locator)),
                "invisibility of element located by: " + locator, defaultTimeout);
    }

    public Boolean waitForInvisibility(By locator, Duration timeout) {
        return executeWait(() -> getWait(timeout).until(ExpectedConditions.invisibilityOfElementLocated(locator)),
                "invisibility of element located by: " + locator, timeout);
    }

    public Boolean waitForInvisibility(WebElement element) {
        return executeWait(() -> getWait(defaultTimeout).until(ExpectedConditions.invisibilityOf(element)),
                "invisibility of web element", defaultTimeout);
    }

    public Boolean waitForInvisibility(WebElement element, Duration timeout) {
        return executeWait(() -> getWait(timeout).until(ExpectedConditions.invisibilityOf(element)),
                "invisibility of web element", timeout);
    }

    // --- Alert Waits ---

    public Alert waitForAlert() {
        return executeWait(() -> getWait(defaultTimeout).until(ExpectedConditions.alertIsPresent()),
                "alert presence", defaultTimeout);
    }

    public Alert waitForAlert(Duration timeout) {
        return executeWait(() -> getWait(timeout).until(ExpectedConditions.alertIsPresent()),
                "alert presence", timeout);
    }

    // --- Title & URL Waits ---

    public Boolean waitForTitleContains(String title) {
        return executeWait(() -> getWait(defaultTimeout).until(ExpectedConditions.titleContains(title)),
                "title containing '" + title + "'", defaultTimeout);
    }

    public Boolean waitForTitleIs(String title) {
        return executeWait(() -> getWait(defaultTimeout).until(ExpectedConditions.titleIs(title)),
                "title to be '" + title + "'", defaultTimeout);
    }

    public Boolean waitForUrlContains(String fraction) {
        return executeWait(() -> getWait(defaultTimeout).until(ExpectedConditions.urlContains(fraction)),
                "URL containing '" + fraction + "'", defaultTimeout);
    }

    public Boolean waitForUrlToBe(String url) {
        return executeWait(() -> getWait(defaultTimeout).until(ExpectedConditions.urlToBe(url)),
                "URL to be '" + url + "'", defaultTimeout);
    }

    // --- Presence Check (No exception propagated) ---

    public boolean isElementPresentQuickly(By locator) {
        try {
            WebDriverWait shortWait = new WebDriverWait(driver, Duration.ofSeconds(1));
            shortWait.until(ExpectedConditions.presenceOfElementLocated(locator));
            return true;
        } catch (TimeoutException e) {
            return false;
        }
    }
}
