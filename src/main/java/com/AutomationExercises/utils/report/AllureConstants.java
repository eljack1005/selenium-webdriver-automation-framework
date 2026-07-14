package com.AutomationExercises.utils.report;

/**
 * Constants used across the Allure reporting layer.
 */
public final class AllureConstants {

    // Prevent instantiation
    private AllureConstants() {}

    public static final String RESULTS_DIRECTORY = "target/allure-results";
    public static final String ENVIRONMENT_PROPERTIES_NAME = "environment.properties";
    
    // Standard MIME types for Allure attachments
    public static final String TEXT_PLAIN = "text/plain";
    public static final String IMAGE_PNG = "image/png";
    public static final String APPLICATION_JSON = "application/json";
    public static final String APPLICATION_XML = "application/xml";
}
