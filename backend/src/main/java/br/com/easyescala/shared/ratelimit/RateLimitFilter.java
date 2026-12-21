package br.com.easyescala.shared.ratelimit;

import br.com.easyescala.shared.error.ProblemResponseWriter;
import io.github.bucket4j.Bandwidth;
import io.github.bucket4j.Bucket;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.time.Duration;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.TimeUnit;
import org.springframework.core.Ordered;
import org.springframework.core.annotation.Order;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

@Component
@Order(Ordered.HIGHEST_PRECEDENCE + 100)
public class RateLimitFilter extends OncePerRequestFilter {

    private static final String LOGIN_PATH = "/api/v1/auth/login";
    private static final String PUBLIC_PREFIX = "/api/v1/public/";
    private static final int LOGIN_PER_MINUTE = 10;
    private static final int PUBLIC_PER_MINUTE = 20;
    private static final Duration WINDOW = Duration.ofMinutes(1);
    private static final Duration IDLE_EVICTION = Duration.ofMinutes(5);
    private static final String TYPE = "too-many-requests";
    private static final String DETAIL = "Muitas tentativas em pouco tempo. Aguarde um instante e tente de novo.";

    private final Map<String, TrackedBucket> buckets = new ConcurrentHashMap<>();
    private final ProblemResponseWriter problemWriter;

    RateLimitFilter(ProblemResponseWriter problemWriter) {
        this.problemWriter = problemWriter;
    }

    @Override
    protected boolean shouldNotFilter(HttpServletRequest request) {
        var path = request.getRequestURI();
        return !(isLogin(request) || path.startsWith(PUBLIC_PREFIX));
    }

    @Override
    protected void doFilterInternal(HttpServletRequest request, HttpServletResponse response, FilterChain chain)
            throws ServletException, IOException {
        var login = isLogin(request);
        var key = (login ? "login:" : "public:") + request.getRemoteAddr();
        var tracked = buckets.computeIfAbsent(key, ignored -> new TrackedBucket(newBucket(login ? LOGIN_PER_MINUTE : PUBLIC_PER_MINUTE)));
        tracked.touch();
        var probe = tracked.bucket().tryConsumeAndReturnRemaining(1);
        if (probe.isConsumed()) {
            chain.doFilter(request, response);
            return;
        }
        var retryAfter = Math.max(1, TimeUnit.NANOSECONDS.toSeconds(probe.getNanosToWaitForRefill()) + 1);
        response.setHeader(HttpHeaders.RETRY_AFTER, String.valueOf(retryAfter));
        problemWriter.write(response, HttpStatus.TOO_MANY_REQUESTS, TYPE, DETAIL);
    }

    @Scheduled(fixedDelay = 60_000)
    void evictIdleBuckets() {
        var limit = System.nanoTime() - IDLE_EVICTION.toNanos();
        buckets.values().removeIf(tracked -> tracked.lastAccess() < limit);
    }

    private static boolean isLogin(HttpServletRequest request) {
        return "POST".equals(request.getMethod()) && LOGIN_PATH.equals(request.getRequestURI());
    }

    private static Bucket newBucket(int perMinute) {
        return Bucket.builder()
                .addLimit(Bandwidth.builder().capacity(perMinute).refillGreedy(perMinute, WINDOW).build())
                .build();
    }

    private static final class TrackedBucket {

        private final Bucket bucket;
        private volatile long lastAccess = System.nanoTime();

        private TrackedBucket(Bucket bucket) {
            this.bucket = bucket;
        }

        Bucket bucket() {
            return bucket;
        }

        long lastAccess() {
            return lastAccess;
        }

        void touch() {
            lastAccess = System.nanoTime();
        }
    }
}
