package com.AutomationExercises.utils;

import com.AutomationExercises.utils.exceptions.FrameworkException;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

import java.io.IOException;
import java.nio.file.*;
import java.time.Duration;
import java.util.Comparator;
import java.util.stream.Stream;

/**
 * Utility class for directory and file system operations using Java NIO.
 * Fully integrated with Log4j2 and cross-platform OS path helpers.
 */
public final class FileIOUtils {

    private static final Logger logger = LogManager.getLogger(FileIOUtils.class);

    // Prevent instantiation
    private FileIOUtils() {}

    /**
     * Safely creates a folder and any necessary parent folders if it does not exist.
     *
     * @param path The path of the directory to create.
     * @throws FrameworkException if an I/O or security error occurs.
     */
    public static void createDirectory(String path) {
        if (path == null) {
            throw new FrameworkException("Directory path cannot be null");
        }
        Path dirPath = Paths.get(path);
        try {
            if (!Files.exists(dirPath)) {
                Files.createDirectories(dirPath);
                logger.info("Successfully created directory (and parent directories if missing) at: {}", path);
            } else {
                logger.info("Directory already exists, skip creation: {}", path);
            }
        } catch (IOException | SecurityException e) {
            String errorMsg = "Failed to create directory at: " + path;
            logger.error(errorMsg, e);
            throw new FrameworkException(errorMsg, e);
        }
    }

    /**
     * Deletes all files and folders inside the directory, leaving the directory itself.
     * Useful for wiping old screenshots or downloads before starting a run.
     *
     * @param path The path of the directory to clean.
     * @throws FrameworkException if directory doesn't exist, is not a directory, or cleaning fails.
     */
    public static void cleanDirectory(String path) {
        if (path == null) {
            throw new FrameworkException("Directory path cannot be null");
        }
        Path dirPath = Paths.get(path);
        if (!Files.exists(dirPath)) {
            String errorMsg = "Directory does not exist for cleaning: " + path;
            logger.error(errorMsg);
            throw new FrameworkException(errorMsg);
        }
        if (!Files.isDirectory(dirPath)) {
            String errorMsg = "Path is not a directory: " + path;
            logger.error(errorMsg);
            throw new FrameworkException(errorMsg);
        }

        try (Stream<Path> walk = Files.walk(dirPath)) {
            walk.sorted(Comparator.reverseOrder())
                .filter(p -> !p.equals(dirPath))
                .forEach(p -> {
                    try {
                        Files.delete(p);
                        logger.info("Deleted nested path: {}", p);
                    } catch (IOException | SecurityException e) {
                        String errorMsg = "Failed to delete: " + p;
                        logger.error(errorMsg, e);
                        throw new FrameworkException(errorMsg, e);
                    }
                });
            logger.info("Successfully cleaned directory: {}", path);
        } catch (IOException | SecurityException e) {
            String errorMsg = "Error cleanDirectory on: " + path;
            logger.error(errorMsg, e);
            throw new FrameworkException(errorMsg, e);
        }
    }

    /**
     * Verifies if a file exists.
     *
     * @param filePath The path of the file to verify.
     * @return true if the file exists and is a regular file, false otherwise.
     * @throws FrameworkException if a security error occurs.
     */
    public static boolean isFileExisting(String filePath) {
        if (filePath == null) {
            throw new FrameworkException("File path cannot be null");
        }
        Path path = Paths.get(filePath);
        try {
            boolean exists = Files.exists(path) && Files.isRegularFile(path);
            logger.info("File existence check for '{}': {}", filePath, exists);
            return exists;
        } catch (SecurityException e) {
            String errorMsg = "Security exception checking existence for file: " + filePath;
            logger.error(errorMsg, e);
            throw new FrameworkException(errorMsg, e);
        }
    }

    /**
     * Explicitly loops and waits until a file appears in the directory and is completely written to the disk (size > 0).
     *
     * @param filePath The path of the file to wait for.
     * @param timeout  The maximum time to wait.
     * @return true if the file is successfully downloaded and fully written within the timeout, false otherwise.
     * @throws FrameworkException if the wait is interrupted.
     */
    public static boolean waitForFileToDownload(String filePath, Duration timeout) {
        if (filePath == null) {
            throw new FrameworkException("File path cannot be null");
        }
        if (timeout == null) {
            throw new FrameworkException("Timeout duration cannot be null");
        }

        Path path = Paths.get(filePath);
        long endTime = System.currentTimeMillis() + timeout.toMillis();
        long pollInterval = 500; // ms
        logger.info("Waiting for file to download: {} (Timeout: {}s)", filePath, timeout.toSeconds());

        while (System.currentTimeMillis() < endTime) {
            try {
                if (Files.exists(path) && Files.isRegularFile(path)) {
                    long size = Files.size(path);
                    if (size > 0) {
                        // Polling to ensure size is stable and file writing is complete
                        Thread.sleep(200);
                        long nextSize = Files.size(path);
                        if (size == nextSize) {
                            logger.info("File download check: '{}' is ready and fully written. Size: {} bytes", filePath, size);
                            return true;
                        }
                    }
                }
            } catch (IOException | SecurityException e) {
                // Ignore temporary I/O or access exceptions while file is being written
                logger.debug("File '{}' is still being written or locked: {}", filePath, e.getMessage());
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
                String errorMsg = "Thread interrupted while waiting for file download: " + filePath;
                logger.error(errorMsg, e);
                throw new FrameworkException(errorMsg, e);
            }

            try {
                Thread.sleep(pollInterval);
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
                String errorMsg = "Thread interrupted while waiting for file download: " + filePath;
                logger.error(errorMsg, e);
                throw new FrameworkException(errorMsg, e);
            }
        }

        logger.warn("File download timeout reached. File '{}' not found or size remained 0.", filePath);
        return false;
    }

    /**
     * Returns the name of the operating system.
     *
     * @return OS name string.
     */
    public static String getOSName() {
        return System.getProperty("os.name");
    }

    /**
     * Checks if the OS is Windows.
     *
     * @return true if Windows, false otherwise.
     */
    public static boolean isWindows() {
        boolean result = getOSName().toLowerCase().contains("win");
        logger.debug("Checking if OS is Windows: {}", result);
        return result;
    }

    /**
     * Checks if the OS is Mac.
     *
     * @return true if Mac, false otherwise.
     */
    public static boolean isMac() {
        boolean result = getOSName().toLowerCase().contains("mac");
        logger.debug("Checking if OS is Mac: {}", result);
        return result;
    }

    /**
     * Checks if the OS is Linux.
     *
     * @return true if Linux, false otherwise.
     */
    public static boolean isLinux() {
        String os = getOSName().toLowerCase();
        boolean result = os.contains("nix") || os.contains("nux") || os.contains("aix");
        logger.debug("Checking if OS is Linux: {}", result);
        return result;
    }

    /**
     * Converts a relative path into an absolute project path.
     * Handles file separator conversion (/ vs \) based on the operating system.
     *
     * @param relativePath The project-relative path (e.g., "src/main/resources").
     * @return The absolute path as a String with correct system separators.
     * @throws FrameworkException if the path cannot be mapped.
     */
    public static String getAbsoluteProjectMapping(String relativePath) {
        if (relativePath == null) {
            throw new FrameworkException("Relative path cannot be null");
        }
        try {
            // Replace standard slashes and backslashes with the system-specific file separator
            String separator = FileSystems.getDefault().getSeparator();
            String normalizedPath = relativePath.replace("/", separator).replace("\\", separator);
            
            Path projectRoot = Paths.get(System.getProperty("user.dir"));
            Path resolvedPath = projectRoot.resolve(normalizedPath).toAbsolutePath().normalize();
            
            String absolutePathStr = resolvedPath.toString();
            logger.info("Successfully mapped relative path '{}' to absolute path: '{}'", relativePath, absolutePathStr);
            return absolutePathStr;
        } catch (Exception e) {
            String errorMsg = "Failed to map relative path: " + relativePath;
            logger.error(errorMsg, e);
            throw new FrameworkException(errorMsg, e);
        }
    }
}
