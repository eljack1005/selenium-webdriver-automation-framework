package com.AutomationExercises.utils.report;

import com.AutomationExercises.utils.exceptions.FrameworkException;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.io.IOException;
import java.io.OutputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.Properties;

/**
 * Utility to write the environment.properties file into the Allure results directory.
 */
public final class AllureEnvironmentManager {

    private static final Logger log = LoggerFactory.getLogger(AllureEnvironmentManager.class);

    // Prevent instantiation
    private AllureEnvironmentManager() {}

    /**
     * Dynamically generates the environment.properties file for Allure.
     *
     * @param browserName    The browser used for the test run
     * @param environmentUrl The base environment URL tested
     * @throws FrameworkException if writing the properties file fails
     */
    public static void generateEnvironmentFile(String browserName, String environmentUrl) {
        Properties properties = new Properties();

        properties.setProperty("Browser", browserName != null ? browserName : "N/A");
        properties.setProperty("Environment URL", environmentUrl != null ? environmentUrl : "N/A");
        properties.setProperty("OS Name", System.getProperty("os.name", "N/A"));
        properties.setProperty("OS Version", System.getProperty("os.version", "N/A"));
        properties.setProperty("OS Architecture", System.getProperty("os.arch", "N/A"));
        properties.setProperty("Java Version", System.getProperty("java.version", "N/A"));
        properties.setProperty("Java Vendor", System.getProperty("java.vendor", "N/A"));

        Path directoryPath = Paths.get(AllureConstants.RESULTS_DIRECTORY);
        Path filePath = directoryPath.resolve(AllureConstants.ENVIRONMENT_PROPERTIES_NAME);

        try {
            if (!Files.exists(directoryPath)) {
                Files.createDirectories(directoryPath);
                log.info("Created Allure results directory: {}", directoryPath.toAbsolutePath());
            }

            try (OutputStream output = Files.newOutputStream(filePath)) {
                properties.store(output, "Allure Environment Properties");
            }

            log.info("Allure environment properties successfully saved at: {}", filePath.toAbsolutePath());

        } catch (IOException | SecurityException e) {
            String errorMsg = "Failed to generate Allure environment.properties file at: " + filePath.toAbsolutePath();
            log.error(errorMsg, e);
            throw new FrameworkException(errorMsg, e);
        }
    }
}
