package com.antivirus.lab.config;

import com.antivirus.lab.model.LicenseType;
import com.antivirus.lab.model.Product;
import com.antivirus.lab.repository.LicenseTypeRepository;
import com.antivirus.lab.repository.ProductRepository;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;

@Component
public class LicenseDataLoader implements CommandLineRunner {

    private final ProductRepository productRepository;
    private final LicenseTypeRepository licenseTypeRepository;

    public LicenseDataLoader(ProductRepository productRepository,
                             LicenseTypeRepository licenseTypeRepository) {
        this.productRepository = productRepository;
        this.licenseTypeRepository = licenseTypeRepository;
    }

    @Override
    public void run(String... args) {
        if (productRepository.count() == 0) {
            productRepository.save(new Product("Антивирус лаб"));
        }
        if (licenseTypeRepository.count() == 0) {
            licenseTypeRepository.save(new LicenseType("ПЛАТНАЯ", 365, "Платная лицензия"));
            licenseTypeRepository.save(new LicenseType("ПРОБНАЯ", 30, "Пробная лицензия"));
        }
    }
}
