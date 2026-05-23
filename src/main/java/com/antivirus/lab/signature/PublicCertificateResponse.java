package com.antivirus.lab.signature;

public class PublicCertificateResponse {

    private String algorithm;
    private String certificatePem;

    public PublicCertificateResponse() {}

    public PublicCertificateResponse(String algorithm, String certificatePem) {
        this.algorithm = algorithm;
        this.certificatePem = certificatePem;
    }

    public String getAlgorithm() { return algorithm; }
    public void setAlgorithm(String algorithm) { this.algorithm = algorithm; }

    public String getCertificatePem() { return certificatePem; }
    public void setCertificatePem(String certificatePem) { this.certificatePem = certificatePem; }
}
