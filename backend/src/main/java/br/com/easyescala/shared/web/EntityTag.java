package br.com.easyescala.shared.web;

import br.com.easyescala.shared.error.BusinessException;
import org.springframework.http.HttpStatus;

public final class EntityTag {

    private static final String WEAK_PREFIX = "W/";
    private static final String QUOTE = "\"";
    private static final String STALE_DETAIL =
            "Os dados mudaram desde que você abriu esta tela. Recarregue e tente de novo.";
    private static final String REQUIRED_DETAIL = "Recarregue a tela antes de alterar estes dados.";

    private EntityTag() {
    }

    public static String format(long version) {
        return QUOTE + version + QUOTE;
    }

    public static long parseRequired(String ifMatch) {
        if (ifMatch == null || ifMatch.isBlank()) {
            throw new BusinessException(HttpStatus.PRECONDITION_REQUIRED, "if-match-required", REQUIRED_DETAIL);
        }
        var tag = ifMatch.strip();
        if (tag.startsWith(WEAK_PREFIX)) {
            tag = tag.substring(WEAK_PREFIX.length());
        }
        try {
            return Long.parseLong(tag.replace(QUOTE, ""));
        } catch (NumberFormatException e) {
            throw new BusinessException(HttpStatus.PRECONDITION_FAILED, "stale-version", STALE_DETAIL);
        }
    }
}
