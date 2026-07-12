package com.AutomationExercises.drivers;

import com.AutomationExercises.utils.exceptions.FrameworkException;
import org.openqa.selenium.WebDriver;

/**
 * Thread-safe container managing WebDriver instances.
 * Guarantees proper thread-isolation during parallel test execution.
 */
public final class DriverManager {
    private static final ThreadLocal<WebDriver> driverThreadLocal = new ThreadLocal<>();

    private DriverManager() {}

    /**
     * Gets the ThreadLocal WebDriver instance.
     */
    public static WebDriver getDriver() {
        return driverThreadLocal.get();
    }

    /**
     * Sets the ThreadLocal WebDriver instance.
     */
    public static void setDriver(WebDriver driver) {
        if (driver == null) {
            throw new FrameworkException("Cannot bind a null WebDriver instance to the current thread");
        }
        driverThreadLocal.set(driver);
    }

    /**
     * Unloads/Removes the ThreadLocal WebDriver instance.
     */
    public static void unload() {
        driverThreadLocal.remove();
    }
}
