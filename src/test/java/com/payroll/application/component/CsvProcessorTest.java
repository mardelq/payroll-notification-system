package com.payroll.application.component;

import com.payroll.domain.PayrollRecord;
import com.payroll.infrastructure.exception.CsvValidationException;
import jakarta.validation.Validation;
import jakarta.validation.Validator;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.mock.web.MockMultipartFile;

import java.math.BigDecimal;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class CsvProcessorTest {

    private CsvProcessor csvProcessor;
    private Validator validator;

    @BeforeEach
    void setUp() {
        validator = Validation.buildDefaultValidatorFactory().getValidator();
        csvProcessor = new CsvProcessor(validator);
    }

    @Test
    void processCsv_ValidData_ReturnsPayrollRecords() {
        String csvContent = """
            full_name,email,position,health_discount_amount,social_discount_amount,taxes_discount_amount,other_discount_amount,gross_salary,gross_payment,net_payment,period
            John Doe,john@company.com,Developer,150.00,200.00,300.00,50.00,3000.00,2800.00,2300.00,2024-01-15
            Jane Smith,jane@company.com,Manager,200.00,250.00,400.00,75.00,4000.00,3700.00,3000.00,2024-01-15
            """;
        
        MockMultipartFile csvFile = new MockMultipartFile(
            "file", "payroll.csv", "text/csv", csvContent.getBytes()
        );

        List<PayrollRecord> records = csvProcessor.processCsv(csvFile);

        assertEquals(2, records.size());
        
        PayrollRecord firstRecord = records.get(0);
        assertEquals("John Doe", firstRecord.getFullName());
        assertEquals("john@company.com", firstRecord.getEmail());
        assertEquals("Developer", firstRecord.getPosition());
        assertEquals(new BigDecimal("150.00"), firstRecord.getHealthDiscountAmount());
        assertEquals(new BigDecimal("2300.00"), firstRecord.getNetPayment());
        assertEquals("2024-01-15", firstRecord.getPeriod());
    }

    @Test
    void processCsv_EmptyFile_ThrowsException() {
        MockMultipartFile emptyFile = new MockMultipartFile(
            "file", "empty.csv", "text/csv", new byte[0]
        );

        CsvValidationException exception = assertThrows(
            CsvValidationException.class, 
            () -> csvProcessor.processCsv(emptyFile)
        );
        
        assertFalse(exception.getValidationErrors().isEmpty());
        assertTrue(exception.getValidationErrors().stream()
            .anyMatch(error -> error.contains("CSV file cannot be null or empty") || 
                              error.contains("CSV file must contain at least a header row")));
    }

    @Test
    void processCsv_MissingHeaders_ThrowsException() {
        String csvContent = "name,email\nJohn,john@test.com";
        MockMultipartFile csvFile = new MockMultipartFile(
            "file", "invalid.csv", "text/csv", csvContent.getBytes()
        );

        CsvValidationException exception = assertThrows(
            CsvValidationException.class, 
            () -> csvProcessor.processCsv(csvFile)
        );
        
        assertFalse(exception.getValidationErrors().isEmpty());
        assertTrue(exception.getValidationErrors().get(0).contains("Missing headers"));
    }

    @Test
    void processCsv_InvalidEmailFormat_ThrowsException() {
        String csvContent = """
            full_name,email,position,health_discount_amount,social_discount_amount,taxes_discount_amount,other_discount_amount,gross_salary,gross_payment,net_payment,period
            John Doe,invalid-email,Developer,150.00,200.00,300.00,50.00,3000.00,2800.00,2300.00,2024-01-15
            """;
        
        MockMultipartFile csvFile = new MockMultipartFile(
            "file", "invalid.csv", "text/csv", csvContent.getBytes()
        );

        CsvValidationException exception = assertThrows(
            CsvValidationException.class, 
            () -> csvProcessor.processCsv(csvFile)
        );
        
        assertTrue(exception.getValidationErrors().stream()
            .anyMatch(error -> error.contains("Email must be valid")));
    }

    @Test
    void processCsv_InvalidNumberFormat_ThrowsException() {
        String csvContent = """
            full_name,email,position,health_discount_amount,social_discount_amount,taxes_discount_amount,other_discount_amount,gross_salary,gross_payment,net_payment,period
            John Doe,john@company.com,Developer,invalid,200.00,300.00,50.00,3000.00,2800.00,2300.00,2024-01-15
            """;
        
        MockMultipartFile csvFile = new MockMultipartFile(
            "file", "invalid.csv", "text/csv", csvContent.getBytes()
        );

        CsvValidationException exception = assertThrows(
            CsvValidationException.class, 
            () -> csvProcessor.processCsv(csvFile)
        );
        
        assertTrue(exception.getValidationErrors().stream()
            .anyMatch(error -> error.contains("Error parsing row")));
    }
}