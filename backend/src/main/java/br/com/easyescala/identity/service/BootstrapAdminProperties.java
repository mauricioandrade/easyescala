package br.com.easyescala.identity.service;

import org.springframework.boot.context.properties.ConfigurationProperties;

@ConfigurationProperties(prefix = "easyescala.bootstrap")
public record BootstrapAdminProperties(String adminEmail, String adminPassword, String adminName) {

    boolean isConfigured() {
        return adminEmail != null && !adminEmail.isBlank() && adminPassword != null && !adminPassword.isBlank();
    }
}
