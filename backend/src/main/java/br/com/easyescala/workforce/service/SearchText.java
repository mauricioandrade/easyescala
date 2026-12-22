package br.com.easyescala.workforce.service;

import br.com.easyescala.workforce.data.EmployeeSearchCriteria.TextFilter;
import java.util.Locale;
import java.util.regex.Pattern;

final class SearchText {

    private static final Pattern CPF_TYPING = Pattern.compile("[\\d.\\-\\s]+");
    private static final Pattern NON_DIGIT = Pattern.compile("\\D");
    private static final String WILDCARD = "%";

    private SearchText() {
    }

    static TextFilter parse(String text) {
        if (text == null || text.isBlank()) {
            return TextFilter.NONE;
        }
        var stripped = text.strip();
        if (CPF_TYPING.matcher(stripped).matches()) {
            return new TextFilter(null, contains(NON_DIGIT.matcher(stripped).replaceAll("")));
        }
        return new TextFilter(contains(escape(stripped.toLowerCase(Locale.ROOT))), null);
    }

    static String contains(String value) {
        return WILDCARD + value + WILDCARD;
    }

    static String escape(String value) {
        return value.replace("\\", "\\\\").replace("%", "\\%").replace("_", "\\_");
    }
}
