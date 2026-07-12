package com.AutomationExercises.validation;

import io.qameta.allure.Step;
import org.testng.asserts.SoftAssert;

/**
 * SoftVerificationHelper handles soft assertions using TestNG SoftAssert.
 * Employs a thread-safe ThreadLocal container to support parallel test executions.
 * Can be instantiated per test class or used dynamically.
 */
public class SoftVerificationHelper extends AbstractVerificationHelper {

    private static final ThreadLocal<SoftAssert> SOFT_ASSERT = ThreadLocal.withInitial(SoftAssert::new);

    /**
     * Gets the ThreadLocal SoftAssert instance for the current thread.
     *
     * @return current thread's SoftAssert instance
     */
    public static SoftAssert getSoftAssert() {
        return SOFT_ASSERT.get();
    }

    /**
     * Resets the ThreadLocal SoftAssert instance for the current thread.
     */
    public static void clear() {
        SOFT_ASSERT.remove();
    }

    /**
     * Softly verifies that two Strings are equal.
     * Logs pass/fail immediately but does not fail the execution until verifyAll() is invoked.
     *
     * @param actual   The actual String value observed
     * @param expected The expected String value
     * @param message  Descriptive label for this verification step
     */
    @Step("Soft Verify String equality - Actual: [{actual}], Expected: [{expected}] | {message}")
    public void softVerifyEquals(String actual, String expected, String message) {
        log.info("[Soft Verification Attempt] | Message: {} | Expected: [{}] | Actual: [{}]", message, expected, actual);
        if (java.util.Objects.equals(actual, expected)) {
            log.info("✅ PASS (Soft): {} | Expected: [{}], Actual: [{}]", message, expected, actual);
        } else {
            String failMsg = formatFailureMessage(message, expected, actual);
            log.error("❌ FAIL (Soft): {}", failMsg);
            getSoftAssert().fail(failMsg);
        }
    }

    /**
     * Softly verifies that two Integers are equal.
     * Logs pass/fail immediately but does not fail the execution until verifyAll() is invoked.
     *
     * @param actual   The actual Integer value observed
     * @param expected The expected Integer value
     * @param message  Descriptive label for this verification step
     */
    @Step("Soft Verify Integer equality - Actual: [{actual}], Expected: [{expected}] | {message}")
    public void softVerifyEquals(int actual, int expected, String message) {
        log.info("[Soft Verification Attempt] | Message: {} | Expected: [{}] | Actual: [{}]", message, expected, actual);
        if (actual == expected) {
            log.info("✅ PASS (Soft): {} | Expected: [{}], Actual: [{}]", message, expected, actual);
        } else {
            String failMsg = formatFailureMessage(message, expected, actual);
            log.error("❌ FAIL (Soft): {}", failMsg);
            getSoftAssert().fail(failMsg);
        }
    }

    /**
     * Softly verifies that a boolean condition is true.
     *
     * @param condition The condition to verify
     * @param message   Descriptive label for this verification step
     */
    @Step("Soft Verify Condition is True | {message}")
    public void softVerifyTrue(boolean condition, String message) {
        log.info("[Soft Verification Attempt] | Verify True | Message: {}", message);
        if (condition) {
            log.info("✅ PASS (Soft): {}", message);
        } else {
            String failMsg = formatFailureMessage(message, true, false);
            log.error("❌ FAIL (Soft): {}", failMsg);
            getSoftAssert().fail(failMsg);
        }
    }

    /**
     * Triggers the assertAll() validation. Logs validation result and clears the thread local state.
     *
     * @throws AssertionError if any soft verifications failed
     */
    @Step("Assert All Soft Verifications")
    public void verifyAll() {
        log.info("Triggering verifyAll() to assert all accumulated soft verifications...");
        try {
            getSoftAssert().assertAll();
            log.info("✅ PASS: All soft verifications passed successfully.");
        } catch (AssertionError e) {
            log.error("❌ FAIL: Soft verifications failed!\n{}", e.getMessage());
            throw e;
        } finally {
            clear();
        }
    }
}
