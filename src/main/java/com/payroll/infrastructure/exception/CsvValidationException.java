package com.payroll.infrastructure.exception;

import java.util.List;

public class CsvValidationException extends PayrollException {
    
    private final List<String> validationErrors;
    
    public CsvValidationException(String message, List<String> validationErrors) {
        super(message);
        this.validationErrors = validationErrors;
    }
    
    public List<String> getValidationErrors() {
        return validationErrors;
    }
}