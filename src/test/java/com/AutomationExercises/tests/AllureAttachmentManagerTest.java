package com.AutomationExercises.tests;

import com.AutomationExercises.utils.exceptions.FrameworkException;
import com.AutomationExercises.utils.report.AllureAttachmentManager;
import com.AutomationExercises.utils.report.AllureConstants;
import org.openqa.selenium.OutputType;
import org.openqa.selenium.TakesScreenshot;
import org.openqa.selenium.WebDriver;
import org.testng.Assert;
import org.testng.annotations.Test;

import java.lang.reflect.Proxy;

public class AllureAttachmentManagerTest {

    @Test
    public void testAllureConstants() {
        Assert.assertEquals(AllureConstants.RESULTS_DIRECTORY, "target/allure-results");
        Assert.assertEquals(AllureConstants.ENVIRONMENT_PROPERTIES_NAME, "environment.properties");
        Assert.assertEquals(AllureConstants.TEXT_PLAIN, "text/plain");
        Assert.assertEquals(AllureConstants.IMAGE_PNG, "image/png");
        Assert.assertEquals(AllureConstants.APPLICATION_JSON, "application/json");
        Assert.assertEquals(AllureConstants.APPLICATION_XML, "application/xml");
    }

    @Test
    public void testAttachTextLog() {
        String name = "TestLog";
        String message = "This is a test message";
        String attached = AllureAttachmentManager.attachTextLog(name, message);
        Assert.assertEquals(attached, message);
    }

    @Test(expectedExceptions = FrameworkException.class)
    public void testAttachScreenshotNullDriverThrowsException() {
        AllureAttachmentManager.attachScreenshot("NullDriverTest", null);
    }

    @Test
    public void testAttachScreenshotSuccess() {
        byte[] expectedScreenshotBytes = new byte[]{10, 20, 30, 40};

        // Create a Dynamic Proxy that implements both WebDriver and TakesScreenshot
        WebDriver mockDriver = (WebDriver) Proxy.newProxyInstance(
                AllureAttachmentManagerTest.class.getClassLoader(),
                new Class<?>[]{WebDriver.class, TakesScreenshot.class},
                (proxy, method, args) -> {
                    if (method.getName().equals("getScreenshotAs")) {
                        // OutputType is the first argument, verify it is OutputType.BYTES
                        if (args.length > 0 && args[0] == OutputType.BYTES) {
                            return expectedScreenshotBytes;
                        }
                    }
                    return null;
                }
        );

        byte[] result = AllureAttachmentManager.attachScreenshot("ValidDriverTest", mockDriver);
        Assert.assertNotNull(result);
        Assert.assertEquals(result, expectedScreenshotBytes);
    }
}
