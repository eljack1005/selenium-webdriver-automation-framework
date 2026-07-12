package com.AutomationExercises.validation;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/**
 * Base abstract class for verification helpers.
 * Provides unified formatting for assertion failure messages and a shared logger instance.
 */
public abstract class AbstractVerificationHelper {

    protected static final Logger log = LoggerFactory.getLogger(AbstractVerificationHelper.class);

    /**
     * Formats the verification failure message according to the strict, unified format:
     * [Verification Failed] | Message: {message} | Expected: [{expected}] | Actual: [{actual}]
     *
     * @param message  Descriptive failure message
     * @param expected Expected value
     * @param actual   Actual value
     * @return Formatted error message string
     */
    protected static String formatFailureMessage(String message, Object expected, Object actual) {
        return String.format("[Verification Failed] | Message: %s | Expected: [%s] | Actual: [%s]",
                message, expected, actual);
    }
}
