package com.payroll.dto;

import com.payroll.domain.EmailResult;
import com.payroll.domain.ProcessingStatus;

import java.time.LocalDateTime;
import java.util.List;


public class StatusResponse {

    private String processId;
    private String status;
    private int totalRecords;
    private long successfulEmails;
    private long failedEmails;
    private List<EmailResult> emailResults;
    private LocalDateTime createdAt;
    private LocalDateTime completedAt;
    private String errorMessage;


    public StatusResponse() {
    }


    public StatusResponse(ProcessingStatus processingStatus) {
        this.processId = processingStatus.getProcessId();
        this.status = processingStatus.getStatus().name().toLowerCase();
        this.totalRecords = processingStatus.getTotalRecords();
        this.successfulEmails = processingStatus.getSuccessfulEmailsCount();
        this.failedEmails = processingStatus.getFailedEmailsCount();
        this.emailResults = processingStatus.getEmailResults();
        this.createdAt = processingStatus.getCreatedAt();
        this.completedAt = processingStatus.getCompletedAt();
        this.errorMessage = processingStatus.getErrorMessage();
    }


    public static StatusResponse notFound(String processId) {
        StatusResponse response = new StatusResponse();
        response.setProcessId(processId);
        response.setStatus("not_found");
        response.setErrorMessage("Process ID not found");
        return response;
    }


    public String getProcessId() {
        return processId;
    }

    public void setProcessId(String processId) {
        this.processId = processId;
    }

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
    }

    public int getTotalRecords() {
        return totalRecords;
    }

    public void setTotalRecords(int totalRecords) {
        this.totalRecords = totalRecords;
    }

    public long getSuccessfulEmails() {
        return successfulEmails;
    }

    public void setSuccessfulEmails(long successfulEmails) {
        this.successfulEmails = successfulEmails;
    }

    public long getFailedEmails() {
        return failedEmails;
    }

    public void setFailedEmails(long failedEmails) {
        this.failedEmails = failedEmails;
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

    public String getErrorMessage() {
        return errorMessage;
    }

    public void setErrorMessage(String errorMessage) {
        this.errorMessage = errorMessage;
    }

    @Override
    public String toString() {
        return "StatusResponse{" +
                "processId='" + processId + '\'' +
                ", status='" + status + '\'' +
                ", totalRecords=" + totalRecords +
                ", successfulEmails=" + successfulEmails +
                ", failedEmails=" + failedEmails +
                ", emailResults=" + (emailResults != null ? emailResults.size() : 0) + " results" +
                ", createdAt=" + createdAt +
                ", completedAt=" + completedAt +
                ", errorMessage='" + errorMessage + '\'' +
                '}';
    }
}