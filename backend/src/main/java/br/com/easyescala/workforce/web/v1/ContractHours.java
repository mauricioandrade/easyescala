package br.com.easyescala.workforce.web.v1;

import java.math.BigDecimal;
import java.math.RoundingMode;

final class ContractHours {

    private static final BigDecimal MINUTES_PER_HOUR = BigDecimal.valueOf(60);

    private ContractHours() {
    }

    static int toMinutes(BigDecimal hours) {
        return hours.multiply(MINUTES_PER_HOUR).setScale(0, RoundingMode.HALF_UP).intValueExact();
    }

    static BigDecimal toHours(int minutes) {
        return BigDecimal.valueOf(minutes).divide(MINUTES_PER_HOUR, 2, RoundingMode.HALF_UP).stripTrailingZeros();
    }

    static String blankToNull(String value) {
        return value == null || value.isBlank() ? null : value.strip();
    }
}
