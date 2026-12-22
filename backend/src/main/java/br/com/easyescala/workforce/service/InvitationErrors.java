package br.com.easyescala.workforce.service;

import br.com.easyescala.shared.error.BusinessException;
import org.springframework.http.HttpStatus;

final class InvitationErrors {

    private InvitationErrors() {
    }

    static BusinessException withoutEmail() {
        return new BusinessException(HttpStatus.UNPROCESSABLE_CONTENT, "employee-without-email",
                "Cadastre o e-mail do funcionário para enviar o convite.");
    }

    static BusinessException dismissed() {
        return new BusinessException(HttpStatus.UNPROCESSABLE_CONTENT, "employee-dismissed",
                "Não é possível convidar um funcionário desligado.");
    }

    static BusinessException alreadyLinked() {
        return new BusinessException(HttpStatus.CONFLICT, "already-linked",
                "Esta pessoa já tem acesso ligado a um cadastro de funcionário nesta empresa.");
    }
}
