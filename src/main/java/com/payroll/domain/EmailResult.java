package com.payroll.domain;

import java.time.LocalDateTime;


public class EmailResult {
    
    private String email;
    private String status;
    private LocalDateTime timestamp;
    private String errorMessage;


    public EmailResult() {
    }


    public EmailResult(String email, String status, LocalDateTime timestamp) {
        this.email = email;
        this.status = status;
        this.timestamp = timestamp;
    }


    public EmailResult(String email, String status, LocalDateTime timestamp, String errorMessage) {
        this.email = email;
        this.status = status;
        this.timestamp = timestamp;
        this.errorMessage = errorMessage;
    }


    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = email;
    }

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
    }

    public LocalDateTime getTimestamp() {
        return timestamp;
    }

    public void setTimestamp(LocalDateTime timestamp) {
        this.timestamp = timestamp;
    }

    public String getErrorMessage() {
        return errorMessage;
    }

    public void setErrorMessage(String errorMessage) {
        this.errorMessage = errorMessage;
    }

    @Override
    public String toString() {
        return "EmailResult{" +
                "email='" + email + '\'' +
                ", status='" + status + '\'' +
                ", timestamp=" + timestamp +
                ", errorMessage='" + errorMessage + '\'' +
                '}';
    }
}