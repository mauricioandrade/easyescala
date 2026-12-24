package br.com.easyescala.scheduling.adapter.in.web.v1;

import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import java.util.Set;
import java.util.UUID;

record RegenerateScheduleRequestV1(@NotEmpty @Size(max = MAX_EMPLOYEES) Set<@NotNull UUID> employeeIds) {

    static final int MAX_EMPLOYEES = 1000;
}
