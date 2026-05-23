package com.antivirus.lab.dto;

import java.util.UUID;

public class SignatureIntegrityResponse {

    private UUID id;
    private boolean valid;

    public SignatureIntegrityResponse() {
    }

    public SignatureIntegrityResponse(UUID id, boolean valid) {
        this.id = id;
        this.valid = valid;
    }

    public UUID getId() {
        return id;
    }

    public void setId(UUID id) {
        this.id = id;
    }

    public boolean isValid() {
        return valid;
    }

    public void setValid(boolean valid) {
        this.valid = valid;
    }
}
