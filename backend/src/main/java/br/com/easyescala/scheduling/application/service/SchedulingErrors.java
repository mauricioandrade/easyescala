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

    static BusinessException patternNameTaken() {
        return new BusinessException(HttpStatus.CONFLICT, "pattern-name-taken", "Já existe um padrão com este nome.");
    }

    static BusinessException shiftArchived() {
        return new BusinessException(HttpStatus.UNPROCESSABLE_CONTENT, "shift-archived",
                "Há um turno arquivado entre os escolhidos. Reative o turno ou escolha outro.");
    }

    static BusinessException patternLengthLocked() {
        return new BusinessException(HttpStatus.UNPROCESSABLE_CONTENT, "pattern-length-locked",
                "Este padrão já foi atribuído a funcionários e não pode mudar de tamanho. Crie um padrão novo.");
    }

    static BusinessException patternArchived() {
        return new BusinessException(HttpStatus.UNPROCESSABLE_CONTENT, "pattern-archived",
                "Este padrão está arquivado. Reative o padrão ou escolha outro.");
    }

    static BusinessException scheduleNotGenerated() {
        return new BusinessException(HttpStatus.NOT_FOUND, "schedule-not-generated",
                "A escala deste mês ainda não foi gerada.");
    }

    static BusinessException scheduleExists() {
        return new BusinessException(HttpStatus.CONFLICT, "schedule-exists", "A escala deste mês já foi gerada.");
    }

    static BusinessException schedulePublished() {
        return new BusinessException(HttpStatus.CONFLICT, "schedule-published",
                "Esta escala já foi publicada e não pode ser alterada.");
    }

    static BusinessException dayLocked() {
        return new BusinessException(HttpStatus.UNPROCESSABLE_CONTENT, "day-locked",
                "O funcionário não está neste setor em um dos dias escolhidos.");
    }

    static BusinessException notALegalWarning() {
        return new BusinessException(HttpStatus.UNPROCESSABLE_CONTENT, "not-a-legal-warning",
                "Só avisos graves da lei podem ser marcados como conhecidos.");
    }

    static BusinessException notAHoliday() {
        return new BusinessException(HttpStatus.UNPROCESSABLE_CONTENT, "not-a-holiday",
                "Escolha um feriado do mês da escala.");
    }

    static BusinessException monthOutOfRange(int maxMonths) {
        return new BusinessException(HttpStatus.UNPROCESSABLE_CONTENT, "month-out-of-range",
                "Escolha um mês até %d meses antes ou depois do atual.".formatted(maxMonths));
    }
}
