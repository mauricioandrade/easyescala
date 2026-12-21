package br.com.easyescala.shared.tenant;

import java.util.Optional;
import java.util.UUID;
import java.util.function.Supplier;
import org.springframework.transaction.support.TransactionSynchronizationManager;

public final class TenantContext {

    private static final ThreadLocal<State> CURRENT = ThreadLocal.withInitial(State::empty);

    private TenantContext() {
    }

    public static void set(AccessScope scope) {
        CURRENT.set(new State(scope, scope.isPlatformAdmin()));
    }

    public static void clear() {
        CURRENT.remove();
    }

    public static Optional<AccessScope> scope() {
        return Optional.ofNullable(CURRENT.get().scope());
    }

    public static Optional<UUID> companyId() {
        return scope().map(AccessScope::companyId);
    }

    public static Optional<UUID> userId() {
        return scope().map(AccessScope::userId);
    }

    public static boolean isRlsBypassed() {
        return CURRENT.get().bypass();
    }

    public static <T> T runAsSystem(Supplier<T> work) {
        if (TransactionSynchronizationManager.isActualTransactionActive()) {
            throw new IllegalStateException("runAsSystem must wrap the transaction, not run inside one");
        }
        var previous = CURRENT.get();
        CURRENT.set(new State(previous.scope(), true));
        try {
            return work.get();
        } finally {
            CURRENT.set(previous);
        }
    }

    public static void runAsSystem(Runnable work) {
        runAsSystem(() -> {
            work.run();
            return null;
        });
    }

    private record State(AccessScope scope, boolean bypass) {

        static State empty() {
            return new State(null, false);
        }
    }
}
