package com.AutomationExercises.tests;

import com.AutomationExercises.utils.exceptions.FrameworkException;
import com.AutomationExercises.utils.mediaCapture.ScreenshotManager;
import com.AutomationExercises.utils.mediaCapture.VideoRecorderManager;
import com.AutomationExercises.utils.report.AllureAttachmentManager;
import org.openqa.selenium.OutputType;
import org.openqa.selenium.TakesScreenshot;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.testng.Assert;
import org.testng.annotations.Test;

import java.awt.GraphicsEnvironment;
import java.io.IOException;
import java.lang.reflect.Proxy;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;

public class MediaCaptureAndReportingTest {

    @Test
    public void testScreenshotManagerFullPage() {
        byte[] expectedBytes = new byte[]{1, 3, 5, 7};
        WebDriver mockDriver = (WebDriver) Proxy.newProxyInstance(
                MediaCaptureAndReportingTest.class.getClassLoader(),
                new Class<?>[]{WebDriver.class, TakesScreenshot.class},
                (proxy, method, args) -> {
                    if (method.getName().equals("getScreenshotAs")) {
                        if (args.length > 0 && args[0] == OutputType.BYTES) {
                            return expectedBytes;
                        }
                    }
                    return null;
                }
        );

        byte[] result = ScreenshotManager.captureFullPageAsBytes(mockDriver);
        Assert.assertEquals(result, expectedBytes);
    }

    @Test(expectedExceptions = FrameworkException.class)
    public void testScreenshotManagerFullPageNullDriver() {
        ScreenshotManager.captureFullPageAsBytes(null);
    }

    @Test
    public void testScreenshotManagerElement() {
        byte[] expectedBytes = new byte[]{2, 4, 6, 8};
        WebElement mockElement = (WebElement) Proxy.newProxyInstance(
                MediaCaptureAndReportingTest.class.getClassLoader(),
                new Class<?>[]{WebElement.class, TakesScreenshot.class},
                (proxy, method, args) -> {
                    if (method.getName().equals("getScreenshotAs")) {
                        if (args.length > 0 && args[0] == OutputType.BYTES) {
                            return expectedBytes;
                        }
                    }
                    return null;
                }
        );

        byte[] result = ScreenshotManager.captureElementAsBytes(mockElement);
        Assert.assertEquals(result, expectedBytes);
    }

    @Test(expectedExceptions = FrameworkException.class)
    public void testScreenshotManagerElementNull() {
        ScreenshotManager.captureElementAsBytes(null);
    }

    @Test
    public void testVideoRecorderManagerLifecycle() throws IOException {
        String testName = "TestRecordingRun";
        Path videoPath = Paths.get("target/videos", testName + ".avi");

        // Cleanup before test
        Files.deleteIfExists(videoPath);

        VideoRecorderManager.startRecording(testName);
        
        // Wait a brief moment to record
        try {
            Thread.sleep(500);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }

        VideoRecorderManager.stopRecording();

        if (!GraphicsEnvironment.isHeadless()) {
            Assert.assertTrue(Files.exists(videoPath), "Video recording file should exist on non-headless system");
            Assert.assertTrue(Files.size(videoPath) > 0, "Video recording file size should be greater than 0");
            Files.deleteIfExists(videoPath);
        } else {
            System.out.println("Headless environment verified. Screen recorder skipped gracefully.");
            Assert.assertNull(VideoRecorderManager.getCurrentVideoPath());
        }
    }

    @Test
    public void testAllureAttachmentManagerBridge() throws IOException {
        byte[] expectedBytes = new byte[]{100, 101, 102};
        WebDriver mockDriver = (WebDriver) Proxy.newProxyInstance(
                MediaCaptureAndReportingTest.class.getClassLoader(),
                new Class<?>[]{WebDriver.class, TakesScreenshot.class},
                (proxy, method, args) -> {
                    if (method.getName().equals("getScreenshotAs")) {
                        return expectedBytes;
                    }
                    return null;
                }
        );

        // Test screenshot attachment delegation
        byte[] resultBytes = AllureAttachmentManager.attachScreenshot("BridgeScreenshotTest", mockDriver);
        Assert.assertEquals(resultBytes, expectedBytes);

        // Test text attachment delegation
        String textResult = AllureAttachmentManager.attachTextLog("LogName", "LogMessage");
        Assert.assertEquals(textResult, "LogMessage");

        // Test video attachment delegation (write dummy file first)
        Path tempVideo = Paths.get("target/videos/temp_bridge.avi");
        Files.createDirectories(tempVideo.getParent());
        Files.write(tempVideo, expectedBytes);

        byte[] videoBytes = AllureAttachmentManager.attachVideo(tempVideo.toString());
        Assert.assertEquals(videoBytes, expectedBytes);

        // Cleanup
        Files.deleteIfExists(tempVideo);
    }
}
