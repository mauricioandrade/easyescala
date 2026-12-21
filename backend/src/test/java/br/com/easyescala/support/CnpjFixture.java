package br.com.easyescala.support;

import java.util.concurrent.ThreadLocalRandom;

public final class CnpjFixture {

    private static final int[] FIRST_WEIGHTS = {5, 4, 3, 2, 9, 8, 7, 6, 5, 4, 3, 2};
    private static final int[] SECOND_WEIGHTS = {6, 5, 4, 3, 2, 9, 8, 7, 6, 5, 4, 3, 2};
    private static final String ALPHABET = "0123456789ABCDEFGHIJKLMNOPQRSTUVWXYZ";
    private static final int BASE_LENGTH = 12;

    private CnpjFixture() {
    }

    public static String random() {
        var base = new StringBuilder();
        var random = ThreadLocalRandom.current();
        for (var i = 0; i < BASE_LENGTH; i++) {
            base.append(ALPHABET.charAt(random.nextInt(ALPHABET.length())));
        }
        var first = digit(base.toString(), FIRST_WEIGHTS);
        var second = digit(base.toString() + first, SECOND_WEIGHTS);
        return base.toString() + first + second;
    }

    private static int digit(String base, int[] weights) {
        var sum = 0;
        for (var i = 0; i < weights.length; i++) {
            sum += (base.charAt(i) - '0') * weights[i];
        }
        var remainder = sum % 11;
        return remainder < 2 ? 0 : 11 - remainder;
    }
}
