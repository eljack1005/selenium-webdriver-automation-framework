package com.AutomationExercises.pages;

import com.AutomationExercises.utils.actions.ElementActions;
import org.openqa.selenium.WebDriver;

/**
 * Abstract BasePage configuration.
 * Instantiates the Selenium WebDriver and ElementActions wrappers,
 * enforcing a page-load synchronization strategy on instantiation.
 */
public abstract class BasePage {
    protected final WebDriver driver;
    protected final ElementActions elementActions;

    /**
     * Base constructor initializing the driver, actions wrapper, and waiting for page components to load.
     *
     * @param driver The thread-isolated WebDriver instance
     */
    public BasePage(WebDriver driver) {
        this.driver = driver;
        this.elementActions = new ElementActions(driver);
        waitForPageLoad();
    }

    /**
     * Synchronizes driver execution by waiting for target identifiers to render.
     */
    protected abstract void waitForPageLoad();
}
