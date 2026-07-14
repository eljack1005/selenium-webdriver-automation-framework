package com.AutomationExercises.utils.mediaCapture;

import com.AutomationExercises.utils.exceptions.FrameworkException;
import org.monte.media.Format;
import org.monte.media.math.Rational;
import org.monte.screenrecorder.ScreenRecorder;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.awt.*;
import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;

import static org.monte.media.FormatKeys.*;
import static org.monte.media.VideoFormatKeys.*;

/**
 * Utility class to record the screen during test execution using Monte Media Library.
 * Coordinates starting, stopping, and saving of test video runs.
 */
public final class VideoRecorderManager {

    private static final Logger log = LoggerFactory.getLogger(VideoRecorderManager.class);
    private static final String VIDEO_DIR = "target/videos";
    private static ScreenRecorder screenRecorder;
    private static String currentVideoPath;

    private VideoRecorderManager() {}

    /**
     * Starts screen recording for the given test name.
     *
     * @param testName The name of the test to record
     * @throws FrameworkException if recording setup fails
     */
    public static synchronized void startRecording(String testName) {
        log.info("Starting screen recording for test: {}", testName);
        if (GraphicsEnvironment.isHeadless()) {
            log.warn("Headless graphics environment detected; screen recording is disabled for test: {}", testName);
            currentVideoPath = null;
            return;
        }
        try {
            Path videoPath = Paths.get(VIDEO_DIR);
            if (!Files.exists(videoPath)) {
                Files.createDirectories(videoPath);
            }

            GraphicsConfiguration gc = GraphicsEnvironment
                    .getLocalGraphicsEnvironment()
                    .getDefaultScreenDevice()
                    .getDefaultConfiguration();

            File folder = videoPath.toFile();
            currentVideoPath = videoPath.resolve(testName + ".avi").toAbsolutePath().toString();

            screenRecorder = new SpecializedScreenRecorder(gc,
                    gc.getBounds(),
                    new Format(MediaTypeKey, MediaType.FILE, MimeTypeKey, MIME_AVI),
                    new Format(MediaTypeKey, MediaType.VIDEO, EncodingKey, ENCODING_AVI_TECHSMITH_SCREEN_CAPTURE,
                            CompressorNameKey, ENCODING_AVI_TECHSMITH_SCREEN_CAPTURE, DepthKey, 24, FrameRateKey,
                            Rational.valueOf(15), QualityKey, 1.0f, KeyFrameIntervalKey, 15 * 60),
                    new Format(MediaTypeKey, MediaType.VIDEO, EncodingKey, "black", FrameRateKey, Rational.valueOf(30)),
                    null,
                    folder,
                    testName);

            screenRecorder.start();
            log.info("Screen recording started successfully. Video will be saved at: {}", currentVideoPath);
        } catch (IOException | AWTException e) {
            String errorMsg = "Failed to start screen recording for test: " + testName;
            log.error(errorMsg, e);
            throw new FrameworkException(errorMsg, e);
        }
    }

    /**
     * Stops the active screen recording session.
     *
     * @throws FrameworkException if stopping fails
     */
    public static synchronized void stopRecording() {
        log.info("Stopping screen recording");
        if (screenRecorder == null) {
            log.warn("No active screen recording session found to stop");
            return;
        }
        try {
            screenRecorder.stop();
            log.info("Screen recording stopped successfully. Saved at: {}", currentVideoPath);
        } catch (IOException e) {
            String errorMsg = "Failed to stop screen recording";
            log.error(errorMsg, e);
            throw new FrameworkException(errorMsg, e);
        } finally {
            screenRecorder = null;
        }
    }

    /**
     * Retrieves the path where the current video file is stored.
     *
     * @return Video path string
     */
    public static synchronized String getCurrentVideoPath() {
        return currentVideoPath;
    }
}
