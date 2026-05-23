package com.antivirus.lab.repository;

import com.antivirus.lab.model.Device;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface DeviceRepository extends JpaRepository<Device, Long> {
    Optional<Device> findByDeviceCodeAndUserId(String deviceCode, Long userId);
    List<Device> findByDeviceCode(String deviceCode);
}
