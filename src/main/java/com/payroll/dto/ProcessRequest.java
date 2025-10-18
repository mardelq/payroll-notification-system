package com.payroll.dto;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;
import org.springframework.web.multipart.MultipartFile;


public class ProcessRequest {

    @Pattern(regexp = "^(do|USA)$", message = "Country must be either 'do' or 'USA'")
    private String country = "do";

    @Size(max = 100, message = "Company name must not exceed 100 characters")
    private String companyName;

    @NotNull(message = "CSV file is required")
    private MultipartFile csvFile;


    public ProcessRequest() {
    }


    public ProcessRequest(String country, String companyName, MultipartFile csvFile) {
        this.country = country != null ? country : "do";
        this.companyName = companyName;
        this.csvFile = csvFile;
    }


    public String getCountry() {
        return country;
    }

    public void setCountry(String country) {
        this.country = country != null ? country : "do";
    }

    public String getCompanyName() {
        return companyName;
    }

    public void setCompanyName(String companyName) {
        this.companyName = companyName;
    }

    public MultipartFile getCsvFile() {
        return csvFile;
    }

    public void setCsvFile(MultipartFile csvFile) {
        this.csvFile = csvFile;
    }

    @Override
    public String toString() {
        return "ProcessRequest{" +
                "country='" + country + '\'' +
                ", companyName='" + companyName + '\'' +
                ", csvFile=" + (csvFile != null ? csvFile.getOriginalFilename() : "null") +
                '}';
    }
}