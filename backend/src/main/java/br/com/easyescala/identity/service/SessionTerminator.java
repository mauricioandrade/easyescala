package br.com.easyescala.identity.service;

import java.util.UUID;
import org.springframework.session.FindByIndexNameSessionRepository;
import org.springframework.session.Session;
import org.springframework.stereotype.Component;

@Component
public class SessionTerminator {

    private final FindByIndexNameSessionRepository<? extends Session> sessions;

    SessionTerminator(FindByIndexNameSessionRepository<? extends Session> sessions) {
        this.sessions = sessions;
    }

    public void terminateAll(UUID userId) {
        terminateAllExcept(userId, null);
    }

    public void terminateWhereActiveCompany(UUID userId, UUID companyId) {
        sessions.findByPrincipalName(userId.toString()).entrySet().stream()
                .filter(entry -> companyId.equals(entry.getValue().getAttribute(SessionKeys.ACTIVE_COMPANY_ID)))
                .map(java.util.Map.Entry::getKey)
                .toList()
                .forEach(sessions::deleteById);
    }

    public void terminateAllExcept(UUID userId, String keepSessionId) {
        sessions.findByPrincipalName(userId.toString()).keySet().stream()
                .filter(id -> !id.equals(keepSessionId))
                .forEach(sessions::deleteById);
    }
}
