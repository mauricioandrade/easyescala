package br.com.easyescala.scheduling.adapter.in.web.v1;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import java.util.Set;

record PublishScheduleRequestV1(@NotNull @Size(max = MAX_KEYS) Set<@NotNull String> acknowledged) {

    static final int MAX_KEYS = 10_000;
}
