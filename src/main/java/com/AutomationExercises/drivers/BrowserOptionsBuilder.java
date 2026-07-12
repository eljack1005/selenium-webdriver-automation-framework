package com.AutomationExercises.drivers;

import org.openqa.selenium.chrome.ChromeOptions;
import org.openqa.selenium.edge.EdgeOptions;
import org.openqa.selenium.firefox.FirefoxOptions;

/**
 * Utility class to configure and build driver options for Chrome, Firefox, and Edge.
 */
public final class BrowserOptionsBuilder {

    private BrowserOptionsBuilder() {}

    /**
     * Builds and configures ChromeOptions.
     */
    public static ChromeOptions getChromeOptions(boolean headless) {
        ChromeOptions options = new ChromeOptions();
        options.addArguments("--disable-gpu");
        options.addArguments("--window-size=1920,1080");
        options.addArguments("--no-sandbox");
        options.addArguments("--disable-dev-shm-usage");
        if (headless) {
            options.addArguments("--headless=new");
        }
        return options;
    }

    /**
     * Builds and configures FirefoxOptions.
     */
    public static FirefoxOptions getFirefoxOptions(boolean headless) {
        FirefoxOptions options = new FirefoxOptions();
        options.addArguments("--window-size=1920,1080");
        if (headless) {
            options.addArguments("-headless");
        }
        return options;
    }

    /**
     * Builds and configures EdgeOptions.
     */
    public static EdgeOptions getEdgeOptions(boolean headless) {
        EdgeOptions options = new EdgeOptions();
        options.addArguments("--disable-gpu");
        options.addArguments("--window-size=1920,1080");
        if (headless) {
            options.addArguments("--headless");
        }
        return options;
    }
}
