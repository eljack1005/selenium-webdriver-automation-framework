package com.AutomationExercises.utils.exceptions;

/**
 * Custom unchecked exception class to represent framework-specific execution errors.
 * Provides clear context and descriptive details for test reports.
 */
public class FrameworkException extends RuntimeException {
    
    public FrameworkException(String message) {
        super(message);
    }

    public FrameworkException(String message, Throwable cause) {
        super(message, cause);
    }
}
