package br.com.easyescala.shared.cpf;

import java.util.regex.Pattern;

public final class CpfValidator {

    private static final Pattern FORMAT = Pattern.compile("^[0-9]{11}$");
    private static final Pattern SEPARATORS = Pattern.compile("[.\\-\\s]");
    private static final int BASE_LENGTH = 9;
    private static final int MODULUS = 11;
    private static final int ASCII_ZERO = '0';

    private CpfValidator() {
    }

    public static String normalize(String cpf) {
        return cpf == null ? "" : SEPARATORS.matcher(cpf).replaceAll("");
    }

    public static boolean isValid(String cpf) {
        var value = normalize(cpf);
        if (!FORMAT.matcher(value).matches() || hasAllSameDigits(value)) {
            return false;
        }
        var firstDigit = checkDigit(value.substring(0, BASE_LENGTH));
        var secondDigit = checkDigit(value.substring(0, BASE_LENGTH) + firstDigit);
        return value.endsWith("" + firstDigit + secondDigit);
    }

    private static int checkDigit(String base) {
        var sum = 0;
        var weight = base.length() + 1;
        for (var i = 0; i < base.length(); i++) {
            sum += (base.charAt(i) - ASCII_ZERO) * (weight - i);
        }
        var remainder = sum % MODULUS;
        return remainder < 2 ? 0 : MODULUS - remainder;
    }

    private static boolean hasAllSameDigits(String value) {
        return value.chars().distinct().count() == 1;
    }
}
