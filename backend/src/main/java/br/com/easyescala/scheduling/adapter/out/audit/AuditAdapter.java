package br.com.easyescala.scheduling.adapter.out.audit;

import br.com.easyescala.scheduling.application.port.out.AuditPort;
import br.com.easyescala.shared.audit.AuditEntry;
import br.com.easyescala.shared.audit.AuditLog;
import java.util.Map;
import java.util.UUID;
import org.springframework.stereotype.Component;

@Component
class AuditAdapter implements AuditPort {

    private final AuditLog auditLog;

    AuditAdapter(AuditLog auditLog) {
        this.auditLog = auditLog;
    }

    @Override
    public void record(String type, UUID companyId, UUID targetId) {
        auditLog.record(AuditEntry.of(type, targetId, Map.of()).forCompany(companyId));
    }
}
