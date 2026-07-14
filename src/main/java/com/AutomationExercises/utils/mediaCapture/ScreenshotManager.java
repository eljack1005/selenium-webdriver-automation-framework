package com.AutomationExercises.utils.mediaCapture;

import com.AutomationExercises.utils.exceptions.FrameworkException;
import org.openqa.selenium.OutputType;
import org.openqa.selenium.TakesScreenshot;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebDriverException;
import org.openqa.selenium.WebElement;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/**
 * Utility responsible strictly for capturing screenshots from WebDriver or WebElement.
 * Independent of reporting framework annotations.
 */
public final class ScreenshotManager {

    private static final Logger log = LoggerFactory.getLogger(ScreenshotManager.class);

    private ScreenshotManager() {}

    /**
     * Captures a full-page screenshot as a byte array.
     *
     * @param driver The WebDriver instance
     * @return Raw screenshot byte array
     * @throws FrameworkException if driver is null or capture fails
     */
    public static byte[] captureFullPageAsBytes(WebDriver driver) {
        log.info("Requesting full-page screenshot capture");
        if (driver == null) {
            String errorMsg = "WebDriver instance is null; cannot capture full-page screenshot";
            log.error(errorMsg);
            throw new FrameworkException(errorMsg);
        }
        try {
            byte[] screenshot = ((TakesScreenshot) driver).getScreenshotAs(OutputType.BYTES);
            log.info("Full-page screenshot successfully captured (size: {} bytes)", screenshot.length);
            return screenshot;
        } catch (WebDriverException e) {
            String errorMsg = "WebDriverException occurred while capturing full-page screenshot";
            log.error(errorMsg, e);
            throw new FrameworkException(errorMsg, e);
        }
    }

    /**
     * Captures a screenshot of a specific WebElement as a byte array.
     *
     * @param element The WebElement instance
     * @return Raw element screenshot byte array
     * @throws FrameworkException if element is null or capture fails
     */
    public static byte[] captureElementAsBytes(WebElement element) {
        log.info("Requesting specific WebElement screenshot capture");
        if (element == null) {
            String errorMsg = "WebElement is null; cannot capture element screenshot";
            log.error(errorMsg);
            throw new FrameworkException(errorMsg);
        }
        try {
            byte[] screenshot = element.getScreenshotAs(OutputType.BYTES);
            log.info("WebElement screenshot successfully captured (size: {} bytes)", screenshot.length);
            return screenshot;
        } catch (WebDriverException e) {
            String errorMsg = "WebDriverException occurred while capturing WebElement screenshot";
            log.error(errorMsg, e);
            throw new FrameworkException(errorMsg, e);
        }
    }
}
