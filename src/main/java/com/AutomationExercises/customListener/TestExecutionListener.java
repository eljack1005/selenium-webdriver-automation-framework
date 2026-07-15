package com.AutomationExercises.customListener;

import com.AutomationExercises.drivers.DriverManager;
import com.AutomationExercises.utils.ConfigManager;
import com.AutomationExercises.utils.mediaCapture.VideoRecorderManager;
import com.AutomationExercises.utils.report.AllureAttachmentManager;
import com.AutomationExercises.utils.report.AllureEnvironmentManager;
import org.openqa.selenium.WebDriver;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.testng.ISuite;
import org.testng.ISuiteListener;
import org.testng.ITestContext;
import org.testng.ITestListener;
import org.testng.ITestResult;

import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;

/**
 * TestNG listener implementing ITestListener and ISuiteListener to capture test execution events,
 * manage screen recording, handle failures (screenshots & video attachments), and write Allure environment file.
 */
public class TestExecutionListener implements ITestListener, ISuiteListener {

    private static final Logger log = LoggerFactory.getLogger(TestExecutionListener.class);

    @Override
    public void onStart(ISuite suite) {
        log.info("Suite started: {}", suite.getName());
    }

    @Override
    public void onFinish(ISuite suite) {
        log.info("Suite finished: {}", suite.getName());
        try {
            log.info("Generating Allure environment file...");
            String browserName = "N/A";
            String environmentUrl = "N/A";
            try {
                browserName = ConfigManager.getProperty("browser.type");
                environmentUrl = ConfigManager.getProperty("env.url");
            } catch (Exception e) {
                log.warn("Could not retrieve browser.type or env.url from configuration: {}", e.getMessage());
            }
            AllureEnvironmentManager.generateEnvironmentFile(browserName, environmentUrl);
        } catch (Exception e) {
            log.error("Failed to generate Allure environment file at suite completion", e);
        }
    }

    @Override
    public void onTestStart(ITestResult result) {
        String testName = result.getMethod().getMethodName();
        log.info("Starting test: {}", testName);
        
        try {
            boolean recordVideo = false;
            try {
                recordVideo = ConfigManager.getBooleanProperty("video.recording.enabled");
            } catch (Exception e) {
                log.debug("Key 'video.recording.enabled' not found in configuration, defaulting to false");
            }

            if (recordVideo) {
                log.info("Video recording is enabled. Starting screen capture...");
                VideoRecorderManager.startRecording(testName);
            }
        } catch (Exception e) {
            log.error("Exception occurred while starting screen recording for test: {}", testName, e);
        }
    }

    @Override
    public void onTestSuccess(ITestResult result) {
        String testName = result.getMethod().getMethodName();
        log.info("✅ PASS: {}", testName);
        
        try {
            VideoRecorderManager.stopRecording();
            
            // Clean up success video file to save disk space
            String videoPathStr = VideoRecorderManager.getCurrentVideoPath();
            if (videoPathStr != null) {
                Path videoPath = Paths.get(videoPathStr);
                if (Files.exists(videoPath)) {
                    Files.delete(videoPath);
                    log.info("Successfully deleted video file for passed test: {}", videoPathStr);
                }
            }
        } catch (Exception e) {
            log.warn("Exception occurred during post-success cleanup for test: {}", testName, e);
        }
    }

    @Override
    public void onTestFailure(ITestResult result) {
        String testName = result.getMethod().getMethodName();
        log.error("❌ FAIL: {}", testName, result.getThrowable());
        
        WebDriver driver = null;
        try {
            driver = DriverManager.getDriver();
        } catch (Exception e) {
            log.error("Could not retrieve active driver instance from DriverManager", e);
        }

        // Attach screenshot
        if (driver != null) {
            try {
                log.info("Capturing failure screenshot for test: {}", testName);
                AllureAttachmentManager.attachScreenshot(testName, driver);
            } catch (Exception e) {
                log.error("Failed to capture and attach failure screenshot", e);
            }
        } else {
            log.warn("WebDriver instance is null; skipping failure screenshot capture");
        }

        // Handle video recording
        try {
            VideoRecorderManager.stopRecording();
            String videoPath = VideoRecorderManager.getCurrentVideoPath();
            if (videoPath != null && Files.exists(Paths.get(videoPath))) {
                log.info("Attaching failure video recording: {}", videoPath);
                AllureAttachmentManager.attachVideo(videoPath);
            }
        } catch (Exception e) {
            log.error("Failed to capture and attach failure video recording", e);
        }
    }

    @Override
    public void onTestSkipped(ITestResult result) {
        String testName = result.getMethod().getMethodName();
        log.warn("⚠️ SKIPPED: {}", testName);
    }

    @Override
    public void onTestFailedButWithinSuccessPercentage(ITestResult result) {}

    @Override
    public void onStart(ITestContext context) {}

    @Override
    public void onFinish(ITestContext context) {}
}
