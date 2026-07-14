package com.AutomationExercises.tests;

import com.AutomationExercises.utils.report.AllureConstants;
import com.AutomationExercises.utils.report.AllureEnvironmentManager;
import com.AutomationExercises.utils.report.AllureReportGenerator;
import org.testng.Assert;
import org.testng.annotations.Test;

import java.io.IOException;
import java.io.InputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.Properties;

public class AllurePostExecutionTest {

    @Test
    public void testGenerateEnvironmentFile() throws IOException {
        Path resultsDir = Paths.get(AllureConstants.RESULTS_DIRECTORY);
        Path envFile = resultsDir.resolve(AllureConstants.ENVIRONMENT_PROPERTIES_NAME);

        // Ensure deleted first
        Files.deleteIfExists(envFile);

        String testBrowser = "Firefox-Mock";
        String testUrl = "https://mock-env.allure.com";

        AllureEnvironmentManager.generateEnvironmentFile(testBrowser, testUrl);

        Assert.assertTrue(Files.exists(envFile), "environment.properties should be created");

        Properties loaded = new Properties();
        try (InputStream in = Files.newInputStream(envFile)) {
            loaded.load(in);
        }

        Assert.assertEquals(loaded.getProperty("Browser"), testBrowser);
        Assert.assertEquals(loaded.getProperty("Environment URL"), testUrl);
        Assert.assertNotNull(loaded.getProperty("OS Name"));
        Assert.assertNotNull(loaded.getProperty("Java Version"));

        // Cleanup
        Files.deleteIfExists(envFile);
    }

    @Test
    public void testReportGenerationCompilation() {
        // We will run AllureReportGenerator which compiles the report and starts the serve server.
        // To verify it runs without crashing, we invoke it.
        try {
            AllureReportGenerator.generateAndServeReport();
            Assert.assertTrue(true, "Allure report generation triggered without exception");
        } catch (Exception e) {
            Assert.fail("Failed to run Allure report generator: " + e.getMessage(), e);
        }
    }
}
