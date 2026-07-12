package com.AutomationExercises.utils.datareaders;

import com.AutomationExercises.utils.logs.LogManager;
import com.AutomationExercises.utils.exceptions.FrameworkException;

import java.io.FileInputStream;
import java.io.FileNotFoundException;
import java.io.IOException;
import java.util.Map;
import java.util.Properties;
import java.util.concurrent.ConcurrentHashMap;

/**
 * Utility to read and cache configuration properties files.
 * Access to files is cached in memory to optimize reading operations.
 */
public final class PropertiesReader {

    private static final Map<String, Properties> CACHE = new ConcurrentHashMap<>();

    private PropertiesReader() {}

    /**
     * Reads a .properties file and returns its Properties object.
     * Caches loaded properties to prevent duplicate disk reads.
     *
     * @param filePath Path to the properties file
     * @return Loaded Properties instance
     * @throws FrameworkException if file is not found or cannot be read
     */
    public static Properties getProperties(String filePath) {
        LogManager.info(PropertiesReader.class, "Accessing properties file at: {}", filePath);
        
        return CACHE.computeIfAbsent(filePath, path -> {
            Properties properties = new Properties();
            try (FileInputStream fis = new FileInputStream(path)) {
                properties.load(fis);
                LogManager.info(PropertiesReader.class, "Successfully read and cached properties file: {}", path);
                return properties;
            } catch (FileNotFoundException e) {
                String errorMsg = "Properties file not found at path: " + path;
                LogManager.error(PropertiesReader.class, errorMsg, e);
                throw new FrameworkException(errorMsg, e);
            } catch (IOException e) {
                String errorMsg = "IOException occurred while reading properties file at path: " + path;
                LogManager.error(PropertiesReader.class, errorMsg, e);
                throw new FrameworkException(errorMsg, e);
            }
        });
    }

    /**
     * Reads a specific property key from the given properties file.
     *
     * @param filePath Path to the properties file
     * @param key The property key to look up
     * @return The property value, or null if the key is not found
     */
    public static String getProperty(String filePath, String key) {
        Properties properties = getProperties(filePath);
        return properties.getProperty(key);
    }
}
