package com.AutomationExercises.tests;

import com.AutomationExercises.drivers.BrowserType;
import com.AutomationExercises.drivers.DriverFactory;
import com.AutomationExercises.drivers.DriverManager;
import com.AutomationExercises.utils.actions.BrowserActions;
import com.AutomationExercises.utils.actions.ElementActions;
import com.AutomationExercises.utils.logs.LogManager;
import org.openqa.selenium.WebDriver;
import org.testng.annotations.AfterMethod;
import org.testng.annotations.BeforeMethod;
import org.testng.annotations.Optional;
import org.testng.annotations.Parameters;

/**
 * Base Test class configuring the thread-safe WebDriver startup and teardown lifecycle.
 * Exposes BrowserActions and ElementActions helpers to child test suites.
 */
public class BaseTest {
    protected BrowserActions browser;
    protected ElementActions actions;

    @BeforeMethod
    @Parameters({"browserName", "headless"})
    public void setUp(@Optional("CHROME") String browserName, @Optional("true") boolean headless) {
        BrowserType type = BrowserType.valueOf(browserName.toUpperCase());
        WebDriver driver = DriverFactory.createDriver(type, headless);
        DriverManager.setDriver(driver);

        // Bind helper wrappers to the thread-local driver
        browser = new BrowserActions(driver);
        actions = new ElementActions(driver);
    }

    @AfterMethod
    public void tearDown() {
        WebDriver driver = DriverManager.getDriver();
        if (driver != null) {
            try {
                driver.quit();
            } catch (Exception e) {
                // Log and swallow exception during cleanup to prevent hiding original test failures
                LogManager.getLogger(BaseTest.class)
                    .error("Exception during WebDriver teardown: {}", e.getMessage(), e);
            }
        }
        DriverManager.unload();
    }
}
