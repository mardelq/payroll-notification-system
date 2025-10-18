package com.payroll.application.service;

import com.payroll.application.component.PdfGenerator;
import com.payroll.application.component.StatusTracker;
import com.payroll.domain.EmailResult;
import com.payroll.domain.PayrollRecord;
import com.payroll.domain.ProcessingStatus;
import com.payroll.infrastructure.exception.PayrollException;
import com.payroll.infrastructure.service.EmailService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class AsyncPayrollProcessor {

    private static final Logger logger = LoggerFactory.getLogger(AsyncPayrollProcessor.class);

    private final PdfGenerator pdfGenerator;
    private final EmailService emailService;
    private final StatusTracker statusTracker;

    @Autowired
    public AsyncPayrollProcessor(PdfGenerator pdfGenerator,
                                EmailService emailService, 
                                StatusTracker statusTracker) {
        this.pdfGenerator = pdfGenerator;
        this.emailService = emailService;
        this.statusTracker = statusTracker;
    }

    @Async("payrollTaskExecutor")
    public void processPayrollAsync(String processId, List<PayrollRecord> payrollRecords, String companyName) {
        logger.info("Starting asynchronous payroll processing for process ID: {} with {} records", 
                   processId, payrollRecords.size());
        
        try {
            for (PayrollRecord payrollRecord : payrollRecords) {
                try {
                    processIndividualPayroll(processId, payrollRecord, companyName);
                } catch (Exception e) {
                    logger.error("Failed to process payroll for employee: {} in process: {}", 
                               payrollRecord.getFullName(), processId, e);
                    
                    EmailResult failedResult = new EmailResult(
                        payrollRecord.getEmail(), 
                        "failed", 
                        java.time.LocalDateTime.now(),
                        "Processing failed: " + e.getMessage()
                    );
                    statusTracker.addEmailResult(processId, failedResult);
                }
            }
            
            statusTracker.markCompleted(processId);
            
            ProcessingStatus finalStatus = statusTracker.getStatus(processId).orElse(null);
            if (finalStatus != null) {
                logger.info("Completed payroll processing for process ID: {}. " +
                           "Total: {}, Successful: {}, Failed: {}", 
                           processId, 
                           finalStatus.getTotalRecords(),
                           finalStatus.getSuccessfulEmailsCount(),
                           finalStatus.getFailedEmailsCount());
            }
            
        } catch (Exception e) {
            logger.error("Critical error during payroll processing for process ID: {}", processId, e);
            statusTracker.markFailed(processId, "Critical processing error: " + e.getMessage());
        }
    }

    private void processIndividualPayroll(String processId, PayrollRecord payrollRecord, String companyName) {
        String employeeName = payrollRecord.getFullName();
        String employeeEmail = payrollRecord.getEmail();
        
        logger.debug("Processing payroll for employee: {} ({})", employeeName, employeeEmail);
        
        try {
            logger.debug("Generating PDF for employee: {}", employeeName);
            byte[] pdfContent = pdfGenerator.generatePaystub(payrollRecord, companyName);
            
            logger.debug("Sending email to employee: {}", employeeEmail);
            EmailResult emailResult = emailService.sendPaystubEmail(payrollRecord, pdfContent, companyName);
            
            statusTracker.addEmailResult(processId, emailResult);
            
            if ("sent".equals(emailResult.getStatus())) {
                logger.debug("Successfully processed payroll for employee: {}", employeeName);
            } else {
                logger.warn("Failed to send email for employee: {} - {}", 
                           employeeName, emailResult.getErrorMessage());
            }
            
        } catch (Exception e) {
            logger.error("Failed to process individual payroll for employee: {}", employeeName, e);
            throw new PayrollException("Failed to process payroll for employee: " + employeeName, e);
        }
    }
}