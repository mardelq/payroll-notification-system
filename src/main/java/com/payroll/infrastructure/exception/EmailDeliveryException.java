package com.payroll.infrastructure.exception;

public class EmailDeliveryException extends PayrollException {
    
    public EmailDeliveryException(String message) {
        super(message);
    }
    
    public EmailDeliveryException(String message, Throwable cause) {
        super(message, cause);
    }
}