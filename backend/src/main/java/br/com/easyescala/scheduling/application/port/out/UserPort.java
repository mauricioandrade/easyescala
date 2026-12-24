package br.com.easyescala.scheduling.application.port.out;

import java.util.Optional;
import java.util.UUID;

public interface UserPort {

    Optional<String> findName(UUID userId);
}
