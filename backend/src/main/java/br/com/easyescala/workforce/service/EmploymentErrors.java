package br.com.easyescala.workforce.service;

import br.com.easyescala.shared.error.BusinessException;
import org.springframework.http.HttpStatus;

final class EmploymentErrors {

    private EmploymentErrors() {
    }

    static BusinessException dismissalBeforeAdmission() {
        return rule("dismissal-before-admission", "A data de desligamento não pode ser antes da admissão.");
    }

    static BusinessException alreadyDismissed() {
        return rule("already-dismissed",
                "Este funcionário já tem um desligamento registrado. Cancele-o antes de registrar outro.");
    }

    static BusinessException dismissalAlreadyEffective() {
        return rule("dismissal-already-effective",
                "Este desligamento já aconteceu e não pode ser cancelado. Use a readmissão.");
    }

    static BusinessException notDismissed() {
        return rule("employee-not-dismissed", "Só é possível readmitir um funcionário desligado.");
    }

    static BusinessException admissionBeforeLastDismissal() {
        return rule("admission-before-last-dismissal",
                "A nova admissão precisa ser depois da data do último desligamento.");
    }

    private static BusinessException rule(String type, String message) {
        return new BusinessException(HttpStatus.UNPROCESSABLE_CONTENT, type, message);
    }
}
