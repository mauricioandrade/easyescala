package br.com.easyescala.workforce.service;

import br.com.easyescala.shared.error.BusinessException;
import java.util.Map;
import java.util.UUID;
import org.springframework.http.HttpStatus;

final class EmployeeErrors {

    private EmployeeErrors() {
    }

    static BusinessException cpfTaken() {
        return new BusinessException(HttpStatus.CONFLICT, "cpf-already-registered",
                "Já existe um funcionário com este CPF nesta empresa.");
    }

    static BusinessException cpfOfDismissed(UUID employeeId) {
        return new BusinessException(HttpStatus.CONFLICT, "cpf-belongs-to-dismissed-employee",
                "Este CPF é de um funcionário desligado. Abra o cadastro dele e use a readmissão.",
                Map.of("employeeId", employeeId.toString()));
    }

    static BusinessException invalidAdmissionDate() {
        return new BusinessException(HttpStatus.UNPROCESSABLE_CONTENT, "invalid-admission-date",
                "A data de admissão precisa ficar depois do desligamento anterior, antes do desligamento "
                        + "deste vínculo e antes de qualquer transferência.");
    }

    static BusinessException emailInUse() {
        return new BusinessException(HttpStatus.CONFLICT, "email-in-use",
                "Este e-mail já está em uso por outro funcionário ativo.");
    }
}
