package com.payroll.application.service;

import com.payroll.application.component.CsvProcessor;
import com.payroll.application.component.StatusTracker;
import com.payroll.domain.PayrollRecord;
import com.payroll.domain.ProcessingStatus;
import com.payroll.infrastructure.exception.PayrollException;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;

import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.util.List;
import java.util.UUID;

@Service
public class PayrollService {

    private static final Logger logger = LoggerFactory.getLogger(PayrollService.class);

    private final CsvProcessor csvProcessor;
    private final StatusTracker statusTracker;
    private final AsyncPayrollProcessor asyncPayrollProcessor;

    @Autowired
    public PayrollService(CsvProcessor csvProcessor, 
                         StatusTracker statusTracker,
                         AsyncPayrollProcessor asyncPayrollProcessor) {
        this.csvProcessor = csvProcessor;
        this.statusTracker = statusTracker;
        this.asyncPayrollProcessor = asyncPayrollProcessor;
    }

    public String initiatePayrollProcessing(MultipartFile csvFile, String companyName, String country) {
        String processId = UUID.randomUUID().toString();
        
        logger.info("Initiating payroll processing with process ID: {}", processId);
        
        try {
            List<PayrollRecord> payrollRecords = csvProcessor.processCsv(csvFile);
            statusTracker.createStatus(processId, payrollRecords.size());
            
            logger.info("Created processing status for {} records with process ID: {}", 
                       payrollRecords.size(), processId);
            
            asyncPayrollProcessor.processPayrollAsync(processId, payrollRecords, companyName);
            
            return processId;
            
        } catch (Exception e) {
            logger.error("Failed to initiate payroll processing for process ID: {}", processId, e);
            statusTracker.markFailed(processId, "Failed to initiate processing: " + e.getMessage());
            throw new PayrollException("Failed to initiate payroll processing", e);
        }
    }



    public ProcessingStatus getProcessingStatus(String processId) {
        return statusTracker.getStatus(processId).orElse(null);
    }

    public boolean processExists(String processId) {
        return statusTracker.exists(processId);
    }
}