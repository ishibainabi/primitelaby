package com.antivirus.lab.signature;

import org.springframework.stereotype.Service;

import java.security.Signature;
import java.util.Base64;

/**Подпись/проверка
 * Фасад ЭЦП: канонизация → подпись SHA256withRSA → Base64.
 */
@Service
public class SigningService {

    private final PayloadCanonicalizer canonicalizer;
    private final SigningKeyProvider keyProvider;
    private final SignatureProperties properties;

    public SigningService(PayloadCanonicalizer canonicalizer,
                          SigningKeyProvider keyProvider,
                          SignatureProperties properties) {
        this.canonicalizer = canonicalizer;
        this.keyProvider = keyProvider;
        this.properties = properties;
    }

    public String getAlgorithm() {
        return properties.getAlgorithm();
    }

    public String sign(Object payload) {
        byte[] canonicalBytes = canonicalizer.canonicalize(payload); //!!!
        try {
            Signature signature = Signature.getInstance(properties.getAlgorithm());
            signature.initSign(keyProvider.getPrivateKey());
            signature.update(canonicalBytes);
            return Base64.getEncoder().encodeToString(signature.sign());
        } catch (SignatureException ex) {
            throw ex;
        } catch (Exception ex) {
            throw new SignatureCryptoException("Failed to sign payload", ex);
        }
    }

    public boolean verify(Object payload, String signatureBase64) {
        byte[] canonicalBytes = canonicalizer.canonicalize(payload);
        try {
            Signature verifier = Signature.getInstance(properties.getAlgorithm());
            verifier.initVerify(keyProvider.getCertificate());
            verifier.update(canonicalBytes);
            byte[] signatureBytes = Base64.getDecoder().decode(signatureBase64);
            return verifier.verify(signatureBytes);
        } catch (SignatureException ex) {
            throw ex;
        } catch (Exception ex) {
            throw new SignatureCryptoException("Failed to verify signature", ex);
        }
    }

    /** Канонический JSON (UTF-8) — для отладки и клиента. */
    public byte[] canonicalBytes(Object payload) {
        return canonicalizer.canonicalize(payload);
    }
}
