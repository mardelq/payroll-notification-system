package com.payroll.dto;


public class ProcessResponse {

    private String processId;
    private String status;
    private String message;


    public ProcessResponse() {
    }


    public ProcessResponse(String processId, String status, String message) {
        this.processId = processId;
        this.status = status;
        this.message = message;
    }


    public static ProcessResponse success(String processId) {
        return new ProcessResponse(processId, "in_progress", "Processing started successfully");
    }

    public static ProcessResponse error(String message) {
        return new ProcessResponse(null, "failed", message);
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

    public String getMessage() {
        return message;
    }

    public void setMessage(String message) {
        this.message = message;
    }

    @Override
    public String toString() {
        return "ProcessResponse{" +
                "processId='" + processId + '\'' +
                ", status='" + status + '\'' +
                ", message='" + message + '\'' +
                '}';
    }
}