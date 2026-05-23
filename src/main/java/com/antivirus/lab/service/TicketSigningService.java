package com.antivirus.lab.service;

import com.antivirus.lab.dto.Ticket;
import jakarta.annotation.PostConstruct;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.io.Resource;
import org.springframework.stereotype.Service;

import java.nio.charset.StandardCharsets;
import java.security.KeyStore;
import java.security.PrivateKey;
import java.security.Signature;
import java.util.Base64;
import java.util.stream.Collectors;
import java.util.stream.Stream;

@Service
public class TicketSigningService {

    private static final String SIGNATURE_ALGORITHM = "SHA256withRSA";

    @Value("${server.ssl.key-store}")
    private Resource keyStoreResource;

    @Value("${server.ssl.key-store-password}")
    private String keyStorePassword;

    @Value("${server.ssl.key-alias}")
    private String keyAlias;

    private PrivateKey privateKey;

    @PostConstruct
    public void init() throws Exception {
        KeyStore keyStore = KeyStore.getInstance("PKCS12");
        try (var input = keyStoreResource.getInputStream()) {
            keyStore.load(input, keyStorePassword.toCharArray());
        }
        privateKey = (PrivateKey) keyStore.getKey(keyAlias, keyStorePassword.toCharArray());
        if (privateKey == null) {
            throw new IllegalStateException("Private key not found in keystore, alias: " + keyAlias);
        }
    }

    public String getSignatureAlgorithm() {
        return SIGNATURE_ALGORITHM;
    }

    /**
     * Формирует каноническое представление тикета и подписывает его закрытым ключом (ЭЦП).
     */
    public String sign(Ticket ticket) {
        try {
            String payload = buildCanonicalPayload(ticket);
            Signature signature = Signature.getInstance(SIGNATURE_ALGORITHM);
            signature.initSign(privateKey);
            signature.update(payload.getBytes(StandardCharsets.UTF_8));
            return Base64.getEncoder().encodeToString(signature.sign());
        } catch (Exception e) {
            throw new IllegalStateException("Failed to sign ticket", e);
        }
    }

    /**
     * Строка для подписи — фиксированный порядок полей (клиент может проверить подпись по той же строке).
     */
    public String buildCanonicalPayload(Ticket ticket) {
        return Stream.of(
                String.valueOf(ticket.getServerCurrentDateTime()),
                String.valueOf(ticket.getTicketLifetimeSeconds()),
                String.valueOf(ticket.getLicenseActivationDate()),
                String.valueOf(ticket.getLicenseExpirationDate()),
                String.valueOf(ticket.getUserId()),
                ticket.getDeviceId(),
                String.valueOf(ticket.isLicenseBlocked()),
                ticket.getLicenseCode()
        ).collect(Collectors.joining("|"));
    }
}
