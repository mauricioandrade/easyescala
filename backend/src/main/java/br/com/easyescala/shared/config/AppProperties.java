package br.com.easyescala.shared.config;

import java.net.URI;
import java.time.ZoneId;
import org.springframework.boot.context.properties.ConfigurationProperties;

@ConfigurationProperties(prefix = "easyescala")
public record AppProperties(ZoneId zone, URI frontendUrl, Mail mail) {

    public record Mail(String from) {
    }
}
