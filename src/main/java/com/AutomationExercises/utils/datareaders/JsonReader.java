package com.AutomationExercises.utils.datareaders;

import com.AutomationExercises.utils.logs.LogManager;
import com.AutomationExercises.utils.exceptions.FrameworkException;
import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;

import java.io.File;
import java.io.IOException;
import java.util.List;
import java.util.Map;

/**
 * Utility to read and parse JSON files using the Jackson library.
 * Supports converting JSON content directly into a Java POJO or a List of Maps.
 */
public final class JsonReader {

    private static final ObjectMapper OBJECT_MAPPER = new ObjectMapper();

    private JsonReader() {}

    /**
     * Parses a JSON file into a specific Java class/POJO.
     *
     * @param filePath Path to the JSON file
     * @param clazz The target Java class
     * @param <T> The class type
     * @return An instance of type T populated with JSON data
     * @throws FrameworkException if file is not found or cannot be read/parsed
     */
    public static <T> T readPojo(String filePath, Class<T> clazz) {
        LogManager.info(JsonReader.class, "Accessing JSON file for POJO conversion: {}", filePath);
        File file = new File(filePath);
        if (!file.exists()) {
            String errorMsg = "JSON file not found at path: " + filePath;
            LogManager.error(JsonReader.class, errorMsg);
            throw new FrameworkException(errorMsg);
        }
        
        try {
            T data = OBJECT_MAPPER.readValue(file, clazz);
            LogManager.info(JsonReader.class, "Successfully read and parsed JSON file to POJO: {}", filePath);
            return data;
        } catch (IOException e) {
            String errorMsg = "IOException occurred while reading/parsing JSON file at path: " + filePath;
            LogManager.error(JsonReader.class, errorMsg, e);
            throw new FrameworkException(errorMsg, e);
        }
    }

    /**
     * Parses a JSON array from a file into a List of Maps (key-value pairs).
     *
     * @param filePath Path to the JSON file
     * @return List of Maps representing JSON objects inside an array
     * @throws FrameworkException if file is not found or cannot be read/parsed
     */
    public static List<Map<String, String>> readList(String filePath) {
        LogManager.info(JsonReader.class, "Accessing JSON file for List<Map> conversion: {}", filePath);
        File file = new File(filePath);
        if (!file.exists()) {
            String errorMsg = "JSON file not found at path: " + filePath;
            LogManager.error(JsonReader.class, errorMsg);
            throw new FrameworkException(errorMsg);
        }

        try {
            List<Map<String, String>> data = OBJECT_MAPPER.readValue(file, new TypeReference<List<Map<String, String>>>() {});
            LogManager.info(JsonReader.class, "Successfully read and parsed JSON file to List<Map>: {}", filePath);
            return data;
        } catch (IOException e) {
            String errorMsg = "IOException occurred while reading/parsing JSON file at path: " + filePath;
            LogManager.error(JsonReader.class, errorMsg, e);
            throw new FrameworkException(errorMsg, e);
        }
    }
}
