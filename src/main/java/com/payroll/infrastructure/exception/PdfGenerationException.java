package com.payroll.infrastructure.exception;

public class PdfGenerationException extends PayrollException {

    public PdfGenerationException(String message) {
        super(message);
    }

    public PdfGenerationException(String message, Throwable cause) {
        super(message, cause);
    }

    public PdfGenerationException(Throwable cause) {
        super(cause.getMessage(), cause);
    }
}