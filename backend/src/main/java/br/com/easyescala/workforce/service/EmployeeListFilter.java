package br.com.easyescala.workforce.service;

import java.util.UUID;

public record EmployeeListFilter(String text, UUID establishmentId, UUID departmentId, Status status) {

    public enum Status {
        CURRENT,
        DISMISSED
    }
}
