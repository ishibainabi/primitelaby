package com.antivirus.lab.controller;

import com.antivirus.lab.dto.*;
import com.antivirus.lab.service.LicenseService;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/licenses")
public class LicenseController {

    private final LicenseService licenseService;

    public LicenseController(LicenseService licenseService) {
        this.licenseService = licenseService;
    }

    @PostMapping("/create")
    public ResponseEntity<LicenseResponse> create(@RequestBody CreateLicenseRequest request,
                                                  Authentication auth) {
        return ResponseEntity.ok(licenseService.create(request, auth));
    }

    @PostMapping("/activate")
    public ResponseEntity<LicenseResponse> activate(@RequestBody ActivateLicenseRequest request,
                                                   Authentication auth) {
        return ResponseEntity.ok(licenseService.activate(request, auth));
    }

    @GetMapping("/check")
    public ResponseEntity<LicenseCheckResponse> check(@RequestParam String licenseCode,
                                                      @RequestParam Long userId,
                                                      @RequestParam String deviceId,
                                                      Authentication auth) {
        return ResponseEntity.ok(licenseService.check(licenseCode, userId, deviceId, auth));
    }

    @PostMapping("/extend")
    public ResponseEntity<LicenseResponse> extend(@RequestBody ExtendLicenseRequest request,
                                                  Authentication auth) {
        return ResponseEntity.ok(licenseService.extend(request, auth));
    }

    @PostMapping("/ticket")
    public ResponseEntity<TicketResponse> ticket(@RequestParam String deviceId,
                                                 @RequestParam(required = false) Long userId,
                                                 @RequestParam(required = false) String licenseCode,
                                                 Authentication auth) {
        return ResponseEntity.ok(licenseService.issueTicket(deviceId, userId, licenseCode, auth));
    }
}
