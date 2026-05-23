package com.antivirus.lab.service;

import com.antivirus.lab.dto.*;
import com.antivirus.lab.model.*;
import com.antivirus.lab.repository.*;
import com.antivirus.lab.signature.SigningService;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

@Service
public class LicenseService {

    private final ProductRepository productRepository;
    private final LicenseTypeRepository licenseTypeRepository;
    private final LicenseRepository licenseRepository;
    private final DeviceRepository deviceRepository;
    private final DeviceLicenseRepository deviceLicenseRepository;
    private final LicenseHistoryRepository licenseHistoryRepository;
    private final UserRepository userRepository;
    private final SigningService signingService;

    @Value("${ticket.lifetime-seconds:86400}")
    private long ticketLifetimeSeconds;

    public LicenseService(ProductRepository productRepository,
                          LicenseTypeRepository licenseTypeRepository,
                          LicenseRepository licenseRepository,
                          DeviceRepository deviceRepository,
                          DeviceLicenseRepository deviceLicenseRepository,
                          LicenseHistoryRepository licenseHistoryRepository,
                          UserRepository userRepository,
                          SigningService signingService) {
        this.productRepository = productRepository;
        this.licenseTypeRepository = licenseTypeRepository;
        this.licenseRepository = licenseRepository;
        this.deviceRepository = deviceRepository;
        this.deviceLicenseRepository = deviceLicenseRepository;
        this.licenseHistoryRepository = licenseHistoryRepository;
        this.userRepository = userRepository;
        this.signingService = signingService; //Модуль внедряется через конструктор Spring:
    }

    @Transactional
    public LicenseResponse create(CreateLicenseRequest request, Authentication auth) {
        validateCreateRequest(request);

        Product product = productRepository.findByNameIgnoreCase(request.getProductName())
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Product not found"));
        if (product.isBlocked()) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Product is blocked");
        }

        LicenseType licenseType = licenseTypeRepository.findByNameIgnoreCase(request.getLicenseType())
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "License type not found"));

        License license = new License();
        license.setCode(generateLicenseCode());
        license.setProduct(product);
        license.setLicenseType(licenseType);
        license.setDeviceCount(request.getDeviceCount());
        license.setDescription(request.getDescription());
        license.setBlocked(false);

        license = licenseRepository.save(license);
        recordHistory(license, resolveActor(auth), LicenseHistoryStatus.CREATED,
                "License created: " + license.getCode());

        LicenseResponse response = toResponse(license);
        response.setMessage("License created successfully");
        return response;
    }

    @Transactional
    public LicenseResponse activate(ActivateLicenseRequest request, Authentication auth) {
        License license = findLicenseByCode(request.getLicenseCode());
        validateActivateRequest(request, license);
        assertLicenseUsable(license);

        User user = userRepository.findById(request.getUserId())
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "User not found"));
        if (license.getOwner() != null || license.getUser() != null) {
            assertUserAllowedForLicense(license, user.getId());
        }

        Device device = deviceRepository.findByDeviceCodeAndUserId(request.getDeviceId(), user.getId())
                .orElseGet(() -> deviceRepository.save(new Device(request.getDeviceId(), request.getDeviceId(), user)));

        if (deviceLicenseRepository.existsByLicenseAndDevice(license, device)) {
            LicenseResponse response = toResponse(license);
            response.setMessage("License already activated on this device");
            return response;
        }

        long activations = deviceLicenseRepository.countByLicense(license);
        if (activations >= license.getDeviceCount()) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Device limit reached for this license");
        }

        deviceLicenseRepository.save(new DeviceLicense(license, device, LocalDateTime.now()));

        if (license.getFirstActivationDate() == null) {
            license.setFirstActivationDate(LocalDate.now());
            license.setEndingDate(request.getExpirationDate());
            license.setOwner(user);
        }
        license.setUser(user);
        licenseRepository.save(license);

        recordHistory(license, resolveActor(auth), LicenseHistoryStatus.ACTIVATED,
                "Activated on device " + request.getDeviceId());

        LicenseResponse response = toResponse(license);
        response.setMessage("License activated successfully");
        return response;
    }

    @Transactional
    public LicenseCheckResponse check(String licenseCode, Long userId, String deviceId, Authentication auth) {
        if (licenseCode == null || licenseCode.isBlank()) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "licenseCode is required");
        }
        if (userId == null) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "userId is required");
        }
        if (deviceId == null || deviceId.isBlank()) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "deviceId is required");
        }

        License license = findLicenseByCode(licenseCode);
        LicenseCheckResponse response = new LicenseCheckResponse();
        response.setLicenseCode(licenseCode);
        response.setUserId(userId);
        response.setDeviceId(deviceId);

        if (license.isBlocked()) {
            return invalid(response, "License is blocked");
        }
        if (license.getEndingDate() == null) {
            return invalid(response, "License is not activated");
        }
        if (license.getEndingDate().isBefore(LocalDate.now())) {
            return invalid(response, "License has expired");
        }
        if (!isUserAllowedForLicense(license, userId)) {
            return invalid(response, "User is not allowed to use this license");
        }

        Device device = deviceRepository.findByDeviceCodeAndUserId(deviceId, userId)
                .orElse(null);
        if (device == null || !deviceLicenseRepository.existsByLicenseAndDevice(license, device)) {
            return invalid(response, "License is not activated on this device");
        }

        recordHistory(license, resolveActor(auth), LicenseHistoryStatus.CHECKED,
                "License check passed for device " + deviceId);

        response.setValid(true);
        response.setExpiresAt(license.getEndingDate());
        response.setMessage("License is valid");
        return response;
    }

    @Transactional
    public LicenseResponse extend(ExtendLicenseRequest request, Authentication auth) {
        if (request.getLicenseCode() == null || request.getLicenseCode().isBlank()) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "licenseCode is required");
        }
        if (request.getAdditionalDays() == null || request.getAdditionalDays() <= 0) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "additionalDays must be positive");
        }

        License license = findLicenseByCode(request.getLicenseCode());
        if (license.getEndingDate() == null) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "License is not activated");
        }
        LocalDate baseDate = license.getEndingDate().isBefore(LocalDate.now())
                ? LocalDate.now()
                : license.getEndingDate();
        license.setEndingDate(baseDate.plusDays(request.getAdditionalDays()));
        licenseRepository.save(license);

        recordHistory(license, resolveActor(auth), LicenseHistoryStatus.EXTENDED,
                "Extended by " + request.getAdditionalDays() + " days");

        LicenseResponse response = toResponse(license);
        response.setMessage("License extended successfully");
        return response;
    }

    @Transactional
    public TicketResponse issueTicket(String deviceId, Long userId, String licenseCode, Authentication auth) {
        if (deviceId == null || deviceId.isBlank()) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "deviceId is required");
        }

        Device device = resolveDevice(deviceId, userId);
        License license = resolveLicenseForTicket(device, licenseCode); //проверка: лицензия активирована на устройстве

        if (!deviceLicenseRepository.existsByLicenseAndDevice(license, device)) {
            if (!isUserAllowedForLicense(license, device.getUser().getId())) {
                throw new ResponseStatusException(HttpStatus.FORBIDDEN,
                        "User is not allowed to use this license");
            }
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST,
                    "License is not activated on this device");
        }

        Ticket ticket = new Ticket();
        ticket.setServerCurrentDateTime(LocalDateTime.now());
        ticket.setTicketLifetimeSeconds(ticketLifetimeSeconds);
        ticket.setLicenseActivationDate(license.getFirstActivationDate());
        ticket.setLicenseExpirationDate(license.getEndingDate());
        ticket.setUserId(device.getUser().getId());
        ticket.setDeviceId(device.getDeviceCode());
        ticket.setLicenseCode(license.getCode());
        ticket.setLicenseBlocked(license.isBlocked());

        TicketResponse response = new TicketResponse(); //Реализовано для выдачи тикета Подключение модуля ЭЦП к лицензии
        response.setTicket(ticket);
        response.setSignature(signingService.sign(ticket));  // ЭЦП
        response.setSignatureAlgorithm(signingService.getAlgorithm());

        recordHistory(license, resolveActor(auth), LicenseHistoryStatus.TICKET_ISSUED,
                "Ticket issued for device " + deviceId);

        return response;
    }

    private License resolveLicenseForTicket(Device device, String licenseCode) {
        if (licenseCode != null && !licenseCode.isBlank()) {
            return findLicenseByCode(licenseCode);
        }

        List<DeviceLicense> activations = deviceLicenseRepository.findByDevice(device);
        License selected = null;
        for (DeviceLicense activation : activations) {
            License license = activation.getLicense();
            LocalDate endingDate = license.getEndingDate();
            if (endingDate != null && !endingDate.isBefore(LocalDate.now())) {
                if (selected != null) {
                    throw new ResponseStatusException(HttpStatus.BAD_REQUEST,
                            "licenseCode is required when multiple active licenses exist on device");
                }
                selected = license;
            }
        }
        if (selected == null) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "No active license found on device");
        }
        return selected;
    }

    private Device resolveDevice(String deviceId, Long userId) {
        if (userId != null) {
            return deviceRepository.findByDeviceCodeAndUserId(deviceId, userId)
                    .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Device not found"));
        }
        List<Device> devices = deviceRepository.findByDeviceCode(deviceId);
        if (devices.isEmpty()) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Device not found");
        }
        if (devices.size() > 1) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST,
                    "userId is required when multiple devices share the same deviceId");
        }
        return devices.get(0);
    }

    private License findLicenseByCode(String code) {
        return licenseRepository.findByCode(code)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "License not found"));
    }

    private void assertLicenseUsable(License license) {
        if (license.isBlocked()) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "License is blocked");
        }
        LocalDate endingDate = license.getEndingDate();
        if (endingDate != null && endingDate.isBefore(LocalDate.now())) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "License has expired");
        }
    }

    private void assertUserAllowedForLicense(License license, Long userId) {
        if (!isUserAllowedForLicense(license, userId)) {
            throw new ResponseStatusException(HttpStatus.FORBIDDEN, "User is not allowed to use this license");
        }
    }

    private boolean isUserAllowedForLicense(License license, Long userId) {
        return (license.getOwner() != null && license.getOwner().getId().equals(userId))
                || (license.getUser() != null && license.getUser().getId().equals(userId));
    }

    private void validateCreateRequest(CreateLicenseRequest request) {
        if (request.getProductName() == null || request.getProductName().isBlank()) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "productName is required");
        }
        if (request.getLicenseType() == null || request.getLicenseType().isBlank()) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "licenseType is required");
        }
        if (request.getDeviceCount() == null || request.getDeviceCount() < 1) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "deviceCount must be at least 1");
        }
    }

    private void validateActivateRequest(ActivateLicenseRequest request, License license) {
        if (request.getLicenseCode() == null || request.getLicenseCode().isBlank()) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "licenseCode is required");
        }
        if (request.getUserId() == null) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "userId is required");
        }
        if (request.getDeviceId() == null || request.getDeviceId().isBlank()) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "deviceId is required");
        }
        if (license.getEndingDate() == null && request.getExpirationDate() == null) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST,
                    "expirationDate is required on first activation");
        }
    }

    private String generateLicenseCode() {
        String code;
        do {
            code = "LIC-" + UUID.randomUUID().toString().substring(0, 8).toUpperCase();
        } while (licenseRepository.existsByCode(code));
        return code;
    }

    private void recordHistory(License license, User actor, LicenseHistoryStatus status, String description) {
        licenseHistoryRepository.save(new LicenseHistory(license, actor, status, description));
    }

    private User resolveActor(Authentication auth) {
        if (auth == null) {
            throw new ResponseStatusException(HttpStatus.UNAUTHORIZED, "Authentication required");
        }
        return userRepository.findByUsername(auth.getName())
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.UNAUTHORIZED, "User not found"));
    }

    private LicenseCheckResponse invalid(LicenseCheckResponse response, String message) {
        response.setValid(false);
        response.setMessage(message);
        return response;
    }

    private LicenseResponse toResponse(License license) {
        LicenseResponse response = new LicenseResponse();
        response.setLicenseCode(license.getCode());
        response.setOwnerId(license.getOwner() != null ? license.getOwner().getId() : null);
        response.setUserId(license.getUser() != null ? license.getUser().getId() : null);
        response.setProductName(license.getProduct().getName());
        response.setLicenseType(license.getLicenseType().getName());
        response.setDeviceCount(license.getDeviceCount());
        response.setExpirationDate(license.getEndingDate());
        response.setFirstActivationDate(license.getFirstActivationDate());
        response.setBlocked(license.isBlocked());
        response.setDescription(license.getDescription());
        return response;
    }
}
