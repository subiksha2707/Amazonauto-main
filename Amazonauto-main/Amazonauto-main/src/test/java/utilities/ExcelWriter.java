package utilities;

import org.apache.poi.ss.usermodel.*;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.IOException;

public class ExcelWriter {
    private static final Logger logger = LoggerFactory.getLogger(ExcelWriter.class);
    private static final String[] HEADERS = {
            "Search Keyword", "Product Name", "Price", "Rating", "Reviews", "Availability", "Product URL"
    };

    /**
     * Initializes a clean Output Excel file with headers. Deletes the old one if it exists.
     */
    public static void initializeOutputFile(String filePath) {
        File file = new File(filePath);
        if (file.exists()) {
            boolean deleted = file.delete();
            if (deleted) {
                logger.info("Deleted existing output file at: {}", file.getAbsolutePath());
            } else {
                logger.warn("Could not delete existing output file. It might be locked by another process.");
            }
        }

        try (Workbook workbook = new XSSFWorkbook();
             FileOutputStream fos = new FileOutputStream(file)) {
            Sheet sheet = workbook.createSheet("Extracted Data");
            Row headerRow = sheet.createRow(0);

            // Style headers
            CellStyle headerStyle = workbook.createCellStyle();
            Font font = workbook.createFont();
            font.setBold(true);
            headerStyle.setFont(font);

            for (int i = 0; i < HEADERS.length; i++) {
                Cell cell = headerRow.createCell(i);
                cell.setCellValue(HEADERS[i]);
                cell.setCellStyle(headerStyle);
            }

            workbook.write(fos);
            logger.info("Initialized fresh Output Excel file with headers at: {}", file.getAbsolutePath());
        } catch (IOException e) {
            logger.error("Failed to initialize Output Excel file: {}", filePath, e);
        }
    }

    /**
     * Appends a new data row to the Output Excel file.
     */
    public static synchronized void writeRow(String filePath, String keyword, String productName,
                                             String price, String rating, String reviews,
                                             String availability, String productUrl) {
        File file = new File(filePath);
        if (!file.exists()) {
            logger.info("Output file does not exist. Initializing first...");
            initializeOutputFile(filePath);
        }

        int maxRetries = 5;
        int delayMs = 1000;
        boolean success = false;

        for (int attempt = 1; attempt <= maxRetries; attempt++) {
            try (FileInputStream fis = new FileInputStream(file);
                 Workbook workbook = WorkbookFactory.create(fis)) {

                Sheet sheet = workbook.getSheetAt(0);
                int lastRow = sheet.getLastRowNum();
                Row newRow = sheet.createRow(lastRow + 1);

                newRow.createCell(0).setCellValue(keyword);
                newRow.createCell(1).setCellValue(productName);
                newRow.createCell(2).setCellValue(price);
                newRow.createCell(3).setCellValue(rating);
                newRow.createCell(4).setCellValue(reviews);
                newRow.createCell(5).setCellValue(availability);
                newRow.createCell(6).setCellValue(productUrl);

                // Auto-size columns
                for (int i = 0; i < HEADERS.length; i++) {
                    sheet.autoSizeColumn(i);
                }

                try (FileOutputStream fos = new FileOutputStream(file)) {
                    workbook.write(fos);
                    logger.info("Successfully appended data row for keyword '{}' to Output Excel on attempt {}", keyword, attempt);
                    success = true;
                    break;
                }
            } catch (IOException e) {
                logger.warn("Attempt {} of {} failed to write to Output Excel. File may be locked. Retrying in {}ms... Error: {}",
                        attempt, maxRetries, delayMs, e.getMessage());
                try {
                    Thread.sleep(delayMs);
                } catch (InterruptedException ie) {
                    Thread.currentThread().interrupt();
                }
            }
        }

        if (!success) {
            logger.error("Failed to write data row to Output Excel file after {} attempts: {}", maxRetries, filePath);
        }
    }
}
