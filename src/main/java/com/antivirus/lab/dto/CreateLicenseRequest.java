package com.antivirus.lab.dto;

import java.time.LocalDate;

public class CreateLicenseRequest {
    private String productName;
    private String licenseType;
    private Long ownerId;
    private Integer deviceCount;
    private LocalDate expirationDate;
    private String description;

    public String getProductName() { return productName; }
    public void setProductName(String productName) { this.productName = productName; }

    public String getLicenseType() { return licenseType; }
    public void setLicenseType(String licenseType) { this.licenseType = licenseType; }

    public Long getOwnerId() { return ownerId; }
    public void setOwnerId(Long ownerId) { this.ownerId = ownerId; }

    public Integer getDeviceCount() { return deviceCount; }
    public void setDeviceCount(Integer deviceCount) { this.deviceCount = deviceCount; }

    public LocalDate getExpirationDate() { return expirationDate; }
    public void setExpirationDate(LocalDate expirationDate) { this.expirationDate = expirationDate; }

    public String getDescription() { return description; }
    public void setDescription(String description) { this.description = description; }
}
