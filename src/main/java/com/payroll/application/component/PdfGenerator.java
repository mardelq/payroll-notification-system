package com.payroll.application.component;

import com.itextpdf.kernel.pdf.PdfDocument;
import com.itextpdf.kernel.pdf.PdfWriter;
import com.itextpdf.layout.Document;
import com.itextpdf.layout.element.Cell;
import com.itextpdf.layout.element.Image;
import com.itextpdf.layout.element.Paragraph;
import com.itextpdf.layout.element.Table;
import com.itextpdf.layout.properties.TextAlignment;
import com.itextpdf.layout.properties.HorizontalAlignment;
import com.itextpdf.layout.properties.UnitValue;
import com.itextpdf.io.image.ImageDataFactory;
import com.payroll.domain.PayrollRecord;
import com.payroll.infrastructure.exception.PdfGenerationException;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.math.BigDecimal;
import java.text.NumberFormat;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.Locale;

@Component
public class PdfGenerator {

    private static final Logger logger = LoggerFactory.getLogger(PdfGenerator.class);
    private static final NumberFormat CURRENCY_FORMAT = NumberFormat.getCurrencyInstance(Locale.US);
    private static final DateTimeFormatter TIMESTAMP_FORMAT = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");

    public byte[] generatePaystub(PayrollRecord payrollRecord, String companyName) {
        logger.debug("Generating PDF paystub for employee: {}", payrollRecord.getFullName());

        try (ByteArrayOutputStream outputStream = new ByteArrayOutputStream()) {
            PdfWriter writer = new PdfWriter(outputStream);
            PdfDocument pdfDocument = new PdfDocument(writer);
            Document document = new Document(pdfDocument);

            addCompanyHeader(document, companyName);
            addEmployeeInformation(document, payrollRecord);
            addSalaryBreakdownTable(document, payrollRecord);
            addTimestampFooter(document);

            document.close();

            byte[] pdfBytes = outputStream.toByteArray();
            logger.debug("Successfully generated PDF paystub for employee: {} (size: {} bytes)",
                    payrollRecord.getFullName(), pdfBytes.length);

            return pdfBytes;

        } catch (IOException e) {
            logger.error("Failed to generate PDF paystub for employee: {}", payrollRecord.getFullName(), e);
            throw new PdfGenerationException("Failed to generate PDF paystub", e);
        } catch (Exception e) {
            logger.error("Unexpected error generating PDF paystub for employee: {}", payrollRecord.getFullName(), e);
            throw new PdfGenerationException("Unexpected error during PDF generation", e);
        }
    }

    private void addCompanyHeader(Document document, String companyName) {
        Table headerTable = new Table(UnitValue.createPercentArray(new float[] { 1 }))
                .setWidth(UnitValue.createPercentValue(100))
                .setMarginBottom(20);

        Cell headerCell = new Cell();

        Image logo = loadCompanyLogo(companyName);
        if (logo != null) {
            logger.info("Loaded logo for company: {}", companyName);
            logo.setWidth(150);
            logo.setHeight(75);
            logo.setHorizontalAlignment(HorizontalAlignment.CENTER);
            headerCell.add(logo);
        } else {
            Paragraph companyNameParagraph = new Paragraph(companyName != null ? companyName : "Company Name")
                    .setFontSize(18)
                    .setBold()
                    .setTextAlignment(TextAlignment.CENTER);
            headerCell.add(companyNameParagraph);
        }

        headerCell.setTextAlignment(TextAlignment.CENTER);
        headerTable.addCell(headerCell);
        document.add(headerTable);

        Paragraph title = new Paragraph("PAYROLL STATEMENT")
                .setFontSize(14)
                .setBold()
                .setTextAlignment(TextAlignment.CENTER)
                .setMarginBottom(30);

        document.add(title);
    }

    private Image loadCompanyLogo(String companyName) {
        if (companyName == null || companyName.trim().isEmpty()) {
            return null;
        }

        String normalizedName = companyName.toLowerCase().trim();
        String[] extensions = { ".png", ".jpg", ".jpeg" };

        // Try loading from external logos directory first (Docker volume mount)
        for (String extension : extensions) {
            String externalLogoPath = "/app/logos/" + normalizedName + extension;
            logger.info("Attempting to load logo for company: {} from external path: {}", companyName,
                    externalLogoPath);

            try {
                java.io.File logoFile = new java.io.File(externalLogoPath);
                if (logoFile.exists() && logoFile.isFile()) {
                    Image logo = new Image(ImageDataFactory.create(externalLogoPath));
                    logger.info("Successfully loaded logo for company: {} from external path: {}", companyName,
                            externalLogoPath);
                    return logo;
                }
            } catch (Exception e) {
                logger.debug("Could not load logo from external path: {} - {}", externalLogoPath, e.getMessage());
            }
        }

        // Fallback to classpath resources (built-in logos)
        for (String extension : extensions) {
            String classpathLogoPath = "/logos/" + normalizedName + extension;
            logger.info("Attempting to load logo for company: {} from classpath: {}", companyName, classpathLogoPath);

            try (InputStream logoStream = getClass().getResourceAsStream(classpathLogoPath)) {
                if (logoStream != null) {
                    byte[] logoBytes = logoStream.readAllBytes();
                    Image logo = new Image(ImageDataFactory.create(logoBytes));
                    logger.info("Successfully loaded logo for company: {} from classpath: {}", companyName,
                            classpathLogoPath);
                    return logo;
                }
            } catch (Exception e) {
                logger.debug("Could not load logo from classpath: {} - {}", classpathLogoPath, e.getMessage());
            }
        }

        logger.debug("No logo found for company: {}", companyName);
        return null;
    }

    private void addEmployeeInformation(Document document, PayrollRecord payrollRecord) {
        Table employeeTable = new Table(UnitValue.createPercentArray(new float[] { 1, 2 }))
                .setWidth(UnitValue.createPercentValue(100))
                .setMarginBottom(20);

        addInfoRow(employeeTable, "Employee Name:", payrollRecord.getFullName());
        addInfoRow(employeeTable, "Email:", payrollRecord.getEmail());
        addInfoRow(employeeTable, "Position:", payrollRecord.getPosition());
        addInfoRow(employeeTable, "Pay Period:", payrollRecord.getPeriod());

        document.add(employeeTable);
    }

    private void addInfoRow(Table table, String label, String value) {
        table.addCell(new Cell().add(new Paragraph(label).setBold()));
        table.addCell(new Cell().add(new Paragraph(value != null ? value : "")));
    }

    private void addSalaryBreakdownTable(Document document, PayrollRecord payrollRecord) {
        Paragraph tableTitle = new Paragraph("SALARY BREAKDOWN")
                .setFontSize(12)
                .setBold()
                .setMarginBottom(10);

        document.add(tableTitle);

        Table salaryTable = new Table(UnitValue.createPercentArray(new float[] { 3, 1 }))
                .setWidth(UnitValue.createPercentValue(100))
                .setMarginBottom(20);

        salaryTable.addHeaderCell(new Cell().add(new Paragraph("Description").setBold()));
        salaryTable
                .addHeaderCell(new Cell().add(new Paragraph("Amount").setBold().setTextAlignment(TextAlignment.RIGHT)));

        addSalaryRow(salaryTable, "Gross Salary", payrollRecord.getGrossSalary());
        addSalaryRow(salaryTable, "Gross Payment", payrollRecord.getGrossPayment());

        addSalaryRow(salaryTable, "Health Insurance Deduction", payrollRecord.getHealthDiscountAmount(), true);
        addSalaryRow(salaryTable, "Social Security Deduction", payrollRecord.getSocialDiscountAmount(), true);
        addSalaryRow(salaryTable, "Tax Deduction", payrollRecord.getTaxesDiscountAmount(), true);
        addSalaryRow(salaryTable, "Other Deductions", payrollRecord.getOtherDiscountAmount(), true);

        BigDecimal totalDeductions = payrollRecord.getHealthDiscountAmount()
                .add(payrollRecord.getSocialDiscountAmount())
                .add(payrollRecord.getTaxesDiscountAmount())
                .add(payrollRecord.getOtherDiscountAmount());

        addSalaryRow(salaryTable, "Total Deductions", totalDeductions, true);

        Cell netPaymentLabel = new Cell().add(new Paragraph("NET PAYMENT").setBold());
        Cell netPaymentAmount = new Cell().add(new Paragraph(formatCurrency(payrollRecord.getNetPayment())).setBold()
                .setTextAlignment(TextAlignment.RIGHT));

        salaryTable.addCell(netPaymentLabel);
        salaryTable.addCell(netPaymentAmount);

        document.add(salaryTable);
    }

    private void addSalaryRow(Table table, String description, BigDecimal amount) {
        addSalaryRow(table, description, amount, false);
    }

    private void addSalaryRow(Table table, String description, BigDecimal amount, boolean isDeduction) {
        String formattedAmount = formatCurrency(amount);
        if (isDeduction && amount.compareTo(BigDecimal.ZERO) > 0) {
            formattedAmount = "(" + formattedAmount + ")";
        }

        table.addCell(new Cell().add(new Paragraph(description)));
        table.addCell(new Cell().add(new Paragraph(formattedAmount).setTextAlignment(TextAlignment.RIGHT)));
    }

    private void addTimestampFooter(Document document) {
        String timestamp = LocalDateTime.now().format(TIMESTAMP_FORMAT);

        Paragraph footer = new Paragraph("Generated on: " + timestamp)
                .setFontSize(8)
                .setTextAlignment(TextAlignment.RIGHT)
                .setMarginTop(30);

        document.add(footer);
    }

    private String formatCurrency(BigDecimal amount) {
        return CURRENCY_FORMAT.format(amount);
    }
}