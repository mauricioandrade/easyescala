package br.com.easyescala.shared.privacy;

public final class EmailMasker {

    private static final String MASK = "***";
    private static final char AT = '@';

    private EmailMasker() {
    }

    public static String mask(String email) {
        if (email == null || email.indexOf(AT) < 1) {
            return MASK;
        }
        var at = email.indexOf(AT);
        return email.charAt(0) + MASK + email.substring(at);
    }
}
