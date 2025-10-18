package com.payroll.web.controller;

import com.payroll.application.service.PayrollService;
import com.payroll.domain.ProcessingStatus;
import com.payroll.dto.ProcessRequest;
import com.payroll.dto.ProcessResponse;
import com.payroll.dto.StatusResponse;
import com.payroll.infrastructure.exception.CsvValidationException;
import com.payroll.infrastructure.exception.PayrollException;
import jakarta.validation.Valid;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/payroll")
public class PayrollController {

    private static final Logger logger = LoggerFactory.getLogger(PayrollController.class);

    private final PayrollService payrollService;

    @Autowired
    public PayrollController(PayrollService payrollService) {
        this.payrollService = payrollService;
    }

    @PostMapping("/process")
    public ResponseEntity<ProcessResponse> processPayroll(@Valid @ModelAttribute ProcessRequest request) {
        logger.info("Received payroll processing request for company: {}, country: {}", 
                   request.getCompanyName(), request.getCountry());
        
        try {
            if (request.getCsvFile() == null || request.getCsvFile().isEmpty()) {
                logger.warn("Empty or null CSV file provided");
                return ResponseEntity.badRequest()
                    .body(ProcessResponse.error("CSV file is required and cannot be empty"));
            }

            if (request.getCsvFile().getSize() > 10 * 1024 * 1024) {
                logger.warn("CSV file too large: {} bytes", request.getCsvFile().getSize());
                return ResponseEntity.badRequest()
                    .body(ProcessResponse.error("CSV file size cannot exceed 10MB"));
            }

            String filename = request.getCsvFile().getOriginalFilename();
            if (filename == null || !filename.toLowerCase().endsWith(".csv")) {
                logger.warn("Invalid file type: {}", filename);
                return ResponseEntity.badRequest()
                    .body(ProcessResponse.error("File must be a CSV file"));
            }

            String processId = payrollService.initiatePayrollProcessing(
                request.getCsvFile(), 
                request.getCompanyName(), 
                request.getCountry()
            );

            logger.info("Successfully initiated payroll processing with process ID: {}", processId);
            return ResponseEntity.ok(ProcessResponse.success(processId));

        } catch (CsvValidationException e) {
            logger.error("CSV validation failed", e);
            return ResponseEntity.badRequest()
                .body(ProcessResponse.error("CSV validation failed: " + e.getMessage()));
        } catch (PayrollException e) {
            logger.error("Payroll processing failed", e);
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                .body(ProcessResponse.error("Processing failed: " + e.getMessage()));
        } catch (Exception e) {
            logger.error("Unexpected error during payroll processing", e);
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                .body(ProcessResponse.error("An unexpected error occurred"));
        }
    }

    @GetMapping("/status/{processId}")
    public ResponseEntity<StatusResponse> getProcessingStatus(@PathVariable String processId) {
        logger.info("Received status request for process ID: {}", processId);
        
        try {
            if (processId == null || processId.trim().isEmpty()) {
                logger.warn("Empty or null process ID provided");
                return ResponseEntity.badRequest()
                    .body(StatusResponse.notFound("Process ID cannot be empty"));
            }

            ProcessingStatus status = payrollService.getProcessingStatus(processId);
            
            if (status == null) {
                logger.warn("Process ID not found: {}", processId);
                return ResponseEntity.status(HttpStatus.NOT_FOUND)
                    .body(StatusResponse.notFound(processId));
            }

            logger.info("Retrieved status for process ID {}: {}", processId, status.getStatus());
            return ResponseEntity.ok(new StatusResponse(status));

        } catch (Exception e) {
            logger.error("Error retrieving status for process ID: {}", processId, e);
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                .body(StatusResponse.notFound(processId));
        }
    }
}