package com.AutomationExercises.utils.datareaders;

import com.AutomationExercises.utils.logs.LogManager;
import com.AutomationExercises.utils.exceptions.FrameworkException;
import org.apache.poi.ss.usermodel.*;

import java.io.FileInputStream;
import java.io.FileNotFoundException;
import java.io.IOException;

/**
 * Utility to read MS Excel (.xlsx) spreadsheets using Apache POI.
 * Designed to cleanly extract and convert table data into structures suitable for TestNG DataProviders.
 */
public final class ExcelReader {

    private ExcelReader() {}

    /**
     * Reads an Excel sheet and returns its content as a 2D Object array.
     * Assumes the first row (index 0) contains column headers, so data retrieval starts at row 1.
     *
     * @param filePath  Path to the Excel file
     * @param sheetName Name of the sheet to read
     * @return 2D Object array containing formatted cell string values
     * @throws FrameworkException if file is not found or cannot be read/parsed
     */
    public static Object[][] getSheetData(String filePath, String sheetName) {
        LogManager.info(ExcelReader.class, "Accessing Excel file: {}, sheet: {}", filePath, sheetName);

        try (FileInputStream fis = new FileInputStream(filePath);
             Workbook workbook = WorkbookFactory.create(fis)) {

            Sheet sheet = workbook.getSheet(sheetName);
            if (sheet == null) {
                String errorMsg = "Sheet '" + sheetName + "' not found in Excel file: " + filePath;
                LogManager.error(ExcelReader.class, errorMsg);
                throw new FrameworkException(errorMsg);
            }

            int lastRowNum = sheet.getLastRowNum();
            if (lastRowNum <= 0) {
                LogManager.warn(ExcelReader.class, "Excel sheet '{}' in file '{}' contains no data rows.", sheetName, filePath);
                return new Object[0][0];
            }

            Row headerRow = sheet.getRow(0);
            if (headerRow == null) {
                String errorMsg = "Excel sheet '" + sheetName + "' in file '" + filePath + "' lacks a header row.";
                LogManager.error(ExcelReader.class, errorMsg);
                throw new FrameworkException(errorMsg);
            }

            int colCount = headerRow.getLastCellNum();
            Object[][] data = new Object[lastRowNum][colCount];
            DataFormatter formatter = new DataFormatter();

            for (int i = 1; i <= lastRowNum; i++) {
                Row row = sheet.getRow(i);
                for (int j = 0; j < colCount; j++) {
                    if (row == null) {
                        data[i - 1][j] = "";
                    } else {
                        Cell cell = row.getCell(j);
                        data[i - 1][j] = formatter.formatCellValue(cell);
                    }
                }
            }

            LogManager.info(ExcelReader.class, "Successfully read {} data rows from Excel file: {}, sheet: {}", lastRowNum, filePath, sheetName);
            return data;

        } catch (FileNotFoundException e) {
            String errorMsg = "Excel file not found at path: " + filePath;
            LogManager.error(ExcelReader.class, errorMsg, e);
            throw new FrameworkException(errorMsg, e);
        } catch (IOException e) {
            String errorMsg = "IOException occurred while reading Excel file at path: " + filePath;
            LogManager.error(ExcelReader.class, errorMsg, e);
            throw new FrameworkException(errorMsg, e);
        }
    }
}
