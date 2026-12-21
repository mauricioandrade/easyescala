package br.com.easyescala.identity.service;

import org.springframework.boot.context.properties.ConfigurationProperties;

@ConfigurationProperties(prefix = "easyescala.legal")
public record LegalProperties(String termsVersion, String privacyVersion) {
}
