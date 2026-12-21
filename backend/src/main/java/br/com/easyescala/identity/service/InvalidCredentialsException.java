package br.com.easyescala.identity.service;

import br.com.easyescala.shared.error.BusinessException;
import org.springframework.http.HttpStatus;

public class InvalidCredentialsException extends BusinessException {

    public InvalidCredentialsException() {
        super(HttpStatus.UNAUTHORIZED, "invalid-credentials", "E-mail ou senha incorretos.");
    }
}
