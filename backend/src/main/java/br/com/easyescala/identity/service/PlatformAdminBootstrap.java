package br.com.easyescala.identity.service;

import br.com.easyescala.shared.error.BusinessException;
import br.com.easyescala.shared.privacy.EmailMasker;
import br.com.easyescala.shared.tenant.TenantContext;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.stereotype.Component;

@Component
class PlatformAdminBootstrap implements ApplicationRunner {

    private static final Logger log = LoggerFactory.getLogger(PlatformAdminBootstrap.class);

    private final PlatformAdminCreator creator;
    private final BootstrapAdminProperties properties;

    PlatformAdminBootstrap(PlatformAdminCreator creator, BootstrapAdminProperties properties) {
        this.creator = creator;
        this.properties = properties;
    }

    @Override
    public void run(ApplicationArguments args) {
        if (!properties.isConfigured()) {
            return;
        }
        try {
            if (TenantContext.runAsSystem(() -> creator.createIfNoneExists(properties))) {
                log.info("Platform admin {} created", EmailMasker.mask(properties.adminEmail()));
            }
        } catch (BusinessException e) {
            throw new IllegalStateException("EASYESCALA_BOOTSTRAP_ADMIN_PASSWORD rejected: " + e.getMessage(), e);
        }
    }
}
