package com.AutomationExercises.utils.actions;

import com.AutomationExercises.utils.WaitManager;
import com.AutomationExercises.utils.logs.LogManager;
import org.apache.logging.log4j.Logger;
import org.openqa.selenium.*;
import org.openqa.selenium.interactions.Actions;
import org.openqa.selenium.support.ui.Select;
import java.time.Duration;
import java.util.List;

/**
 * ElementActions is a fluent wrapper for Selenium WebDriver interactions.
 * It integrates explicit waits via WaitManager and provides robust logging,
 * wrapping all standard driver interaction exceptions in custom
 * FrameworkException.
 */
public class ElementActions {
    private static final Logger log = LogManager.getLogger(ElementActions.class);
    private final WebDriver driver;
    private final WaitManager wait;

    public ElementActions(WebDriver driver) {
        this.driver = driver;
        this.wait = new WaitManager(driver);
    }

    public ElementActions(WebDriver driver, Duration timeout) {
        this.driver = driver;
        this.wait = new WaitManager(driver, timeout);
    }

    public WaitManager getWaitManager() {
        return this.wait;
    }

    /**
     * Safely generates a descriptive string for a WebElement to avoid verbose raw
     * toString() signatures
     * and handle potential StaleElementReferenceException.
     */
    private String getElementDescription(WebElement element) {
        if (element == null) {
            return "null";
        }
        try {
            String tagName = element.getTagName();
            String id = element.getAttribute("id");
            String className = element.getAttribute("class");
            String text = element.getText();

            StringBuilder sb = new StringBuilder("<");
            sb.append(tagName);
            if (id != null && !id.isEmpty()) {
                sb.append(" id='").append(id).append("'");
            }
            if (className != null && !className.isEmpty()) {
                sb.append(" class='").append(className).append("'");
            }
            sb.append(">");
            if (text != null && !text.isEmpty()) {
                if (text.length() > 20) {
                    sb.append(" text='").append(text, 0, 20).append("...'");
                } else {
                    sb.append(" text='").append(text).append("'");
                }
            }
            return sb.toString();
        } catch (StaleElementReferenceException e) {
            return "[Stale Element Reference]";
        } catch (Exception e) {
            return element.toString();
        }
    }

    // --- Click Actions ---

    public ElementActions click(By locator) {
        log.info("Clicking element located by: {}", locator);
        WebElement element = wait.waitForClickability(locator);
        try {
            element.click();
        } catch (ElementClickInterceptedException e) {
            log.warn("Click intercepted for element located by: {}. Retrying with JS click fallback.", locator, e);
            jsClick(element);
        }
        return this;
    }

    public ElementActions click(WebElement element) {
        log.info("Clicking WebElement: {}", getElementDescription(element));
        WebElement clickableElement = wait.waitForClickability(element);
        try {
            clickableElement.click();
        } catch (ElementClickInterceptedException e) {
            log.warn("Click intercepted for WebElement: {}. Retrying with JS click fallback.",
                    getElementDescription(clickableElement), e);
            jsClick(clickableElement);
        }
        return this;
    }

    // --- Typing Actions ---

    public ElementActions type(By locator, String text) {
        log.info("Typing text '{}' into element located by: {}", text, locator);
        WebElement element = wait.waitForVisibility(locator);
        // Cross-platform hard clear
        String os = System.getProperty("os.name").toLowerCase();
        Keys controlKey = os.contains("mac") ? Keys.COMMAND : Keys.CONTROL;
        element.sendKeys(Keys.chord(controlKey, "a"), Keys.DELETE);
        element.sendKeys(text);
        return this;
    }

    public ElementActions type(WebElement element, String text) {
        log.info("Typing text '{}' into WebElement: {}", text, getElementDescription(element));
        wait.waitForVisibility(element);
        // Cross-platform hard clear
        String os = System.getProperty("os.name").toLowerCase();
        Keys controlKey = os.contains("mac") ? Keys.COMMAND : Keys.CONTROL;
        element.sendKeys(Keys.chord(controlKey, "a"), Keys.DELETE);
        element.sendKeys(text);
        return this;
    }

    // --- Dropdown Write Actions ---

    public ElementActions selectByVisibleText(By locator, String text) {
        log.info("Selecting option '{}' from dropdown located by: {}", text, locator);
        WebElement dropdown = wait.waitForVisibility(locator);
        Select select = new Select(dropdown);
        select.selectByVisibleText(text);
        return this;
    }

    public ElementActions selectByVisibleText(WebElement element, String text) {
        log.info("Selecting option '{}' from dropdown WebElement: {}", text, getElementDescription(element));
        WebElement dropdown = wait.waitForVisibility(element);
        Select select = new Select(dropdown);
        select.selectByVisibleText(text);
        return this;
    }

    public ElementActions selectByValue(By locator, String value) {
        log.info("Selecting option with value '{}' from dropdown located by: {}", value, locator);
        WebElement dropdown = wait.waitForVisibility(locator);
        Select select = new Select(dropdown);
        select.selectByValue(value);
        return this;
    }

    public ElementActions selectByValue(WebElement element, String value) {
        log.info("Selecting option with value '{}' from dropdown WebElement: {}", value,
                getElementDescription(element));
        WebElement dropdown = wait.waitForVisibility(element);
        Select select = new Select(dropdown);
        select.selectByValue(value);
        return this;
    }

    public ElementActions selectByIndex(By locator, int index) {
        log.info("Selecting option at index {} from dropdown located by: {}", index, locator);
        WebElement dropdown = wait.waitForVisibility(locator);
        Select select = new Select(dropdown);
        select.selectByIndex(index);
        return this;
    }

    public ElementActions selectByIndex(WebElement element, int index) {
        log.info("Selecting option at index {} from dropdown WebElement: {}", index, getElementDescription(element));
        WebElement dropdown = wait.waitForVisibility(element);
        Select select = new Select(dropdown);
        select.selectByIndex(index);
        return this;
    }

    // --- Dropdown Read Operations ---

    public String getSelectedOptionText(By locator) {
        log.info("Getting selected option text from dropdown located by: {}", locator);
        WebElement dropdown = wait.waitForVisibility(locator);
        Select select = new Select(dropdown);
        return select.getFirstSelectedOption().getText();
    }

    public String getSelectedOptionText(WebElement element) {
        log.info("Getting selected option text from dropdown WebElement: {}", getElementDescription(element));
        WebElement dropdown = wait.waitForVisibility(element);
        Select select = new Select(dropdown);
        return select.getFirstSelectedOption().getText();
    }

    public List<String> getAllOptionTexts(By locator) {
        log.info("Getting all option texts from dropdown located by: {}", locator);
        WebElement dropdown = wait.waitForVisibility(locator);
        Select select = new Select(dropdown);
        return select.getOptions().stream().map(WebElement::getText).toList();
    }

    public List<String> getAllOptionTexts(WebElement element) {
        log.info("Getting all option texts from dropdown WebElement: {}", getElementDescription(element));
        WebElement dropdown = wait.waitForVisibility(element);
        Select select = new Select(dropdown);
        return select.getOptions().stream().map(WebElement::getText).toList();
    }

    public boolean isDropdownMultiple(By locator) {
        log.info("Checking if dropdown located by {} is multi-select", locator);
        WebElement dropdown = wait.waitForVisibility(locator);
        Select select = new Select(dropdown);
        return select.isMultiple();
    }

    public boolean isDropdownMultiple(WebElement element) {
        log.info("Checking if dropdown WebElement {} is multi-select", getElementDescription(element));
        WebElement dropdown = wait.waitForVisibility(element);
        Select select = new Select(dropdown);
        return select.isMultiple();
    }

    // --- Advanced Mouse Interactions (Fluent) ---

    public ElementActions hover(By locator) {
        log.info("Hovering over element located by: {}", locator);
        WebElement element = wait.waitForVisibility(locator);
        new Actions(driver).moveToElement(element).perform();
        return this;
    }

    public ElementActions hover(WebElement element) {
        log.info("Hovering over WebElement: {}", getElementDescription(element));
        wait.waitForVisibility(element);
        new Actions(driver).moveToElement(element).perform();
        return this;
    }

    public ElementActions contextClick(By locator) {
        log.info("Right-clicking element located by: {}", locator);
        WebElement element = wait.waitForVisibility(locator);
        new Actions(driver).contextClick(element).perform();
        return this;
    }

    public ElementActions contextClick(WebElement element) {
        log.info("Right-clicking WebElement: {}", getElementDescription(element));
        WebElement visibleElement = wait.waitForVisibility(element);
        new Actions(driver).contextClick(visibleElement).perform();
        return this;
    }

    public ElementActions doubleClick(By locator) {
        log.info("Double-clicking element located by: {}", locator);
        WebElement element = wait.waitForClickability(locator);
        new Actions(driver).doubleClick(element).perform();
        return this;
    }

    public ElementActions doubleClick(WebElement element) {
        log.info("Double-clicking WebElement: {}", getElementDescription(element));
        WebElement clickableElement = wait.waitForClickability(element);
        new Actions(driver).doubleClick(clickableElement).perform();
        return this;
    }

    public ElementActions moveToElementAndClick(By locator) {
        log.info("Moving to and clicking element located by: {}", locator);
        WebElement element = wait.waitForClickability(locator);
        new Actions(driver).moveToElement(element).click().perform();
        return this;
    }

    public ElementActions moveToElementAndClick(WebElement element) {
        log.info("Moving to and clicking WebElement: {}", getElementDescription(element));
        WebElement clickableElement = wait.waitForClickability(element);
        new Actions(driver).moveToElement(clickableElement).click().perform();
        return this;
    }

    // --- Drag and Drop (Fluent) ---

    public ElementActions dragAndDrop(By sourceLocator, By targetLocator) {
        log.info("Dragging element located by {} to target located by {}", sourceLocator, targetLocator);
        WebElement source = wait.waitForVisibility(sourceLocator);
        WebElement target = wait.waitForVisibility(targetLocator);
        new Actions(driver).dragAndDrop(source, target).perform();
        return this;
    }

    public ElementActions dragAndDrop(WebElement sourceElement, WebElement targetElement) {
        log.info("Dragging WebElement {} to target WebElement {}", getElementDescription(sourceElement),
                getElementDescription(targetElement));
        WebElement source = wait.waitForVisibility(sourceElement);
        WebElement target = wait.waitForVisibility(targetElement);
        new Actions(driver).dragAndDrop(source, target).perform();
        return this;
    }

    // --- Javascript Executor Actions (Fluent) ---

    public ElementActions jsClick(By locator) {
        log.info("JS clicking element located by: {}", locator);
        WebElement element = wait.waitForPresence(locator);
        ((JavascriptExecutor) driver).executeScript("arguments[0].click();", element);
        return this;
    }

    public ElementActions jsClick(WebElement element) {
        log.info("JS clicking WebElement: {}", getElementDescription(element));
        WebElement presentElement = wait.waitForVisibility(element);
        ((JavascriptExecutor) driver).executeScript("arguments[0].click();", presentElement);
        return this;
    }

    // --- Read/State Operations (Standard non-fluent return values) ---

    public String getText(By locator) {
        log.info("Getting text from element located by: {}", locator);
        return wait.waitForVisibility(locator).getText();
    }

    public String getText(WebElement element) {
        log.info("Getting text from WebElement: {}", getElementDescription(element));
        return wait.waitForVisibility(element).getText();
    }

    public String getAttribute(By locator, String attributeName) {
        log.info("Getting attribute '{}' from element located by: {}", attributeName, locator);
        return wait.waitForPresence(locator).getAttribute(attributeName);
    }

    public String getAttribute(WebElement element, String attributeName) {
        log.info("Getting attribute '{}' from WebElement: {}", attributeName, getElementDescription(element));
        return wait.waitForVisibility(element).getAttribute(attributeName);
    }

    public boolean isDisplayed(By locator) {
        try {
            boolean displayed = wait.waitForVisibility(locator).isDisplayed();
            log.info("Element located by {} is displayed: {}", locator, displayed);
            return displayed;
        } catch (TimeoutException e) {
            log.warn("Element located by {} is not displayed (timed out)", locator);
            return false;
        }
    }

    public boolean isDisplayed(WebElement element) {
        try {
            boolean displayed = wait.waitForVisibility(element).isDisplayed();
            log.info("WebElement {} is displayed: {}", getElementDescription(element), displayed);
            return displayed;
        } catch (TimeoutException e) {
            log.warn("WebElement {} is not displayed (timed out)", getElementDescription(element));
            return false;
        }
    }

    public boolean isEnabled(By locator) {
        boolean enabled = wait.waitForVisibility(locator).isEnabled();
        log.info("Element located by {} is enabled: {}", locator, enabled);
        return enabled;
    }

    public boolean isEnabled(WebElement element) {
        boolean enabled = wait.waitForVisibility(element).isEnabled();
        log.info("WebElement {} is enabled: {}", getElementDescription(element), enabled);
        return enabled;
    }

    public boolean isSelected(By locator) {
        boolean selected = wait.waitForPresence(locator).isSelected();
        log.info("Element located by {} is selected: {}", locator, selected);
        return selected;
    }

    public boolean isSelected(WebElement element) {
        boolean selected = wait.waitForVisibility(element).isSelected();
        log.info("WebElement {} is selected: {}", getElementDescription(element), selected);
        return selected;
    }
}
