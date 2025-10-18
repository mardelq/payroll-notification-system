package com.payroll.infrastructure.exception;

public class ProcessNotFoundException extends PayrollException {
    
    public ProcessNotFoundException(String processId) {
        super("Process not found with ID: " + processId);
    }
    
    public ProcessNotFoundException(String message, Throwable cause) {
        super(message, cause);
    }
}