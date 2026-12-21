package br.com.easyescala.identity.service;

import java.util.UUID;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

@Component
class PasswordChecker {

    private final PasswordEncoder passwordEncoder;
    private final String dummyHash;

    PasswordChecker(PasswordEncoder passwordEncoder) {
        this.passwordEncoder = passwordEncoder;
        this.dummyHash = passwordEncoder.encode(UUID.randomUUID().toString());
    }

    boolean matches(String rawPassword, String hash) {
        return PasswordPolicy.fitsHash(rawPassword) && passwordEncoder.matches(rawPassword, hash);
    }

    void spendTimeOnDummyHash(String rawPassword) {
        matches(rawPassword, dummyHash);
    }
}
