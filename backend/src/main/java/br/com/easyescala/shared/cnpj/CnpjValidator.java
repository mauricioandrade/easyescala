package br.com.easyescala.shared.cnpj;

import java.util.regex.Pattern;

public final class CnpjValidator {

    private static final Pattern FORMAT = Pattern.compile("^[0-9A-Z]{12}[0-9]{2}$");
    private static final Pattern SEPARATORS = Pattern.compile("[./\\-\\s]");
    private static final int[] FIRST_WEIGHTS = {5, 4, 3, 2, 9, 8, 7, 6, 5, 4, 3, 2};
    private static final int[] SECOND_WEIGHTS = {6, 5, 4, 3, 2, 9, 8, 7, 6, 5, 4, 3, 2};
    private static final int BASE_LENGTH = 12;
    private static final int MODULUS = 11;
    private static final int ASCII_ZERO = '0';

    private CnpjValidator() {
    }

    public static String normalize(String cnpj) {
        return cnpj == null ? "" : SEPARATORS.matcher(cnpj).replaceAll("").toUpperCase();
    }

    public static boolean isValid(String cnpj) {
        var value = normalize(cnpj);
        if (!FORMAT.matcher(value).matches() || hasAllSameCharacters(value)) {
            return false;
        }
        var firstDigit = checkDigit(value.substring(0, BASE_LENGTH), FIRST_WEIGHTS);
        var secondDigit = checkDigit(value.substring(0, BASE_LENGTH) + firstDigit, SECOND_WEIGHTS);
        return value.endsWith("" + firstDigit + secondDigit);
    }

    private static int checkDigit(String base, int[] weights) {
        var sum = 0;
        for (var i = 0; i < weights.length; i++) {
            sum += (base.charAt(i) - ASCII_ZERO) * weights[i];
        }
        var remainder = sum % MODULUS;
        return remainder < 2 ? 0 : MODULUS - remainder;
    }

    private static boolean hasAllSameCharacters(String value) {
        return value.chars().distinct().count() == 1;
    }
}
