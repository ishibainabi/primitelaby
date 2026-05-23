package com.antivirus.lab.signature;

public class SignatureCryptoException extends SignatureException {

    public SignatureCryptoException(String message) {
        super(message);
    }

    public SignatureCryptoException(String message, Throwable cause) {
        super(message, cause);
    }
}
