package br.com.easyescala.scheduling.application.port.out;

import java.util.UUID;

public interface AuditPort {

    void record(String type, UUID companyId, UUID targetId);
}
