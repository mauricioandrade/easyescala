package br.com.easyescala.identity.web;

import br.com.easyescala.identity.service.SessionKeys;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpSession;
import java.util.Optional;
import java.util.UUID;
import org.springframework.session.FindByIndexNameSessionRepository;

public final class SessionAttributes {

    private static final String USER_ID = SessionKeys.USER_ID;
    private static final String ACTIVE_COMPANY_ID = SessionKeys.ACTIVE_COMPANY_ID;

    private SessionAttributes() {
    }

    public static void startSession(HttpServletRequest request, UUID userId, UUID activeCompanyId) {
        var existing = request.getSession(false);
        if (existing != null) {
            request.changeSessionId();
        }
        var session = request.getSession(true);
        session.setAttribute(USER_ID, userId);
        session.setAttribute(FindByIndexNameSessionRepository.PRINCIPAL_NAME_INDEX_NAME, userId.toString());
        setActiveCompany(session, activeCompanyId);
    }

    public static void setActiveCompany(HttpSession session, UUID companyId) {
        if (companyId == null) {
            session.removeAttribute(ACTIVE_COMPANY_ID);
        } else {
            session.setAttribute(ACTIVE_COMPANY_ID, companyId);
        }
    }

    public static Optional<UUID> userId(HttpSession session) {
        return Optional.ofNullable((UUID) session.getAttribute(USER_ID));
    }

    public static UUID activeCompanyId(HttpSession session) {
        return (UUID) session.getAttribute(ACTIVE_COMPANY_ID);
    }
}
