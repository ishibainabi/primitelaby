package com.antivirus.lab.controller;

import com.antivirus.lab.signature.PublicCertificateResponse;
import com.antivirus.lab.signature.SignatureKeyStoreService;
import com.antivirus.lab.signature.SignatureProperties;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.security.cert.Certificate;
import java.util.Base64;
//API публичного ключа GET /signature/public-certificate http api Принимает запросы, отдаёт JSON
@RestController
@RequestMapping("/signature")
public class SignatureController {

    private final SignatureKeyStoreService keyStoreService;
    private final SignatureProperties properties;

    public SignatureController(SignatureKeyStoreService keyStoreService,
                               SignatureProperties properties) {
        this.keyStoreService = keyStoreService;
        this.properties = properties;
    }

    /**
     * Публичный сертификат для проверки подписи тикета на клиенте.
     */
    @GetMapping("/public-certificate")
    public ResponseEntity<PublicCertificateResponse> publicCertificate() throws Exception {
        Certificate certificate = keyStoreService.getCertificate();
        String base64 = Base64.getEncoder().encodeToString(certificate.getEncoded());
        String pem = "-----BEGIN CERTIFICATE-----\n"
                + base64.replaceAll("(.{64})", "$1\n")
                + "\n-----END CERTIFICATE-----\n";
        return ResponseEntity.ok(new PublicCertificateResponse(properties.getAlgorithm(), pem));
    }
}
