package br.com.easyescala.scheduling.adapter.out.persistence;

import br.com.easyescala.scheduling.application.port.out.PatternUsagePort;
import java.util.UUID;
import org.springframework.stereotype.Component;

@Component
class PatternUsageAdapter implements PatternUsagePort {

    @Override
    public boolean isInUse(UUID companyId, UUID patternId) {
        return false;
    }
}
