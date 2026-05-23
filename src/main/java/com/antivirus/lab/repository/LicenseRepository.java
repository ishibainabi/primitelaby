package com.antivirus.lab.repository;

import com.antivirus.lab.model.License;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface LicenseRepository extends JpaRepository<License, Long> {
    Optional<License> findByCode(String code);
    boolean existsByCode(String code);
}
