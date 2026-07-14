package com.AutomationExercises.utils;

import com.AutomationExercises.utils.exceptions.FrameworkException;
import com.AutomationExercises.utils.logs.LogManager;

import java.io.IOException;
import java.io.InputStream;
import java.util.Properties;

/**
 * Thread-safe Singleton utility class to load and manage configuration properties.
 * It caches properties in memory at runtime and provides strictly-typed getters.
 */
public final class ConfigManager {

    private static final Properties PROPERTIES = new Properties();

    static {
        loadAllProperties();
    }

    private ConfigManager() {}

    private static void loadAllProperties() {
        String[] files = {
            "config.properties",
            "grid.properties",
            "waits.properties",
            "db.properties"
        };

        for (String file : files) {
            LogManager.info(ConfigManager.class, "Attempting to load configuration file: {}", file);
            try (InputStream is = ConfigManager.class.getClassLoader().getResourceAsStream(file)) {
                if (is == null) {
                    String errorMsg = "Configuration file not found in resources: " + file;
                    LogManager.error(ConfigManager.class, errorMsg);
                    throw new FrameworkException(errorMsg);
                }
                PROPERTIES.load(is);
                LogManager.info(ConfigManager.class, "Successfully loaded configuration file into memory: {}", file);
            } catch (IOException e) {
                String errorMsg = "IOException occurred while loading configuration file: " + file;
                LogManager.error(ConfigManager.class, errorMsg, e);
                throw new FrameworkException(errorMsg, e);
            }
        }
    }

    /**
     * Retrieves the String value for the specified property key.
     * Throws FrameworkException if the key is missing.
     *
     * @param key The property key
     * @return The property value
     */
    public static String getProperty(String key) {
        String value = PROPERTIES.getProperty(key);
        if (value == null) {
            String errorMsg = "Missing required configuration key: " + key;
            LogManager.error(ConfigManager.class, errorMsg);
            throw new FrameworkException(errorMsg);
        }
        return value.trim();
    }

    /**
     * Retrieves the Integer value for the specified property key.
     *
     * @param key The property key
     * @return The integer value of the property
     */
    public static int getIntProperty(String key) {
        String value = getProperty(key);
        try {
            return Integer.parseInt(value);
        } catch (NumberFormatException e) {
            String errorMsg = String.format("Failed to parse key [%s] value [%s] as an Integer", key, value);
            LogManager.error(ConfigManager.class, errorMsg, e);
            throw new FrameworkException(errorMsg, e);
        }
    }

    /**
     * Retrieves the Boolean value for the specified property key.
     * Supports values like "true", "yes", "on", or "1" as true, and is case-insensitive.
     *
     * @param key The property key
     * @return The boolean value of the property
     */
    public static boolean getBooleanProperty(String key) {
        String value = getProperty(key).toLowerCase();
        return "true".equals(value) || "yes".equals(value) || "on".equals(value) || "1".equals(value);
    }
}
