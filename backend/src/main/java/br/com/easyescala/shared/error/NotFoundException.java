package br.com.easyescala.shared.error;

import org.springframework.http.HttpStatus;

public class NotFoundException extends BusinessException {

    private static final String TYPE = "not-found";
    private static final String MESSAGE = "Recurso não encontrado.";

    public NotFoundException() {
        super(HttpStatus.NOT_FOUND, TYPE, MESSAGE);
    }
}
