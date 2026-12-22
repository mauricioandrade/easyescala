package br.com.easyescala.company.service;

import br.com.easyescala.shared.audit.AuditEntry;
import br.com.easyescala.shared.audit.AuditLog;
import java.util.Map;
import java.util.UUID;
import org.springframework.stereotype.Component;

@Component
class StructureAudit {

    private final AuditLog auditLog;

    StructureAudit(AuditLog auditLog) {
        this.auditLog = auditLog;
    }

    void record(String type, UUID companyId, UUID targetId) {
        auditLog.record(AuditEntry.of(type, targetId, Map.of()).forCompany(companyId));
    }
}
