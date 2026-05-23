package com.antivirus.lab.dto;

public class CreateLicenseRequest {
    private String productName;
    private String licenseType;
    private Integer deviceCount;
    private String description;

    public String getProductName() { return productName; }
    public void setProductName(String productName) { this.productName = productName; }

    public String getLicenseType() { return licenseType; }
    public void setLicenseType(String licenseType) { this.licenseType = licenseType; }

    public Integer getDeviceCount() { return deviceCount; }
    public void setDeviceCount(Integer deviceCount) { this.deviceCount = deviceCount; }

    public String getDescription() { return description; }
    public void setDescription(String description) { this.description = description; }
}
