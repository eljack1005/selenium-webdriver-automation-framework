package com.AutomationExercises.utils.report;

import com.AutomationExercises.utils.exceptions.FrameworkException;
import io.qameta.allure.Attachment;
import org.openqa.selenium.OutputType;
import org.openqa.selenium.TakesScreenshot;
import org.openqa.selenium.WebDriver;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/**
 * Utility class handling runtime attachments (screenshots, logs) to the Allure report during test execution.
 */
public final class AllureAttachmentManager {

    private static final Logger log = LoggerFactory.getLogger(AllureAttachmentManager.class);

    // Prevent instantiation
    private AllureAttachmentManager() {}

    /**
     * Captures a full-page screenshot using TakesScreenshot and attaches it to the Allure report.
     *
     * @param name   The attachment name in the Allure report
     * @param driver The WebDriver instance
     * @return Raw screenshot byte array
     * @throws FrameworkException if the driver is null or screenshot capture fails
     */
    @Attachment(value = "{0}", type = "image/png")
    public static byte[] attachScreenshot(String name, WebDriver driver) {
        if (driver == null) {
            String errorMsg = "WebDriver instance is null; cannot capture screenshot for: " + name;
            log.error(errorMsg);
            throw new FrameworkException(errorMsg);
        }
        try {
            byte[] screenshot = ((TakesScreenshot) driver).getScreenshotAs(OutputType.BYTES);
            log.info("Successfully captured and attached screenshot: '{}'", name);
            return screenshot;
        } catch (Exception e) {
            String errorMsg = "Failed to capture screenshot for Allure attachment: " + name;
            log.error(errorMsg, e);
            throw new FrameworkException(errorMsg, e);
        }
    }

    /**
     * Attaches a custom text log to the Allure report.
     *
     * @param name    The attachment name in the Allure report
     * @param message The custom text step or payload contents
     * @return Attached message String
     */
    @Attachment(value = "{0}", type = "text/plain")
    public static String attachTextLog(String name, String message) {
        log.info("Successfully attached text log to Allure report: '{}'", name);
        return message;
    }
}
