package com.AutomationExercises.drivers;

import com.AutomationExercises.utils.ConfigManager;
import com.AutomationExercises.utils.exceptions.FrameworkException;
import com.AutomationExercises.utils.logs.LogManager;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.chrome.ChromeDriver;
import org.openqa.selenium.edge.EdgeDriver;
import org.openqa.selenium.firefox.FirefoxDriver;
import org.openqa.selenium.remote.RemoteWebDriver;

import java.net.URL;

/**
 * Factory class to instantiate WebDrivers safely.
 * All exceptions during startup are wrapped in FrameworkException.
 * Supports executing local browsers or RemoteWebDrivers connected to a Selenium Grid.
 */
public final class DriverFactory {

    private DriverFactory() {}

    /**
     * Instantiates a WebDriver corresponding to configuration properties.
     * Retrieves browser settings directly from the ConfigManager.
     *
     * @return WebDriver session
     */
    public static WebDriver createDriver() {
        BrowserType type = BrowserType.valueOf(ConfigManager.getProperty("browser.type").toUpperCase());
        boolean headless = ConfigManager.getBooleanProperty("browser.headless");
        return createDriver(type, headless);
    }

    /**
     * Instantiates a WebDriver corresponding to the given BrowserType and headless flag,
     * routing to a local or remote Grid endpoint based on config settings.
     *
     * @param browserType The browser type (CHROME, FIREFOX, EDGE)
     * @param headless    Whether browser executes in headless mode
     * @return WebDriver session
     */
    public static WebDriver createDriver(BrowserType browserType, boolean headless) {
        if (browserType == null) {
            throw new FrameworkException("BrowserType cannot be null when launching a driver session");
        }

        boolean runOnGrid = ConfigManager.getBooleanProperty("run.on.grid");
        String gridUrl = ConfigManager.getProperty("grid.url");

        try {
            if (runOnGrid) {
                LogManager.info(DriverFactory.class, "Launching remote session on Grid: {} for {}", gridUrl, browserType);
                switch (browserType) {
                    case CHROME:
                        return new RemoteWebDriver(new URL(gridUrl), BrowserOptionsBuilder.getChromeOptions(headless));
                    case FIREFOX:
                        return new RemoteWebDriver(new URL(gridUrl), BrowserOptionsBuilder.getFirefoxOptions(headless));
                    case EDGE:
                        return new RemoteWebDriver(new URL(gridUrl), BrowserOptionsBuilder.getEdgeOptions(headless));
                    default:
                        throw new FrameworkException("Unsupported browser type for remote execution: " + browserType);
                }
            } else {
                LogManager.info(DriverFactory.class, "Launching local browser session for {}", browserType);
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
            }
        } catch (Exception e) {
            throw new FrameworkException("Failed to launch browser session for: " + browserType, e);
        }
    }
}
