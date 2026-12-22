package br.com.easyescala.company;

import java.util.UUID;

public record DepartmentView(UUID id, String name, UUID establishmentId, String establishmentName) {
}
