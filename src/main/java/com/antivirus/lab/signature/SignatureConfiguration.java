package com.antivirus.lab.signature;
//Конфигурация signature.*
import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.context.annotation.Configuration;

@Configuration
@EnableConfigurationProperties(SignatureProperties.class)
public class SignatureConfiguration {
}
