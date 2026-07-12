package com.AutomationExercises.drivers;

import com.AutomationExercises.utils.exceptions.FrameworkException;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.chrome.ChromeDriver;
import org.openqa.selenium.edge.EdgeDriver;
import org.openqa.selenium.firefox.FirefoxDriver;

/**
 * Factory class to instantiate WebDrivers safely.
 * All exceptions during startup are wrapped in FrameworkException.
 */
public final class DriverFactory {

    private DriverFactory() {}

    /**
     * Instantiates a WebDriver corresponding to the given BrowserType.
     */
    public static WebDriver createDriver(BrowserType browserType, boolean headless) {
        if (browserType == null) {
            throw new FrameworkException("BrowserType cannot be null when launching a driver session");
        }
        try {
            switch (browserType) {
                case CHROME:
                    return new ChromeDriver(BrowserOptionsBuilder.getChromeOptions(headless));
                case FIREFOX:
                    return new FirefoxDriver(BrowserOptionsBuilder.getFirefoxOptions(headless));
                case EDGE:
                    return new EdgeDriver(BrowserOptionsBuilder.getEdgeOptions(headless));
                default:
                    throw new FrameworkException("Unsupported browser type: " + browserType);
            }
        } catch (Exception e) {
            throw new FrameworkException("Failed to launch browser session for: " + browserType, e);
        }
    }
}
