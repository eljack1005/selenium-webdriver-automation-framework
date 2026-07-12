package com.AutomationExercises.tests;

import com.AutomationExercises.utils.datareaders.ExcelReader;
import com.AutomationExercises.utils.datareaders.JsonReader;
import com.AutomationExercises.utils.datareaders.PropertiesReader;
import org.apache.poi.ss.usermodel.Row;
import org.apache.poi.ss.usermodel.Sheet;
import org.apache.poi.ss.usermodel.Workbook;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;
import org.testng.Assert;
import org.testng.annotations.BeforeClass;
import org.testng.annotations.Test;

import java.io.FileOutputStream;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Paths;
import java.util.List;
import java.util.Map;

public class DataReaderTest {

    private static final String PROPERTIES_PATH = "src/test/resources/testdata/config.properties";
    private static final String JSON_SINGLE_PATH = "src/test/resources/testdata/user.json";
    private static final String JSON_ARRAY_PATH = "src/test/resources/testdata/users.json";
    private static final String EXCEL_PATH = "src/test/resources/testdata/test_data.xlsx";

    public static class UserPojo {
        private String username;
        private String role;

        public String getUsername() {
            return username;
        }

        public void setUsername(String username) {
            this.username = username;
        }

        public String getRole() {
            return role;
        }

        public void setRole(String role) {
            this.role = role;
        }
    }

    @BeforeClass
    public void setupExcelData() throws IOException {
        Files.createDirectories(Paths.get("src/test/resources/testdata"));
        
        try (Workbook workbook = new XSSFWorkbook();
             FileOutputStream fos = new FileOutputStream(EXCEL_PATH)) {
            Sheet sheet = workbook.createSheet("UserData");
            
            Row header = sheet.createRow(0);
            header.createCell(0).setCellValue("Username");
            header.createCell(1).setCellValue("Role");

            Row row1 = sheet.createRow(1);
            row1.createCell(0).setCellValue("john_doe");
            row1.createCell(1).setCellValue("admin");

            Row row2 = sheet.createRow(2);
            row2.createCell(0).setCellValue("jane_doe");
            row2.createCell(1).setCellValue("user");

            workbook.write(fos);
        }
    }

    @Test
    public void testPropertiesReader() {
        String url = PropertiesReader.getProperty(PROPERTIES_PATH, "url");
        String browser = PropertiesReader.getProperty(PROPERTIES_PATH, "browser");
        String timeout = PropertiesReader.getProperty(PROPERTIES_PATH, "timeout");

        Assert.assertEquals(url, "https://blazedemo.com");
        Assert.assertEquals(browser, "chrome");
        Assert.assertEquals(timeout, "30");

        // Verify cache read
        long start = System.nanoTime();
        PropertiesReader.getProperty(PROPERTIES_PATH, "url");
        long duration = System.nanoTime() - start;
        
        Assert.assertTrue(duration < 2_000_000, "Cached read took too long: " + duration + " ns");
    }

    @Test
    public void testJsonReaderPojo() {
        UserPojo user = JsonReader.readPojo(JSON_SINGLE_PATH, UserPojo.class);
        Assert.assertNotNull(user);
        Assert.assertEquals(user.getUsername(), "john_doe");
        Assert.assertEquals(user.getRole(), "admin");
    }

    @Test
    public void testJsonReaderList() {
        List<Map<String, String>> users = JsonReader.readList(JSON_ARRAY_PATH);
        Assert.assertNotNull(users);
        Assert.assertEquals(users.size(), 2);
        
        Assert.assertEquals(users.get(0).get("username"), "john_doe");
        Assert.assertEquals(users.get(0).get("role"), "admin");
        
        Assert.assertEquals(users.get(1).get("username"), "jane_doe");
        Assert.assertEquals(users.get(1).get("role"), "user");
    }

    @Test
    public void testExcelReader() {
        Object[][] data = ExcelReader.getSheetData(EXCEL_PATH, "UserData");
        Assert.assertNotNull(data);
        Assert.assertEquals(data.length, 2);
        Assert.assertEquals(data[0].length, 2);

        Assert.assertEquals(data[0][0], "john_doe");
        Assert.assertEquals(data[0][1], "admin");
        Assert.assertEquals(data[1][0], "jane_doe");
        Assert.assertEquals(data[1][1], "user");
    }
}
