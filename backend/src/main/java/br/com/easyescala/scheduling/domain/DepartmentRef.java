package br.com.easyescala.scheduling.domain;

import java.util.UUID;

/**
 * A department and the establishment whose holidays apply to it.
 */
public record DepartmentRef(UUID id, String name, UUID establishmentId) {
}
