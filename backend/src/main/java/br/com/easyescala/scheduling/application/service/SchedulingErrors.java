package br.com.easyescala.scheduling.application.service;

import br.com.easyescala.shared.error.BusinessException;
import org.springframework.http.HttpStatus;

final class SchedulingErrors {

    private SchedulingErrors() {
    }

    static BusinessException shiftCodeTaken() {
        return new BusinessException(HttpStatus.CONFLICT, "shift-code-taken",
                "Já existe um turno ativo com este código.");
    }

    static BusinessException staleVersion() {
        return new BusinessException(HttpStatus.PRECONDITION_FAILED, "stale-version",
                "Os dados mudaram desde que você abriu esta tela. Recarregue e tente de novo.");
    }
}
