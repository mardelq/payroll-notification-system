package com.payroll.domain;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;


public class ProcessingStatus {
    
    private String processId;
    private StatusType status;
    private List<EmailResult> emailResults;
    private LocalDateTime createdAt;
    private LocalDateTime completedAt;
    private int totalRecords;
    private String errorMessage;


    public ProcessingStatus() {
        this.emailResults = new ArrayList<>();
        this.createdAt = LocalDateTime.now();
        this.status = StatusType.IN_PROGRESS;
    }

    public ProcessingStatus(String processId) {
        this();
        this.processId = processId;
    }


    public ProcessingStatus(String processId, int totalRecords) {
        this(processId);
        this.totalRecords = totalRecords;
    }


    public void addEmailResult(EmailResult emailResult) {
        this.emailResults.add(emailResult);
    }

    public void markCompleted() {
        this.status = StatusType.COMPLETED;
        this.completedAt = LocalDateTime.now();
    }

    public void markFailed(String errorMessage) {
        this.status = StatusType.FAILED;
        this.completedAt = LocalDateTime.now();
        this.errorMessage = errorMessage;
    }

    public long getSuccessfulEmailsCount() {
        return emailResults.stream()
                .filter(result -> "sent".equals(result.getStatus()))
                .count();
    }

    public long getFailedEmailsCount() {
        return emailResults.stream()
                .filter(result -> "failed".equals(result.getStatus()))
                .count();
    }


    public String getProcessId() {
        return processId;
    }

    public void setProcessId(String processId) {
        this.processId = processId;
    }

    public StatusType getStatus() {
        return status;
    }

    public void setStatus(StatusType status) {
        this.status = status;
    }

    public List<EmailResult> getEmailResults() {
        return emailResults;
    }

    public void setEmailResults(List<EmailResult> emailResults) {
        this.emailResults = emailResults;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(LocalDateTime createdAt) {
        this.createdAt = createdAt;
    }

    public LocalDateTime getCompletedAt() {
        return completedAt;
    }

    public void setCompletedAt(LocalDateTime completedAt) {
        this.completedAt = completedAt;
    }

    public int getTotalRecords() {
        return totalRecords;
    }

    public void setTotalRecords(int totalRecords) {
        this.totalRecords = totalRecords;
    }

    public String getErrorMessage() {
        return errorMessage;
    }

    public void setErrorMessage(String errorMessage) {
        this.errorMessage = errorMessage;
    }

    @Override
    public String toString() {
        return "ProcessingStatus{" +
                "processId='" + processId + '\'' +
                ", status=" + status +
                ", emailResults=" + emailResults.size() + " results" +
                ", createdAt=" + createdAt +
                ", completedAt=" + completedAt +
                ", totalRecords=" + totalRecords +
                ", errorMessage='" + errorMessage + '\'' +
                '}';
    }
}