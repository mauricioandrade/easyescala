package br.com.easyescala.identity.service;

import br.com.easyescala.identity.data.User;
import br.com.easyescala.identity.data.UserRepository;
import java.time.Clock;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
class PlatformAdminCreator {

    private final UserRepository users;
    private final PasswordPolicy passwordPolicy;
    private final PasswordEncoder passwordEncoder;
    private final Clock clock;

    PlatformAdminCreator(UserRepository users, PasswordPolicy passwordPolicy, PasswordEncoder passwordEncoder,
            Clock clock) {
        this.users = users;
        this.passwordPolicy = passwordPolicy;
        this.passwordEncoder = passwordEncoder;
        this.clock = clock;
    }

    @Transactional
    boolean createIfNoneExists(BootstrapAdminProperties properties) {
        if (users.existsByPlatformAdminTrue()) {
            return false;
        }
        passwordPolicy.validate(properties.adminPassword());
        var now = clock.instant();
        var admin = User.platformAdmin(properties.adminEmail(), properties.adminName(), now);
        admin.changePassword(passwordEncoder.encode(properties.adminPassword()), now);
        users.save(admin);
        return true;
    }
}
