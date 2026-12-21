package br.com.easyescala.billing.web;

import br.com.easyescala.billing.SubscriptionService;
import br.com.easyescala.shared.error.ProblemResponseWriter;
import br.com.easyescala.shared.tenant.TenantContext;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.util.Set;
import java.util.regex.Pattern;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

@Component
class SubscriptionWriteGuardFilter extends OncePerRequestFilter {

    private static final Set<String> WRITE_METHODS = Set.of("POST", "PUT", "PATCH", "DELETE");
    private static final Pattern MARK_NOTIFICATION_READ = Pattern.compile("^/api/v1/notifications/[^/]+/read$");
    private static final String TYPE = "subscription-suspended";
    private static final String DETAIL = "Assinatura suspensa. Fale com o suporte.";

    private final SubscriptionService subscriptionService;
    private final ProblemResponseWriter problemWriter;

    SubscriptionWriteGuardFilter(SubscriptionService subscriptionService, ProblemResponseWriter problemWriter) {
        this.subscriptionService = subscriptionService;
        this.problemWriter = problemWriter;
    }

    @Override
    protected boolean shouldNotFilter(HttpServletRequest request) {
        var path = request.getRequestURI();
        return !WRITE_METHODS.contains(request.getMethod())
                || path.startsWith("/api/v1/auth/")
                || path.startsWith("/api/v1/public/")
                || MARK_NOTIFICATION_READ.matcher(path).matches();
    }

    @Override
    protected void doFilterInternal(HttpServletRequest request, HttpServletResponse response, FilterChain chain)
            throws ServletException, IOException {
        var companyId = TenantContext.scope()
                .filter(scope -> !scope.isPlatformAdmin())
                .flatMap(scope -> TenantContext.companyId());
        if (companyId.isPresent() && subscriptionService.isReadOnly(companyId.get())) {
            problemWriter.write(response, HttpStatus.FORBIDDEN, TYPE, DETAIL);
            return;
        }
        chain.doFilter(request, response);
    }
}
