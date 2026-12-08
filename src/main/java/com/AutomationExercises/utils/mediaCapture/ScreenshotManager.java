package com.AutomationExercises.utils.mediaCapture;

import com.AutomationExercises.utils.exceptions.FrameworkException;
import org.openqa.selenium.OutputType;
import org.openqa.selenium.TakesScreenshot;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebDriverException;
import org.openqa.selenium.WebElement;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.text.SimpleDateFormat;
import java.util.Date;

/**
 * Utility responsible strictly for capturing screenshots from WebDriver or WebElement.
 * Independent of reporting framework annotations.
 */
public final class ScreenshotManager {

    private static final Logger log = LoggerFactory.getLogger(ScreenshotManager.class);
    private static final String SCREENSHOT_DIR = "target/screenshots";

    private ScreenshotManager() {}

    /**
     * Captures a full-page screenshot as a byte array.
     *
     * @param driver The WebDriver instance
     * @return Raw screenshot byte array
     * @throws FrameworkException if driver is null or capture fails
     */
    public static byte[] captureFullPageAsBytes(WebDriver driver) {
        return captureFullPageAsBytes(driver, "screenshot");
    }

    /**
     * Captures a full-page screenshot as a byte array and saves it to target/screenshots.
     *
     * @param driver The WebDriver instance
     * @param name   The name descriptor for the screenshot file
     * @return Raw screenshot byte array
     * @throws FrameworkException if driver is null or capture fails
     */
    public static byte[] captureFullPageAsBytes(WebDriver driver, String name) {
        log.info("Requesting full-page screenshot capture for '{}'", name);
        if (driver == null) {
            String errorMsg = "WebDriver instance is null; cannot capture full-page screenshot";
            log.error(errorMsg);
            throw new FrameworkException(errorMsg);
        }
        try {
            byte[] screenshot = ((TakesScreenshot) driver).getScreenshotAs(OutputType.BYTES);
            log.info("Full-page screenshot successfully captured (size: {} bytes)", screenshot.length);
            
            // Save to target/screenshots
            saveScreenshotToFile(name, screenshot);
            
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
        return captureElementAsBytes(element, "element_screenshot");
    }

    /**
     * Captures a screenshot of a specific WebElement as a byte array and saves it to target/screenshots.
     *
     * @param element The WebElement instance
     * @param name    The name descriptor for the screenshot file
     * @return Raw element screenshot byte array
     * @throws FrameworkException if element is null or capture fails
     */
    public static byte[] captureElementAsBytes(WebElement element, String name) {
        log.info("Requesting specific WebElement screenshot capture for '{}'", name);
        if (element == null) {
            String errorMsg = "WebElement is null; cannot capture element screenshot";
            log.error(errorMsg);
            throw new FrameworkException(errorMsg);
        }
        try {
            byte[] screenshot = element.getScreenshotAs(OutputType.BYTES);
            log.info("WebElement screenshot successfully captured (size: {} bytes)", screenshot.length);
            
            // Save to target/screenshots
            saveScreenshotToFile(name, screenshot);
            
            return screenshot;
        } catch (WebDriverException e) {
            String errorMsg = "WebDriverException occurred while capturing WebElement screenshot";
            log.error(errorMsg, e);
            throw new FrameworkException(errorMsg, e);
        }
    }

    private static void saveScreenshotToFile(String name, byte[] screenshotBytes) {
        try {
            Path screenshotPath = Paths.get(SCREENSHOT_DIR);
            if (!Files.exists(screenshotPath)) {
                Files.createDirectories(screenshotPath);
            }
            
            // Clean up the name for safe filenames
            String cleanName = name.replaceAll("[^a-zA-Z0-9-_]", "_");
            String timestamp = new SimpleDateFormat("yyyyMMdd_HHmmssSSS").format(new Date());
            String fileName = cleanName + "_" + timestamp + ".png";
            Path fileToSave = screenshotPath.resolve(fileName);
            
            Files.write(fileToSave, screenshotBytes);
            log.info("Screenshot successfully saved to disk at: {}", fileToSave.toAbsolutePath());
        } catch (IOException | SecurityException e) {
            log.error("Failed to save screenshot file to disk for name: {}", name, e);
        }
    }
}
