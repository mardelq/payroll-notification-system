package com.payroll.application.component;

import com.payroll.domain.EmailResult;
import com.payroll.domain.ProcessingStatus;
import com.payroll.domain.StatusType;
import org.springframework.stereotype.Component;

import java.time.LocalDateTime;
import java.util.Optional;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.Executors;
import java.util.concurrent.ScheduledExecutorService;
import java.util.concurrent.TimeUnit;

@Component
public class StatusTracker {

    private final ConcurrentHashMap<String, ProcessingStatus> statusMap;
    private final ScheduledExecutorService cleanupExecutor;
    
    private static final long CLEANUP_THRESHOLD_HOURS = 24;
    private static final long CLEANUP_INTERVAL_HOURS = 6;

    public StatusTracker() {
        this.statusMap = new ConcurrentHashMap<>();
        this.cleanupExecutor = Executors.newSingleThreadScheduledExecutor(r -> {
            Thread t = new Thread(r, "StatusTracker-Cleanup");
            t.setDaemon(true);
            return t;
        });
        
        this.cleanupExecutor.scheduleAtFixedRate(
            this::cleanupOldRecords,
            CLEANUP_INTERVAL_HOURS,
            CLEANUP_INTERVAL_HOURS,
            TimeUnit.HOURS
        );
    }

    public ProcessingStatus createStatus(String processId, int totalRecords) {
        ProcessingStatus status = new ProcessingStatus(processId, totalRecords);
        statusMap.put(processId, status);
        return status;
    }

    public Optional<ProcessingStatus> getStatus(String processId) {
        return Optional.ofNullable(statusMap.get(processId));
    }

    public void updateStatus(String processId, StatusType statusType) {
        ProcessingStatus status = statusMap.get(processId);
        if (status != null) {
            status.setStatus(statusType);
            if (statusType == StatusType.COMPLETED || statusType == StatusType.FAILED) {
                status.setCompletedAt(LocalDateTime.now());
            }
        }
    }

    public void markCompleted(String processId) {
        ProcessingStatus status = statusMap.get(processId);
        if (status != null) {
            status.markCompleted();
        }
    }

    public void markFailed(String processId, String errorMessage) {
        ProcessingStatus status = statusMap.get(processId);
        if (status != null) {
            status.markFailed(errorMessage);
        }
    }

    public void addEmailResult(String processId, EmailResult emailResult) {
        ProcessingStatus status = statusMap.get(processId);
        if (status != null) {
            status.addEmailResult(emailResult);
        }
    }

    public boolean exists(String processId) {
        return statusMap.containsKey(processId);
    }

    public int getTrackedProcessCount() {
        return statusMap.size();
    }

    private void cleanupOldRecords() {
        LocalDateTime cutoffTime = LocalDateTime.now().minusHours(CLEANUP_THRESHOLD_HOURS);
        
        statusMap.entrySet().removeIf(entry -> {
            ProcessingStatus status = entry.getValue();
            LocalDateTime recordTime = status.getCompletedAt() != null 
                ? status.getCompletedAt() 
                : status.getCreatedAt();
            
            return recordTime.isBefore(cutoffTime);
        });
    }

    public void triggerCleanup() {
        cleanupOldRecords();
    }

    public void shutdown() {
        cleanupExecutor.shutdown();
        try {
            if (!cleanupExecutor.awaitTermination(5, TimeUnit.SECONDS)) {
                cleanupExecutor.shutdownNow();
            }
        } catch (InterruptedException e) {
            cleanupExecutor.shutdownNow();
            Thread.currentThread().interrupt();
        }
    }
}