package utilities;

import org.apache.poi.ss.usermodel.*;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.IOException;
import java.util.ArrayList;
import java.util.List;

public class ExcelReader {
    private static final Logger logger = LoggerFactory.getLogger(ExcelReader.class);

    /**
     * Reads data from Excel and returns it as a 2D Object array for TestNG DataProvider.
     */
    public static Object[][] getTestData(String filePath, String sheetName) {
        // Auto-create sample input file if it does not exist
        createSampleInputIfNeeded(filePath);

        List<Object[]> dataList = new ArrayList<>();
        try (FileInputStream fis = new FileInputStream(new File(filePath));
             Workbook workbook = WorkbookFactory.create(fis)) {

            Sheet sheet = workbook.getSheet(sheetName);
            if (sheet == null) {
                sheet = workbook.getSheetAt(0);
            }

            int rowCount = sheet.getLastRowNum();
            logger.info("Reading test data from Excel: {}. Total rows (excluding header): {}", filePath, rowCount);

            // Iterate rows, skip header (row 0)
            for (int i = 1; i <= rowCount; i++) {
                Row row = sheet.getRow(i);
                if (row == null) continue;

                // We expect 2 columns: TestID and SearchKeyword
                Cell cellId = row.getCell(0);
                Cell cellKeyword = row.getCell(1);

                String testId = getCellValueAsString(cellId);
                String keyword = getCellValueAsString(cellKeyword);

                if (keyword != null && !keyword.trim().isEmpty()) {
                    dataList.add(new Object[]{testId, keyword.trim()});
                }
            }
        } catch (IOException e) {
            logger.error("Error reading Excel file: {}", filePath, e);
            throw new RuntimeException("Could not read test data from excel: " + filePath, e);
        }

        // Convert List to 2D Array
        Object[][] data = new Object[dataList.size()][2];
        for (int i = 0; i < dataList.size(); i++) {
            data[i] = dataList.get(i);
        }
        return data;
    }

    private static String getCellValueAsString(Cell cell) {
        if (cell == null) {
            return "";
        }
        switch (cell.getCellType()) {
            case STRING:
                return cell.getStringCellValue();
            case NUMERIC:
                if (DateUtil.isCellDateFormatted(cell)) {
                    return cell.getDateCellValue().toString();
                }
                // Convert double to integer string if it has no decimal part
                double num = cell.getNumericCellValue();
                if (num == (long) num) {
                    return String.valueOf((long) num);
                }
                return String.valueOf(num);
            case BOOLEAN:
                return String.valueOf(cell.getBooleanCellValue());
            case FORMULA:
                return cell.getCellFormula();
            case BLANK:
                return "";
            default:
                return "";
        }
    }

    /**
     * Generates a sample Input.xlsx if the file is missing from the directory.
     */
    public static void createSampleInputIfNeeded(String filePath) {
        File file = new File(filePath);
        if (file.exists()) {
            logger.info("Input Excel file already exists at: {}", file.getAbsolutePath());
            return;
        }

        logger.info("Input Excel file not found. Creating a sample Input.xlsx at: {}", file.getAbsolutePath());
        try (Workbook workbook = new XSSFWorkbook();
             FileOutputStream fos = new FileOutputStream(file)) {

            Sheet sheet = workbook.createSheet("Keywords");

            // Create header row
            Row headerRow = sheet.createRow(0);
            Cell headerCell0 = headerRow.createCell(0);
            headerCell0.setCellValue("TestID");
            Cell headerCell1 = headerRow.createCell(1);
            headerCell1.setCellValue("SearchKeyword");

            // Styling header
            CellStyle headerStyle = workbook.createCellStyle();
            Font font = workbook.createFont();
            font.setBold(true);
            headerStyle.setFont(font);
            headerCell0.setCellStyle(headerStyle);
            headerCell1.setCellStyle(headerStyle);

            // Sample keywords
            String[][] samples = {
                    {"1", "Smart Watch"},
                    {"2", "Smart Watch for Men"},
                    {"3", "Smart Watch under 5000"},
                    {"4", "Bluetooth Smart Watch"},
                    {"5", "AMOLED Smart Watch"},
                    {"6", "Fitness Smart Watch"},
                    {"7", "Smart Watch with Calling"},
                    {"8", "Waterproof Smart Watch"}
            };

            for (int i = 0; i < samples.length; i++) {
                Row row = sheet.createRow(i + 1);
                row.createCell(0).setCellValue(samples[i][0]);
                row.createCell(1).setCellValue(samples[i][1]);
            }

            sheet.autoSizeColumn(0);
            sheet.autoSizeColumn(1);

            workbook.write(fos);
            logger.info("Successfully created sample Input.xlsx at: {}", file.getAbsolutePath());
        } catch (IOException e) {
            logger.error("Failed to create sample Input.xlsx file", e);
        }
    }
}
