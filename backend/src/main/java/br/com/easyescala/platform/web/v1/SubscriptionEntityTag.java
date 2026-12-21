package br.com.easyescala.platform.web.v1;

import br.com.easyescala.shared.error.BusinessException;
import org.springframework.http.HttpStatus;

final class SubscriptionEntityTag {

    private static final String WEAK_PREFIX = "W/";
    private static final String QUOTE = "\"";

    private SubscriptionEntityTag() {
    }

    static String format(long version) {
        return QUOTE + version + QUOTE;
    }

    static long parseRequired(String ifMatch) {
        if (ifMatch == null || ifMatch.isBlank()) {
            throw new BusinessException(HttpStatus.PRECONDITION_REQUIRED, "if-match-required",
                    "Recarregue a empresa antes de alterar a assinatura.");
        }
        var tag = ifMatch.strip();
        if (tag.startsWith(WEAK_PREFIX)) {
            tag = tag.substring(WEAK_PREFIX.length());
        }
        try {
            return Long.parseLong(tag.replace(QUOTE, ""));
        } catch (NumberFormatException e) {
            throw new BusinessException(HttpStatus.PRECONDITION_FAILED, "stale-version",
                    "A assinatura foi alterada por outra pessoa. Recarregue e tente de novo.");
        }
    }
}
