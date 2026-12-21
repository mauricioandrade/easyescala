package br.com.easyescala.identity.service;

import br.com.easyescala.shared.error.BusinessException;
import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.io.UncheckedIOException;
import java.nio.charset.StandardCharsets;
import java.util.Locale;
import java.util.Set;
import java.util.stream.Collectors;
import org.springframework.core.io.ClassPathResource;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Component;

@Component
public class PasswordPolicy {

    public static final int MIN_LENGTH = 10;
    public static final int MAX_LENGTH = 64;
    public static final int MAX_HASHABLE_BYTES = 72;
    private static final String COMMON_PASSWORDS = "security/common-passwords.txt";
    private static final String TYPE = "weak-password";

    private final Set<String> commonPasswords;

    public PasswordPolicy() {
        this.commonPasswords = loadCommonPasswords();
    }

    public void validate(String password) {
        if (password == null || password.length() < MIN_LENGTH) {
            throw weak("A senha precisa ter pelo menos " + MIN_LENGTH + " caracteres.");
        }
        if (password.length() > MAX_LENGTH || !fitsHash(password)) {
            throw weak("A senha pode ter no máximo " + MAX_LENGTH + " caracteres.");
        }
        if (commonPasswords.contains(password.toLowerCase(Locale.ROOT))) {
            throw weak("Essa senha é muito comum e fácil de adivinhar. Escolha outra.");
        }
    }

    public static boolean fitsHash(String password) {
        return password.getBytes(StandardCharsets.UTF_8).length <= MAX_HASHABLE_BYTES;
    }

    private static BusinessException weak(String reason) {
        return new BusinessException(HttpStatus.UNPROCESSABLE_CONTENT, TYPE, reason);
    }

    private static Set<String> loadCommonPasswords() {
        var resource = new ClassPathResource(COMMON_PASSWORDS);
        try (var input = resource.getInputStream();
                var reader = new BufferedReader(new InputStreamReader(input, StandardCharsets.UTF_8))) {
            return reader.lines()
                    .map(String::strip)
                    .filter(line -> !line.isEmpty())
                    .map(line -> line.toLowerCase(Locale.ROOT))
                    .collect(Collectors.toUnmodifiableSet());
        } catch (IOException e) {
            throw new UncheckedIOException("Could not load " + COMMON_PASSWORDS, e);
        }
    }
}
