package br.com.easyescala.company.service;

import br.com.easyescala.shared.error.BusinessException;
import org.springframework.http.HttpStatus;

final class StructureErrors {

    private StructureErrors() {
    }

    static BusinessException establishmentNameTaken() {
        return new BusinessException(HttpStatus.CONFLICT, "establishment-name-taken",
                "Já existe uma unidade com este nome.");
    }

    static BusinessException departmentNameTaken() {
        return new BusinessException(HttpStatus.CONFLICT, "department-name-taken",
                "Já existe um setor com este nome nesta unidade.");
    }

    static BusinessException hasActiveEmployees(String type, long count) {
        var noun = count == 1 ? "funcionário ativo" : "funcionários ativos";
        return new BusinessException(HttpStatus.UNPROCESSABLE_CONTENT, type,
                "Não é possível arquivar: há %d %s. Transfira ou desligue antes.".formatted(count, noun));
    }

    static BusinessException lastActiveEstablishment() {
        return new BusinessException(HttpStatus.UNPROCESSABLE_CONTENT, "last-active-establishment",
                "A empresa precisa de pelo menos uma unidade ativa.");
    }

    static BusinessException lastActiveDepartment() {
        return new BusinessException(HttpStatus.UNPROCESSABLE_CONTENT, "last-active-department",
                "A empresa precisa de pelo menos um setor ativo.");
    }

    static BusinessException establishmentArchived() {
        return new BusinessException(HttpStatus.UNPROCESSABLE_CONTENT, "establishment-archived",
                "Esta unidade está arquivada. Reative a unidade antes.");
    }
}
