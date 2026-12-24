package br.com.easyescala.scheduling.adapter.out.identity;

import br.com.easyescala.identity.UserDirectory;
import br.com.easyescala.scheduling.application.port.out.UserPort;
import java.util.List;
import java.util.Optional;
import java.util.UUID;
import org.springframework.stereotype.Component;

@Component
class UserAdapter implements UserPort {

    private final UserDirectory directory;

    UserAdapter(UserDirectory directory) {
        this.directory = directory;
    }

    @Override
    public Optional<String> findName(UUID userId) {
        return Optional.ofNullable(directory.findNames(List.of(userId)).get(userId));
    }
}
