package com.antivirus.lab.dto;

public class ExtendLicenseRequest {
    private String licenseCode;
    private Integer additionalDays;

    public String getLicenseCode() { return licenseCode; }
    public void setLicenseCode(String licenseCode) { this.licenseCode = licenseCode; }

    public Integer getAdditionalDays() { return additionalDays; }
    public void setAdditionalDays(Integer additionalDays) { this.additionalDays = additionalDays; }
}
