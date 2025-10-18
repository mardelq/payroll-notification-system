package com.payroll.application.component;

import com.opencsv.CSVReader;
import com.opencsv.exceptions.CsvException;
import com.payroll.domain.PayrollRecord;
import com.payroll.infrastructure.exception.CsvValidationException;
import com.payroll.infrastructure.exception.PayrollException;
import jakarta.validation.ConstraintViolation;
import jakarta.validation.Validator;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.io.InputStreamReader;
import java.math.BigDecimal;
import java.util.*;

@Component
public class CsvProcessor {
    
    private static final String[] REQUIRED_HEADERS = {
        "full_name", "email", "position", "health_discount_amount", 
        "social_discount_amount", "taxes_discount_amount", "other_discount_amount",
        "gross_salary", "gross_payment", "net_payment", "period"
    };
    

    private static final String FULL_NAME = "full_name";
    private static final String EMAIL = "email";
    private static final String POSITION = "position";
    private static final String HEALTH_DISCOUNT_AMOUNT = "health_discount_amount";
    private static final String SOCIAL_DISCOUNT_AMOUNT = "social_discount_amount";
    private static final String TAXES_DISCOUNT_AMOUNT = "taxes_discount_amount";
    private static final String OTHER_DISCOUNT_AMOUNT = "other_discount_amount";
    private static final String GROSS_SALARY = "gross_salary";
    private static final String GROSS_PAYMENT = "gross_payment";
    private static final String NET_PAYMENT = "net_payment";
    private static final String PERIOD = "period";
    
    private final Validator validator;
    
    @Autowired
    public CsvProcessor(Validator validator) {
        this.validator = validator;
    }
    
    public List<PayrollRecord> processCsv(MultipartFile csvFile) {
        if (csvFile == null || csvFile.isEmpty()) {
            throw new CsvValidationException("CSV file is required", 
                List.of("CSV file cannot be null or empty"));
        }
        
        try (CSVReader reader = new CSVReader(new InputStreamReader(csvFile.getInputStream()))) {
            List<String[]> allRows = reader.readAll();
            
            if (allRows.isEmpty()) {
                throw new CsvValidationException("CSV file is empty", 
                    List.of("CSV file must contain at least a header row"));
            }
            
            String[] headers = allRows.get(0);
            validateHeaders(headers);
            
            List<PayrollRecord> payrollRecords = new ArrayList<>();
            List<String> validationErrors = new ArrayList<>();
            
            for (int i = 1; i < allRows.size(); i++) {
                String[] row = allRows.get(i);
                int rowNumber = i + 1;
                
                try {
                    PayrollRecord record = parseRow(headers, row, rowNumber);
                    validateRecord(record, rowNumber, validationErrors);
                    payrollRecords.add(record);
                } catch (Exception e) {
                    validationErrors.add("Error parsing row " + rowNumber + ": " + e.getMessage());
                }
            }
            
            if (!validationErrors.isEmpty()) {
                throw new CsvValidationException("CSV validation failed", validationErrors);
            }
            
            return payrollRecords;
            
        } catch (IOException | CsvException e) {
            throw new PayrollException("Failed to read CSV file", e);
        }
    }
    
    private void validateHeaders(String[] headers) {
        List<String> headerList = Arrays.asList(headers);
        List<String> missingHeaders = new ArrayList<>();
        
        for (String requiredHeader : REQUIRED_HEADERS) {
            if (!headerList.contains(requiredHeader)) {
                missingHeaders.add(requiredHeader);
            }
        }
        
        if (!missingHeaders.isEmpty()) {
            throw new CsvValidationException("Missing required CSV headers", 
                List.of("Missing headers: " + String.join(", ", missingHeaders)));
        }
    }
    
    private PayrollRecord parseRow(String[] headers, String[] row, int rowNumber) {
        if (row.length != headers.length) {
            throw new IllegalArgumentException("Row has " + row.length + 
                " columns but expected " + headers.length);
        }
        
        Map<String, String> rowData = new HashMap<>();
        for (int i = 0; i < headers.length; i++) {
            rowData.put(headers[i], row[i] != null ? row[i].trim() : "");
        }
        
        try {
            return new PayrollRecord(
                rowData.get(FULL_NAME),
                rowData.get(EMAIL),
                rowData.get(POSITION),
                parseBigDecimal(rowData.get(HEALTH_DISCOUNT_AMOUNT), HEALTH_DISCOUNT_AMOUNT),
                parseBigDecimal(rowData.get(SOCIAL_DISCOUNT_AMOUNT), SOCIAL_DISCOUNT_AMOUNT),
                parseBigDecimal(rowData.get(TAXES_DISCOUNT_AMOUNT), TAXES_DISCOUNT_AMOUNT),
                parseBigDecimal(rowData.get(OTHER_DISCOUNT_AMOUNT), OTHER_DISCOUNT_AMOUNT),
                parseBigDecimal(rowData.get(GROSS_SALARY), GROSS_SALARY),
                parseBigDecimal(rowData.get(GROSS_PAYMENT), GROSS_PAYMENT),
                parseBigDecimal(rowData.get(NET_PAYMENT), NET_PAYMENT),
                rowData.get(PERIOD)
            );
        } catch (NumberFormatException e) {
            throw new IllegalArgumentException("Invalid number format in row data: " + e.getMessage());
        }
    }
    
    private BigDecimal parseBigDecimal(String value, String fieldName) {
        if (value == null || value.trim().isEmpty()) {
            throw new NumberFormatException("Field '" + fieldName + "' cannot be empty");
        }
        
        try {
            return new BigDecimal(value.trim());
        } catch (NumberFormatException e) {
            throw new NumberFormatException("Field '" + fieldName + "' has invalid number format: " + value);
        }
    }
    
    private void validateRecord(PayrollRecord record, int rowNumber, List<String> validationErrors) {
        Set<ConstraintViolation<PayrollRecord>> constraintViolations = validator.validate(record);
        
        for (ConstraintViolation<PayrollRecord> violation : constraintViolations) {
            validationErrors.add("Row " + rowNumber + ": " + violation.getMessage());
        }
    }
}