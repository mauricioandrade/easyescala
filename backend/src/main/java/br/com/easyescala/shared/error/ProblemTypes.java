package br.com.easyescala.shared.error;

import java.net.URI;

public final class ProblemTypes {

    private static final String BASE = "https://easyescala.com.br/problems/";

    private ProblemTypes() {
    }

    public static URI of(String type) {
        return URI.create(BASE + type);
    }
}
