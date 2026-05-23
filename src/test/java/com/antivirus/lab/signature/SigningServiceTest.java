package com.antivirus.lab.signature;

import com.antivirus.lab.dto.Ticket;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import org.springframework.core.io.DefaultResourceLoader;

import java.nio.file.Path;
import java.time.LocalDate;
import java.time.LocalDateTime;

import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.junit.jupiter.api.Assumptions.assumeTrue;

class SigningServiceTest {

    private static SigningService signingService;

    @BeforeAll
    static void setUp(@TempDir Path temp) throws Exception {
        Path keystore = temp.resolve("signing-test.jks");
        String password = "changeit";
        ProcessBuilder pb = new ProcessBuilder(
                "keytool", "-genkeypair",
                "-alias", "app-signing",
                "-keyalg", "RSA",
                "-keysize", "2048",
                "-storetype", "JKS",
                "-keystore", keystore.toString(),
                "-storepass", password,
                "-keypass", password,
                "-validity", "365",
                "-dname", "CN=Test"
        );
        Process process = pb.start();
        int code = process.waitFor();
        assumeTrue(code == 0, "keytool must be available to run signing tests");

        SignatureProperties properties = new SignatureProperties();
        properties.setKeyStorePath("file:" + keystore.toAbsolutePath());
        properties.setKeyStoreType("JKS");
        properties.setKeyStorePassword(password);
        properties.setKeyAlias("app-signing");
        properties.setAlgorithm("SHA256withRSA");

        SignatureKeyStoreService keyStoreService =
                new SignatureKeyStoreService(properties, new DefaultResourceLoader());
        keyStoreService.loadKeys();

        signingService = new SigningService(new JsonCanonicalizer(), keyStoreService, properties);
    }

    @Test
    void signAndVerifyTicket() {
        Ticket ticket = new Ticket();
        ticket.setServerCurrentDateTime(LocalDateTime.of(2026, 5, 23, 12, 0));
        ticket.setTicketLifetimeSeconds(86400L);
        ticket.setLicenseActivationDate(LocalDate.of(2026, 1, 1));
        ticket.setLicenseExpirationDate(LocalDate.of(2026, 12, 31));
        ticket.setUserId(3L);
        ticket.setDeviceId("device-001");
        ticket.setLicenseCode("LIC-TEST");
        ticket.setLicenseBlocked(false);

        String signature = signingService.sign(ticket);
        assertTrue(signingService.verify(ticket, signature));
    }
}
