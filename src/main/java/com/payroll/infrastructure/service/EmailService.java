package com.payroll.infrastructure.service;

import com.payroll.domain.EmailResult;
import com.payroll.domain.PayrollRecord;
import jakarta.mail.MessagingException;
import jakarta.mail.internet.MimeMessage;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.core.io.ByteArrayResource;
import org.springframework.mail.MailException;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.mail.javamail.MimeMessageHelper;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;

@Service
public class EmailService {

    private static final Logger logger = LoggerFactory.getLogger(EmailService.class);
    private static final String STATUS_FAILED = "failed";

    private final JavaMailSender mailSender;

    @Autowired
    public EmailService(JavaMailSender mailSender) {
        this.mailSender = mailSender;
    }

    /**
     * Sends a payroll paystub PDF via email to the employee
     * 
     * @param payrollRecord The employee's payroll data
     * @param pdfContent The PDF content as byte array
     * @param companyName The company name for email subject and content
     * @return EmailResult with delivery status and timestamp
     */
    public EmailResult sendPaystubEmail(PayrollRecord payrollRecord, byte[] pdfContent, String companyName) {
        String employeeEmail = payrollRecord.getEmail();
        String employeeName = payrollRecord.getFullName();
        
        logger.info("Attempting to send paystub email to: {}", employeeEmail);
        
        try {
            MimeMessage message = mailSender.createMimeMessage();
            MimeMessageHelper helper = new MimeMessageHelper(message, true, "UTF-8");
            
            // Set email properties
            helper.setTo(employeeEmail);
            helper.setSubject(String.format("Paystub - %s - %s", companyName, payrollRecord.getPeriod()));
            
            // Create email body
            String emailBody = createEmailBody(employeeName, companyName, payrollRecord.getPeriod());
            helper.setText(emailBody, false);
            
            // Attach PDF
            String filename = String.format("paystub_%s_%s.pdf", 
                employeeName.replaceAll("\\s+", "_"), 
                payrollRecord.getPeriod());
            helper.addAttachment(filename, new ByteArrayResource(pdfContent));
            
            // Send email
            mailSender.send(message);
            
            logger.info("Successfully sent paystub email to: {}", employeeEmail);
            return new EmailResult(employeeEmail, "sent", LocalDateTime.now());
            
        } catch (MessagingException e) {
            logger.error("Failed to create email message for {}: {}", employeeEmail, e.getMessage());
            return new EmailResult(employeeEmail, STATUS_FAILED, LocalDateTime.now(), 
                "Failed to create email message: " + e.getMessage());
                
        } catch (MailException e) {
            logger.error("Failed to send email to {}: {}", employeeEmail, e.getMessage());
            return new EmailResult(employeeEmail, STATUS_FAILED, LocalDateTime.now(), 
                "Failed to send email: " + e.getMessage());
                
        } catch (Exception e) {
            logger.error("Unexpected error sending email to {}: {}", employeeEmail, e.getMessage());
            return new EmailResult(employeeEmail, STATUS_FAILED, LocalDateTime.now(), 
                "Unexpected error: " + e.getMessage());
        }
    }

    /**
     * Creates the email body content for the paystub email
     */
    private String createEmailBody(String employeeName, String companyName, String period) {
        return """
            Dear %s,
            
            Please find attached your paystub for the period %s.
            
            If you have any questions regarding your paystub, please contact the HR department.
            
            Best regards,
            %s HR Department""".formatted(employeeName, period, companyName);
    }

    /**
     * Validates email configuration by checking if JavaMailSender is properly configured
     * 
     * @return true if email service is ready to send emails
     */
    public boolean isEmailServiceReady() {
        try {
            // Try to create a test message to validate configuration
            mailSender.createMimeMessage();
            logger.debug("Email service is ready - JavaMailSender is properly configured");
            return true;
        } catch (Exception e) {
            logger.warn("Email service is not ready: {}", e.getMessage());
            return false;
        }
    }
}