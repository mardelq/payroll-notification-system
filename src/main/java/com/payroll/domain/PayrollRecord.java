package com.payroll.domain;

import jakarta.validation.constraints.*;
import java.math.BigDecimal;


public class PayrollRecord {

    @NotBlank(message = "Full name is required")
    @Size(max = 100, message = "Full name must not exceed 100 characters")
    private String fullName;

    @NotBlank(message = "Email is required")
    @Email(message = "Email must be valid")
    @Size(max = 100, message = "Email must not exceed 100 characters")
    private String email;

    @NotBlank(message = "Position is required")
    @Size(max = 100, message = "Position must not exceed 100 characters")
    private String position;

    @NotNull(message = "Health discount amount is required")
    @DecimalMin(value = "0.0", inclusive = true, message = "Health discount amount must be non-negative")
    @Digits(integer = 10, fraction = 2, message = "Health discount amount must have at most 2 decimal places")
    private BigDecimal healthDiscountAmount;

    @NotNull(message = "Social discount amount is required")
    @DecimalMin(value = "0.0", inclusive = true, message = "Social discount amount must be non-negative")
    @Digits(integer = 10, fraction = 2, message = "Social discount amount must have at most 2 decimal places")
    private BigDecimal socialDiscountAmount;

    @NotNull(message = "Taxes discount amount is required")
    @DecimalMin(value = "0.0", inclusive = true, message = "Taxes discount amount must be non-negative")
    @Digits(integer = 10, fraction = 2, message = "Taxes discount amount must have at most 2 decimal places")
    private BigDecimal taxesDiscountAmount;

    @NotNull(message = "Other discount amount is required")
    @DecimalMin(value = "0.0", inclusive = true, message = "Other discount amount must be non-negative")
    @Digits(integer = 10, fraction = 2, message = "Other discount amount must have at most 2 decimal places")
    private BigDecimal otherDiscountAmount;

    @NotNull(message = "Gross salary is required")
    @DecimalMin(value = "0.01", message = "Gross salary must be greater than zero")
    @Digits(integer = 10, fraction = 2, message = "Gross salary must have at most 2 decimal places")
    private BigDecimal grossSalary;

    @NotNull(message = "Gross payment is required")
    @DecimalMin(value = "0.01", message = "Gross payment must be greater than zero")
    @Digits(integer = 10, fraction = 2, message = "Gross payment must have at most 2 decimal places")
    private BigDecimal grossPayment;

    @NotNull(message = "Net payment is required")
    @DecimalMin(value = "0.01", message = "Net payment must be greater than zero")
    @Digits(integer = 10, fraction = 2, message = "Net payment must have at most 2 decimal places")
    private BigDecimal netPayment;

    @NotBlank(message = "Period is required")
    @Pattern(regexp = "\\d{4}-\\d{2}-\\d{2}", message = "Period must be in YYYY-MM-DD format")
    private String period;


    public PayrollRecord() {
    }


    public PayrollRecord(String fullName, String email, String position, 
                        BigDecimal healthDiscountAmount, BigDecimal socialDiscountAmount,
                        BigDecimal taxesDiscountAmount, BigDecimal otherDiscountAmount,
                        BigDecimal grossSalary, BigDecimal grossPayment, 
                        BigDecimal netPayment, String period) {
        this.fullName = fullName;
        this.email = email;
        this.position = position;
        this.healthDiscountAmount = healthDiscountAmount;
        this.socialDiscountAmount = socialDiscountAmount;
        this.taxesDiscountAmount = taxesDiscountAmount;
        this.otherDiscountAmount = otherDiscountAmount;
        this.grossSalary = grossSalary;
        this.grossPayment = grossPayment;
        this.netPayment = netPayment;
        this.period = period;
    }


    public String getFullName() {
        return fullName;
    }

    public void setFullName(String fullName) {
        this.fullName = fullName;
    }

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = email;
    }

    public String getPosition() {
        return position;
    }

    public void setPosition(String position) {
        this.position = position;
    }

    public BigDecimal getHealthDiscountAmount() {
        return healthDiscountAmount;
    }

    public void setHealthDiscountAmount(BigDecimal healthDiscountAmount) {
        this.healthDiscountAmount = healthDiscountAmount;
    }

    public BigDecimal getSocialDiscountAmount() {
        return socialDiscountAmount;
    }

    public void setSocialDiscountAmount(BigDecimal socialDiscountAmount) {
        this.socialDiscountAmount = socialDiscountAmount;
    }

    public BigDecimal getTaxesDiscountAmount() {
        return taxesDiscountAmount;
    }

    public void setTaxesDiscountAmount(BigDecimal taxesDiscountAmount) {
        this.taxesDiscountAmount = taxesDiscountAmount;
    }

    public BigDecimal getOtherDiscountAmount() {
        return otherDiscountAmount;
    }

    public void setOtherDiscountAmount(BigDecimal otherDiscountAmount) {
        this.otherDiscountAmount = otherDiscountAmount;
    }

    public BigDecimal getGrossSalary() {
        return grossSalary;
    }

    public void setGrossSalary(BigDecimal grossSalary) {
        this.grossSalary = grossSalary;
    }

    public BigDecimal getGrossPayment() {
        return grossPayment;
    }

    public void setGrossPayment(BigDecimal grossPayment) {
        this.grossPayment = grossPayment;
    }

    public BigDecimal getNetPayment() {
        return netPayment;
    }

    public void setNetPayment(BigDecimal netPayment) {
        this.netPayment = netPayment;
    }

    public String getPeriod() {
        return period;
    }

    public void setPeriod(String period) {
        this.period = period;
    }

    @Override
    public String toString() {
        return "PayrollRecord{" +
                "fullName='" + fullName + '\'' +
                ", email='" + email + '\'' +
                ", position='" + position + '\'' +
                ", healthDiscountAmount=" + healthDiscountAmount +
                ", socialDiscountAmount=" + socialDiscountAmount +
                ", taxesDiscountAmount=" + taxesDiscountAmount +
                ", otherDiscountAmount=" + otherDiscountAmount +
                ", grossSalary=" + grossSalary +
                ", grossPayment=" + grossPayment +
                ", netPayment=" + netPayment +
                ", period='" + period + '\'' +
                '}';
    }
}