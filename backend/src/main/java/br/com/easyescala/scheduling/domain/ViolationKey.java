package br.com.easyescala.scheduling.domain;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.time.LocalDate;
import java.util.HexFormat;
import java.util.List;
import java.util.UUID;

/**
 * Stable identity of a violation across recalculations: a hash of code, employee and dates.
 */
public record ViolationKey(String value) {

    private static final int HEX_LENGTH = 24;

    public static ViolationKey of(RuleCode code, UUID employeeId, List<LocalDate> dates) {
        var text = code + "|" + employeeId + "|" + dates;
        try {
            var hash = MessageDigest.getInstance("SHA-256").digest(text.getBytes(StandardCharsets.UTF_8));
            return new ViolationKey(HexFormat.of().formatHex(hash).substring(0, HEX_LENGTH));
        } catch (NoSuchAlgorithmException e) {
            throw new IllegalStateException("SHA-256 is always available", e);
        }
    }
}
