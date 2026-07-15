package com.AutomationExercises.tests;

import com.AutomationExercises.customListener.TestExecutionListener;
import com.AutomationExercises.drivers.DriverManager;
import com.AutomationExercises.utils.report.AllureConstants;
import org.openqa.selenium.OutputType;
import org.openqa.selenium.TakesScreenshot;
import org.openqa.selenium.WebDriver;
import org.testng.Assert;
import org.testng.ISuite;
import org.testng.ITestNGMethod;
import org.testng.ITestResult;
import org.testng.annotations.Test;

import java.io.IOException;
import java.lang.reflect.Proxy;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;

public class TestExecutionListenerTest {

    @Test
    public void testListenerOnStartAndOnFinishSuite() throws IOException {
        ISuite mockSuite = (ISuite) Proxy.newProxyInstance(
                TestExecutionListenerTest.class.getClassLoader(),
                new Class<?>[]{ISuite.class},
                (proxy, method, args) -> {
                    if (method.getName().equals("getName")) {
                        return "MockSuite";
                    }
                    return null;
                }
        );

        TestExecutionListener listener = new TestExecutionListener();
        listener.onStart(mockSuite);

        // Delete env file to verify creation on finish
        Path envFile = Paths.get(AllureConstants.RESULTS_DIRECTORY, AllureConstants.ENVIRONMENT_PROPERTIES_NAME);
        Files.deleteIfExists(envFile);

        listener.onFinish(mockSuite);

        Assert.assertTrue(Files.exists(envFile), "environment.properties should be generated on suite completion");
        Files.deleteIfExists(envFile);
    }

    @Test
    public void testListenerTestStartSuccessAndFailureLifecycle() throws IOException {
        ITestNGMethod mockMethod = (ITestNGMethod) Proxy.newProxyInstance(
                TestExecutionListenerTest.class.getClassLoader(),
                new Class<?>[]{ITestNGMethod.class},
                (proxy, method, args) -> {
                    if (method.getName().equals("getMethodName")) {
                        return "testDummyLifecycle";
                    }
                    return null;
                }
        );

        ITestResult mockResult = (ITestResult) Proxy.newProxyInstance(
                TestExecutionListenerTest.class.getClassLoader(),
                new Class<?>[]{ITestResult.class},
                (proxy, method, args) -> {
                    if (method.getName().equals("getMethod")) {
                        return mockMethod;
                    }
                    if (method.getName().equals("getThrowable")) {
                        return new RuntimeException("Simulated Failure Exception");
                    }
                    return null;
                }
        );

        TestExecutionListener listener = new TestExecutionListener();

        // 1. Test Start (Starts video recording)
        listener.onTestStart(mockResult);

        // 2. Test Success (Stops recording, deletes video)
        listener.onTestSuccess(mockResult);
        Path successVideoPath = Paths.get("target/videos/testDummyLifecycle.avi");
        Assert.assertFalse(Files.exists(successVideoPath), "Success video should be cleaned up / deleted");

        // 3. Test Failure (Captures screenshot, stops recording, attaches video)
        byte[] expectedScreenshotBytes = new byte[]{1, 2, 3};
        WebDriver mockDriver = (WebDriver) Proxy.newProxyInstance(
                TestExecutionListenerTest.class.getClassLoader(),
                new Class<?>[]{WebDriver.class, TakesScreenshot.class},
                (proxy, method, args) -> {
                    if (method.getName().equals("getScreenshotAs")) {
                        return expectedScreenshotBytes;
                    }
                    return null;
                }
        );
        DriverManager.setDriver(mockDriver);

        // Start recording again for failure flow
        listener.onTestStart(mockResult);
        
        // Trigger failure
        listener.onTestFailure(mockResult);

        // Cleanup DriverManager
        DriverManager.unload();
    }

    @Test
    public void testSpiConfigurationFile() throws IOException {
        Path spiFile = Paths.get("src/main/resources/META-INF/services/org.testng.ITestListener");
        Assert.assertTrue(Files.exists(spiFile), "SPI registration file must exist");
        String content = Files.readString(spiFile).trim();
        Assert.assertEquals(content, "com.AutomationExercises.customListener.TestExecutionListener", 
                "SPI must register the correct custom listener class");
    }
}
