package com.AutomationExercises.utils.report;

import com.AutomationExercises.utils.exceptions.FrameworkException;
import com.AutomationExercises.utils.mediaCapture.ScreenshotManager;
import io.qameta.allure.Attachment;
import org.openqa.selenium.WebDriver;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Paths;

/**
 * Bridge between TestNG/Allure and the media capture package.
 * Responsible strictly for making attachments visible in Allure Reports.
 */
public final class AllureAttachmentManager {

    private static final Logger log = LoggerFactory.getLogger(AllureAttachmentManager.class);

    private AllureAttachmentManager() {}

    /**
     * Captures a full-page screenshot using ScreenshotManager and attaches it to Allure.
     *
     * @param name   Attachment name
     * @param driver WebDriver instance
     * @return Raw screenshot byte array
     */
    @Attachment(value = "{0}", type = "image/png")
    public static byte[] attachScreenshot(String name, WebDriver driver) {
        log.info("Requesting Allure screenshot attachment: '{}'", name);
        try {
            byte[] screenshot = ScreenshotManager.captureFullPageAsBytes(driver, name);
            log.info("Screenshot '{}' attached to Allure successfully", name);
            return screenshot;
        } catch (FrameworkException e) {
            log.error("Failed to attach screenshot '{}' to Allure due to media capture exception", name, e);
            throw e;
        }
    }

    /**
     * Grabs a recorded video file using Java NIO and attaches it to Allure.
     *
     * @param videoPath Location of the video file
     * @return Raw video byte array
     */
    @Attachment(value = "Test Video", type = "video/mp4")
    public static byte[] attachVideo(String videoPath) {
        log.info("Requesting Allure video attachment from path: '{}'", videoPath);
        if (videoPath == null) {
            String errorMsg = "Video path is null; cannot attach video to Allure";
            log.error(errorMsg);
            throw new FrameworkException(errorMsg);
        }
        try {
            byte[] videoBytes = Files.readAllBytes(Paths.get(videoPath));
            log.info("Video from path '{}' attached to Allure successfully (size: {} bytes)", videoPath, videoBytes.length);
            return videoBytes;
        } catch (IOException | SecurityException e) {
            String errorMsg = "Failed to read video file for Allure attachment at path: " + videoPath;
            log.error(errorMsg, e);
            throw new FrameworkException(errorMsg, e);
        }
    }

    /**
     * Attaches a custom text log to Allure.
     *
     * @param name    Attachment name
     * @param message Text contents
     * @return Message string
     */
    @Attachment(value = "{0}", type = "text/plain")
    public static String attachTextLog(String name, String message) {
        log.info("Attaching text log '{}' to Allure", name);
        return message;
    }
}
