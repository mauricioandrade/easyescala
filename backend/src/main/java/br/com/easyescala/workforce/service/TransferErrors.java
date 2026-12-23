package br.com.easyescala.workforce.service;

import br.com.easyescala.shared.error.BusinessException;
import org.springframework.http.HttpStatus;

final class TransferErrors {

    private TransferErrors() {
    }

    static BusinessException dateInPast() {
        return rule("transfer-date-in-past", "A data de início da transferência não pode ser no passado.");
    }

    static BusinessException beforeAdmission() {
        return rule("transfer-before-admission",
                "A transferência não pode começar antes da admissão. Para mudar o setor inicial, use a data de "
                        + "admissão.");
    }

    static BusinessException pending() {
        return rule("transfer-pending", "Já existe uma transferência futura. Cancele-a antes de registrar outra.");
    }

    static BusinessException sameDepartment() {
        return rule("same-department", "O funcionário já está neste setor.");
    }

    static BusinessException dismissed() {
        return rule("employee-dismissed", "Não é possível transferir um funcionário desligado.");
    }

    private static BusinessException rule(String type, String message) {
        return new BusinessException(HttpStatus.UNPROCESSABLE_CONTENT, type, message);
    }
}
