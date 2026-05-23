package com.antivirus.lab.signature;

/**
 * Детерминированное представление payload для подписи (RFC 8785 / JCS).
 */
public interface PayloadCanonicalizer {

    byte[] canonicalize(Object payload);
}
