package com.antivirus.lab.dto;

import java.time.LocalDate;
import java.time.LocalDateTime;

/**
 * Тикет с информацией о лицензии для передачи клиенту.
 */
public class Ticket {

    /** Текущая дата и время сервера */
    private LocalDateTime serverCurrentDateTime;

    /** Время жизни тикета (секунды) */
    private long ticketLifetimeSeconds;

    /** Дата активации лицензии */
    private LocalDate licenseActivationDate;

    /** Дата истечения лицензии */
    private LocalDate licenseExpirationDate;

    /** Идентификатор пользователя */
    private Long userId;

    /** Идентификатор устройства (внешний код) */
    private String deviceId;

    /** Код лицензии */
    private String licenseCode;

    /** Флаг блокировки лицензии */
    private boolean licenseBlocked;

    public LocalDateTime getServerCurrentDateTime() { return serverCurrentDateTime; }
    public void setServerCurrentDateTime(LocalDateTime serverCurrentDateTime) {
        this.serverCurrentDateTime = serverCurrentDateTime;
    }

    public long getTicketLifetimeSeconds() { return ticketLifetimeSeconds; }
    public void setTicketLifetimeSeconds(long ticketLifetimeSeconds) {
        this.ticketLifetimeSeconds = ticketLifetimeSeconds;
    }

    public LocalDate getLicenseActivationDate() { return licenseActivationDate; }
    public void setLicenseActivationDate(LocalDate licenseActivationDate) {
        this.licenseActivationDate = licenseActivationDate;
    }

    public LocalDate getLicenseExpirationDate() { return licenseExpirationDate; }
    public void setLicenseExpirationDate(LocalDate licenseExpirationDate) {
        this.licenseExpirationDate = licenseExpirationDate;
    }

    public Long getUserId() { return userId; }
    public void setUserId(Long userId) { this.userId = userId; }

    public String getDeviceId() { return deviceId; }
    public void setDeviceId(String deviceId) { this.deviceId = deviceId; }

    public String getLicenseCode() { return licenseCode; }
    public void setLicenseCode(String licenseCode) { this.licenseCode = licenseCode; }

    public boolean isLicenseBlocked() { return licenseBlocked; }
    public void setLicenseBlocked(boolean licenseBlocked) { this.licenseBlocked = licenseBlocked; }
}
