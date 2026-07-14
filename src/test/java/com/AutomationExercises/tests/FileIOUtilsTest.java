package com.AutomationExercises.tests;

import com.AutomationExercises.utils.FileIOUtils;
import com.AutomationExercises.utils.exceptions.FrameworkException;
import org.testng.Assert;
import org.testng.annotations.Test;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.time.Duration;
import java.util.concurrent.Executors;
import java.util.concurrent.ScheduledExecutorService;
import java.util.concurrent.TimeUnit;

public class FileIOUtilsTest {

    @Test
    public void testCreateDirectoryAndCleanDirectory() throws IOException {
        String tempDir = FileIOUtils.getAbsoluteProjectMapping("target/temp_test_dir");
        Path tempPath = Paths.get(tempDir);
        
        // Ensure clean state before test
        if (Files.exists(tempPath)) {
            try {
                FileIOUtils.cleanDirectory(tempDir);
                Files.delete(tempPath);
            } catch (Exception e) {
                // Ignore cleanup failures
            }
        }

        // Test creation
        FileIOUtils.createDirectory(tempDir);
        Assert.assertTrue(Files.exists(tempPath), "Directory should exist after creation");
        Assert.assertTrue(Files.isDirectory(tempPath), "Path should be a directory");

        // Test double-creation (should not throw and just log)
        FileIOUtils.createDirectory(tempDir);

        // Create dummy nested files and directory
        Path nestedFile = tempPath.resolve("dummy.txt");
        Path nestedDir = tempPath.resolve("nested_folder");
        Path nestedDirFile = nestedDir.resolve("nested_dummy.txt");

        Files.writeString(nestedFile, "Hello World");
        Files.createDirectories(nestedDir);
        Files.writeString(nestedDirFile, "Nested Hello");

        Assert.assertTrue(Files.exists(nestedFile), "Nested file should exist");
        Assert.assertTrue(Files.exists(nestedDirFile), "Nested file inside subdirectory should exist");

        // Test clean
        FileIOUtils.cleanDirectory(tempDir);
        
        Assert.assertTrue(Files.exists(tempPath), "Parent directory should still exist after clean");
        Assert.assertFalse(Files.exists(nestedFile), "Nested file should be deleted");
        Assert.assertFalse(Files.exists(nestedDir), "Nested directory should be deleted");

        // Cleanup
        Files.delete(tempPath);
    }

    @Test
    public void testIsFileExisting() {
        String absolutePom = FileIOUtils.getAbsoluteProjectMapping("pom.xml");
        Assert.assertTrue(FileIOUtils.isFileExisting(absolutePom), "pom.xml should exist at project root");

        String nonExistentFile = FileIOUtils.getAbsoluteProjectMapping("nonexistent_file.xyz");
        Assert.assertFalse(FileIOUtils.isFileExisting(nonExistentFile), "Non-existent file check should return false");
    }

    @Test
    public void testWaitForFileToDownloadSuccess() throws IOException {
        String downloadFileName = "target/temp_download_" + System.currentTimeMillis() + ".txt";
        String downloadFilePathStr = FileIOUtils.getAbsoluteProjectMapping(downloadFileName);
        Path downloadFilePath = Paths.get(downloadFilePathStr);

        // Delete if already exists
        Files.deleteIfExists(downloadFilePath);

        // Asynchronously create and write to the file after 1 second
        ScheduledExecutorService executor = Executors.newSingleThreadScheduledExecutor();
        executor.schedule(() -> {
            try {
                // Simulate slow write by writing empty first, then adding size
                Files.createFile(downloadFilePath);
                Thread.sleep(100);
                Files.writeString(downloadFilePath, "download completed content");
            } catch (Exception e) {
                e.printStackTrace();
            }
        }, 1, TimeUnit.SECONDS);

        try {
            boolean success = FileIOUtils.waitForFileToDownload(downloadFilePathStr, Duration.ofSeconds(5));
            Assert.assertTrue(success, "waitForFileToDownload should return true when file is successfully written");
            Assert.assertTrue(Files.exists(downloadFilePath), "Downloaded file should exist");
            Assert.assertTrue(Files.size(downloadFilePath) > 0, "Downloaded file size should be > 0");
        } finally {
            executor.shutdown();
            Files.deleteIfExists(downloadFilePath);
        }
    }

    @Test
    public void testWaitForFileToDownloadTimeout() {
        String nonexistentFilePath = FileIOUtils.getAbsoluteProjectMapping("target/never_created_file.txt");
        boolean success = FileIOUtils.waitForFileToDownload(nonexistentFilePath, Duration.ofSeconds(2));
        Assert.assertFalse(success, "waitForFileToDownload should return false on timeout");
    }

    @Test
    public void testOSNameAndHelpers() {
        String osName = FileIOUtils.getOSName();
        Assert.assertNotNull(osName, "OS Name property should not be null");

        boolean win = FileIOUtils.isWindows();
        boolean mac = FileIOUtils.isMac();
        boolean linux = FileIOUtils.isLinux();

        System.out.println("[FileIOUtilsTest] Detected OS: " + osName);
        System.out.println("[FileIOUtilsTest] Is Windows: " + win + ", Is Mac: " + mac + ", Is Linux: " + linux);

        // At least one of them should be true if we are running in common OSes
        Assert.assertTrue(win || mac || linux, "OS should be recognized as Windows, Mac, or Linux");

        // Verify exclusivity
        if (win) {
            Assert.assertFalse(mac);
            Assert.assertFalse(linux);
        } else if (mac) {
            Assert.assertFalse(win);
            Assert.assertFalse(linux);
        } else {
            Assert.assertFalse(win);
            Assert.assertFalse(mac);
        }
    }

    @Test
    public void testGetAbsoluteProjectMapping() {
        String relative = "src/main/resources";
        String absolute = FileIOUtils.getAbsoluteProjectMapping(relative);
        
        Assert.assertNotNull(absolute);
        Path absolutePath = Paths.get(absolute);
        Assert.assertTrue(absolutePath.isAbsolute(), "Mapped path must be absolute");

        // Verify correct separators in return path based on OS
        if (FileIOUtils.isWindows()) {
            Assert.assertTrue(absolute.contains("\\"), "Windows path should contain backslash");
            Assert.assertFalse(absolute.contains("/"), "Windows absolute path should not contain forward slash");
        } else {
            Assert.assertTrue(absolute.contains("/"), "Unix path should contain forward slash");
        }
    }

    @Test(expectedExceptions = FrameworkException.class)
    public void testCleanDirectoryNonExistentThrowsException() {
        FileIOUtils.cleanDirectory("target/non_existent_folder_abc_123");
    }
}
