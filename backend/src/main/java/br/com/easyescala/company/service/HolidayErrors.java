package br.com.easyescala.company.service;

import br.com.easyescala.shared.error.BusinessException;
import org.springframework.http.HttpStatus;

final class HolidayErrors {

    private HolidayErrors() {
    }

    static BusinessException national() {
        return new BusinessException(HttpStatus.UNPROCESSABLE_CONTENT, "national-holiday",
                "Esta data já é feriado nacional.");
    }

    static BusinessException alreadyExists() {
        return new BusinessException(HttpStatus.CONFLICT, "holiday-exists",
                "Esta unidade já tem um feriado nesta data.");
    }
}
