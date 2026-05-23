package com.antivirus.lab.signature;
//Конфигурация signature.*
import org.springframework.boot.context.properties.ConfigurationProperties;

@ConfigurationProperties(prefix = "signature")
public class SignatureProperties {

    private String keyStorePath = "classpath:signing.jks";
    private String keyStoreType = "JKS";
    private String keyStorePassword;
    private String keyAlias = "app-signing";
    private String keyPassword;
    private String algorithm = "SHA256withRSA";

    public String getKeyStorePath() { return keyStorePath; }
    public void setKeyStorePath(String keyStorePath) { this.keyStorePath = keyStorePath; }

    public String getKeyStoreType() { return keyStoreType; }
    public void setKeyStoreType(String keyStoreType) { this.keyStoreType = keyStoreType; }

    public String getKeyStorePassword() { return keyStorePassword; }
    public void setKeyStorePassword(String keyStorePassword) { this.keyStorePassword = keyStorePassword; }

    public String getKeyAlias() { return keyAlias; }
    public void setKeyAlias(String keyAlias) { this.keyAlias = keyAlias; }

    public String getKeyPassword() { return keyPassword; }
    public void setKeyPassword(String keyPassword) { this.keyPassword = keyPassword; }

    public String getAlgorithm() { return algorithm; }
    public void setAlgorithm(String algorithm) { this.algorithm = algorithm; }

    public char[] resolveKeyPassword() {
        if (keyPassword != null && !keyPassword.isBlank()) {
            return keyPassword.toCharArray();
        }
        if (keyStorePassword != null) {
            return keyStorePassword.toCharArray();
        }
        throw new SignatureConfigurationException("signature.key-store-password is not configured");
    }
}
