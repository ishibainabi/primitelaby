package com.antivirus.lab.signature;

import java.security.PrivateKey;
import java.security.cert.Certificate;

/**
 * Поставщик согласованной пары ключей для подписи и проверки.
 */
public interface SigningKeyProvider {

    PrivateKey getPrivateKey();

    Certificate getCertificate();
}
