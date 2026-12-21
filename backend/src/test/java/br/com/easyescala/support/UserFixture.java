package br.com.easyescala.support;

import br.com.easyescala.identity.data.User;
import br.com.easyescala.identity.data.UserRepository;
import java.time.Instant;
import java.util.UUID;

public final class UserFixture {

    private UserFixture() {
    }

    public static UUID createMember(UserRepository users) {
        var user = User.member("user-" + UUID.randomUUID() + "@easyescala.test", "Usuário Teste", Instant.now());
        return users.save(user).getId();
    }
}
