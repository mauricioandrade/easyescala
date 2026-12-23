package br.com.easyescala.identity.service;

import br.com.easyescala.shared.error.BusinessException;
import org.springframework.http.HttpStatus;

public class AccessEndedException extends BusinessException {

    private static final String MESSAGE = "Seu acesso ao EasyEscala foi encerrado. Fale com a sua empresa.";

    public AccessEndedException() {
        super(HttpStatus.UNAUTHORIZED, "access-ended", MESSAGE);
    }
}
