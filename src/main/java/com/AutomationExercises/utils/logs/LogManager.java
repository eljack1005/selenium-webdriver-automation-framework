package com.AutomationExercises.utils.logs;

import org.apache.logging.log4j.Logger;

/**
 * Custom LogManager that centralizes logging configuration and operations
 * across the test automation framework.
 */
public final class LogManager {

    // Prevent instantiation
    private LogManager() {}

    /**
     * Retrieves the logger instance for the specified class.
     *
     * @param clazz The class for which the logger is requested
     * @return Logger instance from Log4j2
     */
    public static Logger getLogger(Class<?> clazz) {
        return org.apache.logging.log4j.LogManager.getLogger(clazz);
    }

    /**
     * Log informational message.
     *
     * @param clazz The calling class
     * @param message The log message format
     * @param params Arguments referenced by the format specifiers
     */
    public static void info(Class<?> clazz, String message, Object... params) {
        getLogger(clazz).info(message, params);
    }

    /**
     * Log warning message.
     *
     * @param clazz The calling class
     * @param message The log message format
     * @param params Arguments referenced by the format specifiers
     */
    public static void warn(Class<?> clazz, String message, Object... params) {
        getLogger(clazz).warn(message, params);
    }

    /**
     * Log error message.
     *
     * @param clazz The calling class
     * @param message The log message format
     * @param params Arguments referenced by the format specifiers
     */
    public static void error(Class<?> clazz, String message, Object... params) {
        getLogger(clazz).error(message, params);
    }

    /**
     * Log error message with an exception stack trace.
     *
     * @param clazz The calling class
     * @param message The log message
     * @param throwable The exception to log
     */
    public static void error(Class<?> clazz, String message, Throwable throwable) {
        getLogger(clazz).error(message, throwable);
    }

    /**
     * Log debug message.
     *
     * @param clazz The calling class
     * @param message The log message format
     * @param params Arguments referenced by the format specifiers
     */
    public static void debug(Class<?> clazz, String message, Object... params) {
        getLogger(clazz).debug(message, params);
    }

    /**
     * Log trace message.
     *
     * @param clazz The calling class
     * @param message The log message format
     * @param params Arguments referenced by the format specifiers
     */
    public static void trace(Class<?> clazz, String message, Object... params) {
        getLogger(clazz).trace(message, params);
    }
}
