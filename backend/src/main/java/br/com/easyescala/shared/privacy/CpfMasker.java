package br.com.easyescala.shared.privacy;

import br.com.easyescala.shared.cpf.CpfValidator;

public final class CpfMasker {

    private static final String FULL_MASK = "***.***.***-**";
    private static final int CPF_LENGTH = 11;
    private static final int VISIBLE_START = 3;
    private static final int VISIBLE_MIDDLE = 6;
    private static final int VISIBLE_END = 9;

    private CpfMasker() {
    }

    public static String mask(String cpf) {
        var digits = CpfValidator.normalize(cpf);
        if (digits.length() != CPF_LENGTH || !digits.chars().allMatch(Character::isDigit)) {
            return FULL_MASK;
        }
        return "***." + digits.substring(VISIBLE_START, VISIBLE_MIDDLE) + "."
                + digits.substring(VISIBLE_MIDDLE, VISIBLE_END) + "-**";
    }
}
