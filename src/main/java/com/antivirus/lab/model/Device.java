package com.antivirus.lab.model;

import jakarta.persistence.*;

@Entity
@Table(
        name = "device",
        uniqueConstraints = @UniqueConstraint(columnNames = {"user_id", "device_code"})
)
public class Device {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private String name;

    @Column(name = "mac_address")
    private String macAddress;

    @Column(name = "device_code", nullable = false)
    private String deviceCode;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "user_id", nullable = false)
    private User user;

    public Device() {}

    public Device(String name, String deviceCode, User user) {
        this.name = name;
        this.deviceCode = deviceCode;
        this.user = user;
    }

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public String getName() { return name; }
    public void setName(String name) { this.name = name; }

    public String getMacAddress() { return macAddress; }
    public void setMacAddress(String macAddress) { this.macAddress = macAddress; }

    public String getDeviceCode() { return deviceCode; }
    public void setDeviceCode(String deviceCode) { this.deviceCode = deviceCode; }

    public User getUser() { return user; }
    public void setUser(User user) { this.user = user; }
}
