package com.antivirus.lab.repository;

import com.antivirus.lab.model.Device;
import com.antivirus.lab.model.DeviceLicense;
import com.antivirus.lab.model.License;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface DeviceLicenseRepository extends JpaRepository<DeviceLicense, Long> {
    long countByLicense(License license);
    boolean existsByLicenseAndDevice(License license, Device device);
    Optional<DeviceLicense> findByLicenseAndDevice(License license, Device device);
    List<DeviceLicense> findByDevice(Device device);
}
