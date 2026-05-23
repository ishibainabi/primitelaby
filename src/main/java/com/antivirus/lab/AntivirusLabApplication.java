package com.antivirus.lab;

import com.antivirus.lab.config.MalwareSignatureProperties;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.context.properties.EnableConfigurationProperties;

@SpringBootApplication
@EnableConfigurationProperties(MalwareSignatureProperties.class)
public class AntivirusLabApplication {
    public static void main(String[] args) {
        SpringApplication.run(AntivirusLabApplication.class, args);
    }
}