package br.com.easyescala.shared.audit;

import java.util.Map;
import java.util.UUID;

public record AuditEntry(UUID companyId, String type, UUID targetId, Map<String, Object> payload) {

    public AuditEntry {
        payload = payload == null ? Map.of() : Map.copyOf(payload);
    }

    public static AuditEntry of(String type, UUID targetId, Map<String, Object> payload) {
        return new AuditEntry(null, type, targetId, payload);
    }

    public AuditEntry forCompany(UUID company) {
        return new AuditEntry(company, type, targetId, payload);
    }
}
