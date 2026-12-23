package br.com.easyescala.support;

import java.util.concurrent.ThreadLocalRandom;

public final class CpfFixture {

    private static final int BASE_LENGTH = 9;

    private CpfFixture() {
    }

    public static String random() {
        var base = new StringBuilder();
        var random = ThreadLocalRandom.current();
        base.append(1 + random.nextInt(9));
        for (var i = 1; i < BASE_LENGTH; i++) {
            base.append(random.nextInt(10));
        }
        base.append(digit(base));
        base.append(digit(base));
        return base.toString();
    }

    private static int digit(CharSequence digits) {
        var sum = 0;
        for (var i = 0; i < digits.length(); i++) {
            sum += (digits.charAt(i) - '0') * (digits.length() + 1 - i);
        }
        var remainder = sum % 11;
        return remainder < 2 ? 0 : 11 - remainder;
    }
}
