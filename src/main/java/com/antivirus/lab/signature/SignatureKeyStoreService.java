package com.antivirus.lab.signature;

import jakarta.annotation.PostConstruct;
import org.springframework.core.io.Resource;
import org.springframework.core.io.ResourceLoader;
import org.springframework.stereotype.Service;

import java.io.InputStream;
import java.security.KeyStore;
import java.security.PrivateKey;
import java.security.cert.Certificate;

/**
 * Загрузка и кеширование ключей из JKS/PKCS12 (classpath:, file:, путь ОС).
 Key Provider - JKS, приватный ключ + сертификат*/
@Service
public class SignatureKeyStoreService implements SigningKeyProvider {

    private final SignatureProperties properties;
    private final ResourceLoader resourceLoader;

    private volatile PrivateKey privateKey;
    private volatile Certificate certificate;

    public SignatureKeyStoreService(SignatureProperties properties, ResourceLoader resourceLoader) {
        this.properties = properties;
        this.resourceLoader = resourceLoader;
    }

    @PostConstruct
    public void loadKeys() {
        if (properties.getKeyStorePassword() == null || properties.getKeyStorePassword().isBlank()) {
            throw new SignatureConfigurationException("signature.key-store-password is not configured");
        }
        try {
            KeyStore keyStore = KeyStore.getInstance(properties.getKeyStoreType());
            Resource resource = resolveResource(properties.getKeyStorePath());
            char[] storePassword = properties.getKeyStorePassword().toCharArray();
            try (InputStream input = resource.getInputStream()) {
                keyStore.load(input, storePassword);
            }
            char[] keyPassword = properties.resolveKeyPassword();
            String alias = properties.getKeyAlias();
            PrivateKey loadedKey = (PrivateKey) keyStore.getKey(alias, keyPassword);
            Certificate loadedCert = keyStore.getCertificate(alias);
            if (loadedKey == null || loadedCert == null) {
                throw new SignatureConfigurationException(
                        "Key or certificate not found in keystore, alias: " + alias);
            }
            this.privateKey = loadedKey;
            this.certificate = loadedCert;
        } catch (SignatureConfigurationException ex) {
            throw ex;
        } catch (Exception ex) {
            throw new SignatureConfigurationException("Failed to load signing keystore", ex);
        }
    }

    @Override
    public PrivateKey getPrivateKey() {
        ensureLoaded();
        return privateKey;
    }

    @Override
    public Certificate getCertificate() {
        ensureLoaded();
        return certificate;
    }

    private void ensureLoaded() {
        if (privateKey == null || certificate == null) {
            throw new SignatureConfigurationException("Signing keystore is not initialized");
        }
    }

    private Resource resolveResource(String path) {
        if (path.startsWith("classpath:") || path.startsWith("file:")) {
            return resourceLoader.getResource(path);
        }
        return resourceLoader.getResource("file:" + path);
    }
}
