package com.AutomationExercises.tests;

import com.AutomationExercises.validation.VerificationHelper;
import com.AutomationExercises.validation.SoftVerificationHelper;
import org.testng.Assert;
import org.testng.annotations.Test;

public class ValidationTest {

    @Test
    public void testHardAssertionPass() {
        VerificationHelper.verifyEquals("hello", "hello", "Compare matching strings");
        VerificationHelper.verifyEquals(42, 42, "Compare matching integers");
        VerificationHelper.verifyTrue(true, "Condition is true");
        VerificationHelper.verifyFalse(false, "Condition is false");
    }

    @Test
    public void testHardAssertionFail() {
        boolean gotError = false;
        try {
            VerificationHelper.verifyEquals("actualVal", "expectedVal", "Compare non-matching strings");
        } catch (AssertionError e) {
            gotError = true;
            String expectedMessage = "[Verification Failed] | Message: Compare non-matching strings | Expected: [expectedVal] | Actual: [actualVal]";
            Assert.assertEquals(e.getMessage(), expectedMessage);
        }
        Assert.assertTrue(gotError, "Should have thrown AssertionError for mismatching strings");
    }

    @Test
    public void testSoftAssertionPass() {
        SoftVerificationHelper soft = new SoftVerificationHelper();
        soft.softVerifyEquals("softText", "softText", "Compare matching strings");
        soft.softVerifyEquals(100, 100, "Compare matching integers");
        soft.softVerifyTrue(true, "Condition is true");
        soft.verifyAll();
    }

    @Test
    public void testSoftAssertionFail() {
        SoftVerificationHelper soft = new SoftVerificationHelper();
        soft.softVerifyEquals("foo", "bar", "Compare non-matching strings");
        soft.softVerifyEquals(10, 20, "Compare non-matching integers");
        soft.softVerifyTrue(false, "Condition is false");

        boolean gotError = false;
        try {
            soft.verifyAll();
        } catch (AssertionError e) {
            gotError = true;
            String exceptionMsg = e.getMessage();
            Assert.assertTrue(exceptionMsg.contains("[Verification Failed] | Message: Compare non-matching strings | Expected: [bar] | Actual: [foo]"), "Missing string failure formatting");
            Assert.assertTrue(exceptionMsg.contains("[Verification Failed] | Message: Compare non-matching integers | Expected: [20] | Actual: [10]"), "Missing integer failure formatting");
            Assert.assertTrue(exceptionMsg.contains("[Verification Failed] | Message: Condition is false | Expected: [true] | Actual: [false]"), "Missing boolean failure formatting");
        }
        Assert.assertTrue(gotError, "Should have thrown AssertionError upon verifyAll() call");
    }
}
