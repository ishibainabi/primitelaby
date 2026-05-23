package com.antivirus.lab.controller;

import com.antivirus.lab.dto.*;
import com.antivirus.lab.service.MalwareSignatureService;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;
import java.time.Instant;
import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/signatures")
public class SignaturesController {

    private final MalwareSignatureService signatureService;

    public SignaturesController(MalwareSignatureService signatureService) {
        this.signatureService = signatureService;
    }

    @GetMapping
    public ResponseEntity<List<MalwareSignatureResponse>> getFullDatabase() {
        return ResponseEntity.ok(signatureService.getFullDatabase());
    }

    @GetMapping("/increment")
    public ResponseEntity<List<MalwareSignatureResponse>> getIncrement(
            @RequestParam(required = false) Instant since) {
        return ResponseEntity.ok(signatureService.getIncrement(since));
    }

    @PostMapping("/list")
    public ResponseEntity<List<MalwareSignatureResponse>> getByIds(@RequestBody SignatureIdsRequest request) {
        return ResponseEntity.ok(signatureService.getByIds(request));
    }

    @PostMapping
    public ResponseEntity<MalwareSignatureResponse> create(@RequestBody SignatureDataRequest request,
                                                           Authentication auth) {
        return ResponseEntity.status(HttpStatus.CREATED).body(signatureService.create(request, auth));
    }

    @PutMapping("/{id}")
    public ResponseEntity<MalwareSignatureResponse> update(@PathVariable UUID id,
                                                           @RequestBody SignatureDataRequest request,
                                                           Authentication auth) {
        return ResponseEntity.ok(signatureService.update(id, request, auth));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(@PathVariable UUID id, Authentication auth) {
        signatureService.delete(id, auth);
        return ResponseEntity.noContent().build();
    }

    @GetMapping("/{id}/history")
    public ResponseEntity<List<MalwareSignatureHistoryResponse>> getHistory(@PathVariable UUID id) {
        return ResponseEntity.ok(signatureService.getHistory(id));
    }

    @GetMapping("/{id}/audit")
    public ResponseEntity<List<MalwareSignatureAuditResponse>> getAudit(@PathVariable UUID id) {
        return ResponseEntity.ok(signatureService.getAudit(id));
    }

    @GetMapping("/{id}/integrity")
    public ResponseEntity<SignatureIntegrityResponse> verifyIntegrity(@PathVariable UUID id) {
        return ResponseEntity.ok(new SignatureIntegrityResponse(id, signatureService.verifyIntegrity(id)));
    }
}
