package br.com.easyescala.identity.web;

import br.com.easyescala.identity.service.RequestIdentity;
import br.com.easyescala.identity.service.RequestIdentityResolver;
import br.com.easyescala.shared.error.ProblemResponseWriter;
import br.com.easyescala.shared.tenant.AccessScope;
import br.com.easyescala.shared.tenant.TenantContext;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.util.List;
import org.springframework.http.HttpStatus;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.filter.OncePerRequestFilter;

class ActiveMembershipFilter extends OncePerRequestFilter {

    private static final String ROLE_PREFIX = "ROLE_";
    private static final String SESSION_ENDED_TYPE = "session-ended";
    private static final String SESSION_ENDED_DETAIL = "Sua sessão foi encerrada. Entre de novo.";

    private final RequestIdentityResolver identityResolver;
    private final ProblemResponseWriter problemWriter;

    ActiveMembershipFilter(RequestIdentityResolver identityResolver, ProblemResponseWriter problemWriter) {
        this.identityResolver = identityResolver;
        this.problemWriter = problemWriter;
    }

    @Override
    protected void doFilterInternal(HttpServletRequest request, HttpServletResponse response, FilterChain chain)
            throws ServletException, IOException {
        var session = request.getSession(false);
        var userId = session == null ? null : SessionAttributes.userId(session).orElse(null);
        if (userId == null) {
            chain.doFilter(request, response);
            return;
        }
        var identity = identityResolver.resolve(userId, SessionAttributes.activeCompanyId(session));
        if (identity.isEmpty()) {
            session.invalidate();
            problemWriter.write(response, HttpStatus.UNAUTHORIZED, SESSION_ENDED_TYPE, SESSION_ENDED_DETAIL);
            return;
        }
        try {
            authenticate(identity.get());
            chain.doFilter(request, response);
        } finally {
            TenantContext.clear();
        }
    }

    private static void authenticate(RequestIdentity identity) {
        identity.scope().ifPresent(TenantContext::set);
        var authorities = identity.scope().map(AccessScope::role)
                .map(role -> List.of(new SimpleGrantedAuthority(ROLE_PREFIX + role.name())))
                .orElse(List.of());
        var authentication = UsernamePasswordAuthenticationToken.authenticated(identity.userId(), null, authorities);
        SecurityContextHolder.getContext().setAuthentication(authentication);
    }
}
