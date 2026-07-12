package com.AutomationExercises.validation;

import io.qameta.allure.Step;
import org.testng.Assert;

/**
 * VerificationHelper provides custom static wrappers around TestNG Hard Assertions.
 * Features automatic SLF4J/Log4j2 logging (marking ✅ PASS / ❌ FAIL) and Allure step integration.
 */
public final class VerificationHelper extends AbstractVerificationHelper {

    private VerificationHelper() {}

    /**
     * Verifies that two Strings are equal.
     *
     * @param actual   The actual String value observed
     * @param expected The expected String value
     * @param message  Descriptive label for this verification step
     * @throws AssertionError if verifications are not equal
     */
    @Step("Verify String equality - Actual: [{actual}], Expected: [{expected}] | {message}")
    public static void verifyEquals(String actual, String expected, String message) {
        log.info("[Verification Attempt] | Message: {} | Expected: [{}] | Actual: [{}]", message, expected, actual);
        try {
            Assert.assertEquals(actual, expected, message);
            log.info("✅ PASS: {} | Expected: [{}], Actual: [{}]", message, expected, actual);
        } catch (AssertionError e) {
            String failMsg = formatFailureMessage(message, expected, actual);
            log.error("❌ FAIL: {}", failMsg);
            throw new AssertionError(failMsg, e);
        }
    }

    /**
     * Verifies that two Integers are equal.
     *
     * @param actual   The actual Integer value observed
     * @param expected The expected Integer value
     * @param message  Descriptive label for this verification step
     * @throws AssertionError if verifications are not equal
     */
    @Step("Verify Integer equality - Actual: [{actual}], Expected: [{expected}] | {message}")
    public static void verifyEquals(int actual, int expected, String message) {
        log.info("[Verification Attempt] | Message: {} | Expected: [{}] | Actual: [{}]", message, expected, actual);
        try {
            Assert.assertEquals(actual, expected, message);
            log.info("✅ PASS: {} | Expected: [{}], Actual: [{}]", message, expected, actual);
        } catch (AssertionError e) {
            String failMsg = formatFailureMessage(message, expected, actual);
            log.error("❌ FAIL: {}", failMsg);
            throw new AssertionError(failMsg, e);
        }
    }

    /**
     * Verifies that a boolean condition is true.
     *
     * @param condition The condition to verify
     * @param message   Descriptive label for this verification step
     * @throws AssertionError if condition is false
     */
    @Step("Verify Condition is True | {message}")
    public static void verifyTrue(boolean condition, String message) {
        log.info("[Verification Attempt] | Verify True | Message: {}", message);
        try {
            Assert.assertTrue(condition, message);
            log.info("✅ PASS: {}", message);
        } catch (AssertionError e) {
            String failMsg = formatFailureMessage(message, true, condition);
            log.error("❌ FAIL: {}", failMsg);
            throw new AssertionError(failMsg, e);
        }
    }

    /**
     * Verifies that a boolean condition is false.
     *
     * @param condition The condition to verify
     * @param message   Descriptive label for this verification step
     * @throws AssertionError if condition is true
     */
    @Step("Verify Condition is False | {message}")
    public static void verifyFalse(boolean condition, String message) {
        log.info("[Verification Attempt] | Verify False | Message: {}", message);
        try {
            Assert.assertFalse(condition, message);
            log.info("✅ PASS: {}", message);
        } catch (AssertionError e) {
            String failMsg = formatFailureMessage(message, false, condition);
            log.error("❌ FAIL: {}", failMsg);
            throw new AssertionError(failMsg, e);
        }
    }
}
